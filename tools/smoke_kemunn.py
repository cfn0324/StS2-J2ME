"""Windows KEmuNN smoke test: private emulator, window-local keys and captures only."""
import ctypes
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import time

from PIL import Image, ImageChops
import win32con as keys
from ctypes import wintypes as wt

gui = ctypes.windll.user32
gdi = ctypes.windll.gdi32
for fn in (gui.GetDC, gdi.CreateCompatibleDC, gdi.CreateCompatibleBitmap, gdi.SelectObject):
    fn.restype = wt.HANDLE
callback = ctypes.WINFUNCTYPE(wt.BOOL, wt.HWND, wt.LPARAM)


def size(hwnd):
    rect = wt.RECT()
    gui.GetClientRect(hwnd, ctypes.byref(rect))
    return rect.right, rect.bottom


def title_of(hwnd):
    text=ctypes.create_unicode_buffer(512)
    gui.GetWindowTextW(hwnd,text,512)
    return text.value

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / 'tools/qa/kemunn'
JAVA = Path(os.environ.get('JRE8_HOME', r'D:\java\jre8')) / 'bin/java.exe'


def owned(process, hwnd):
    pid = wt.DWORD()
    gui.GetWindowThreadProcessId(hwnd, ctypes.byref(pid))
    return process.poll() is None and pid.value == process.pid


def windows(process, parent=None):
    result = []
    @callback
    def visit(hwnd, unused):
        if owned(process, hwnd) and gui.IsWindowVisible(hwnd):
            result.append(hwnd)
        return True
    if parent is None:
        gui.EnumWindows(visit, 0)
    else:
        gui.EnumChildWindows(parent, visit, 0)
    return result


def capture(process, hwnd, label):
    if not owned(process, hwnd):
        raise RuntimeError('Emulator window closed')
    w, h = size(hwnd)
    dc = wt.HDC(gui.GetDC(hwnd))
    buf = wt.HDC(gdi.CreateCompatibleDC(dc))
    bmp = wt.HANDLE(gdi.CreateCompatibleBitmap(dc, w, h))
    old = wt.HANDLE(gdi.SelectObject(buf, bmp))
    try:
        if not gui.PrintWindow(hwnd, buf, 3):
            raise RuntimeError('Cannot capture emulator client')
        gdi.SelectObject(buf, old)
        # Top-down 32-bit RGB bitmap from this window only.
        info = (ctypes.c_int32*10)(40, w, -h, (32<<16)|1)
        data = ctypes.create_string_buffer(w*h*4)
        if gdi.GetDIBits(buf,bmp,0,h,data,info,0)!=h:
            raise RuntimeError('Could not read client pixels')
        image = Image.frombytes('RGB',(w,h),data.raw,'raw','BGRX',0,1)
        scale = min(w / 320, h / 240)
        left, top = (w - round(320 * scale)) // 2, (h - round(240 * scale)) // 2
        image = image.crop((left, top, w - left, h - top)).resize((320, 240), Image.Resampling.BOX)
        image.save(OUTPUT / (label+'.png'))
        print(label, image.size, flush=True)
        return image
    finally:
        gdi.DeleteDC(buf)
        gdi.DeleteObject(bmp)
        gui.ReleaseDC(hwnd, dc)


def press(process, hwnd, key):
    if not owned(process, hwnd):
        raise RuntimeError('Key target no longer belongs to this emulator')
    scan = ctypes.windll.user32.MapVirtualKeyW(key, 0)
    bits = 1 | (scan << 16)
    if key in (keys.VK_UP, keys.VK_DOWN, keys.VK_LEFT, keys.VK_RIGHT):
        bits |= 1 << 24
    gui.PostMessageW(hwnd, keys.WM_KEYDOWN, key, bits)
    time.sleep(.08)
    gui.PostMessageW(hwnd, keys.WM_KEYUP, key, bits | 0xC0000000)


def drive(process):
    for attempt in range(48):
        for hwnd in windows(process):
            if attempt % 8 == 0:
                print('Test window:', repr(title_of(hwnd)), size(hwnd))
            children = windows(process, hwnd)
            done = next((c for c in children if title_of(c).strip('&') == 'Done'), None)
            if done:
                gui.PostMessageW(done, keys.BM_CLICK, 0, 0)
                time.sleep(1)
                continue
            if size(hwnd)[0] >= 300 and size(hwnd)[1] >= 230 and children:
                break
        else:
            if process.poll() is not None:
                raise RuntimeError('Emulator exited during boot')
            time.sleep(.25)
            continue
        break
    else:
        raise RuntimeError('No KEmuNN window for test process')
    time.sleep(3)
    children = windows(process, hwnd)
    canvas = max(children, key=lambda c: size(c)[0]*size(c)[1])
    title = capture(process, canvas, '01-title')
    for i, (key, label) in enumerate([
            (keys.VK_NUMPAD5, '02-character'), (keys.VK_NUMPAD5, '03-difficulty'),
            (keys.VK_NUMPAD5, '04-map'), (keys.VK_NUMPAD5, '05-combat'),
            (keys.VK_UP, '06-details'), (keys.VK_NUMPAD5, '07-back'),
            (keys.VK_NUMPAD5, '08-play'), (keys.VK_NUMPAD0, '09-turn')]):
        press(process, canvas, key)
        time.sleep(1.5 if i in (3, 6) else 3 if i == 7 else .7)
        shot = capture(process, canvas, label)
        if i == 0 and ImageChops.difference(title, shot).convert('L').point(lambda n: 255 if n>20 else 0).histogram()[255] < 1000:
            raise RuntimeError('No visible response to confirmation')


def main():
    OUTPUT.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='kemunn-') as temp:
        work = Path(temp)
        emu = work / 'emulator'
        shutil.copytree(ROOT/'tools/emulator', emu,
                        ignore=shutil.ignore_patterns('rms', '*.log', 'log.txt', 'track.txt', 'midlets.ini'))
        shutil.copy2(ROOT/'StS2.jar', work/'StS2.jar')
        args = [JAVA, '-Djava.library.path='+str(emu), '-Xmx256M', '-Dfile.encoding=UTF-8',
                '-jar', emu/'KEmulator.jar', '-jar', 'StS2.jar', '-screen', '320x240']
        with (OUTPUT/'launch.log').open('wb') as log:
            process = subprocess.Popen(args, cwd=work, stdout=log, stderr=subprocess.STDOUT)
            try:
                drive(process)
            finally:
                for window in windows(process):
                    gui.PostMessageW(window, keys.WM_CLOSE, 0, 0)
                try:
                    process.wait(timeout=3)
                except subprocess.TimeoutExpired:
                    process.terminate()
                    process.wait(timeout=5)


if __name__ == '__main__':
    main()
