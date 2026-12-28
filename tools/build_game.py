"""Reproducible MIDP package; stage first and replace the playable JAR only on success."""
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import zipfile
import io
import uuid
from contextlib import contextmanager
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
JDK = Path(os.environ.get('JDK_HOME', r'D:\java\jdk'))
KEMU = Path(os.environ.get('KEMU_HOME', str(Path.home() / 'Desktop/kemnnx64.v2.21.4/kemnnx64')))

def run(args):
    subprocess.run([str(x) for x in args], cwd=ROOT, check=True)

@contextmanager
def staging_directory():
    # Python 3.13 TemporaryDirectory applies an owner-only Windows ACL. Keep
    # inherited workspace ACLs so sandboxed javac can access its output.
    stage = ROOT / 'tools' / ('build-' + uuid.uuid4().hex)
    stage.mkdir()
    try:
        yield stage
    finally:
        resolved = stage.resolve()
        if resolved.parent == (ROOT / 'tools').resolve():
            shutil.rmtree(resolved)

def main():
    javac = JDK / 'bin/javac.exe'
    java = JDK / 'bin/java.exe'
    libs = [KEMU / 'uei/midp21.jar', KEMU / 'uei/cldc11.jar']
    if not all(lib.is_file() for lib in libs):
        # Standalone KEmuNN bundles LCDUI, RMS and MIDlet directly in its JAR.
        # Compile against it only; never package the emulator in the game.
        emulator = KEMU if os.environ.get('KEMU_HOME') else ROOT/'tools/emulator'
        libs = [emulator/'KEmulator.jar']
        print('Using bundled MIDP classes:', libs[0])
    for file in [javac, java] + libs:
        if not file.exists():
            raise FileNotFoundError('Set JDK_HOME / KEMU_HOME: ' + str(file))
    with staging_directory() as temp:
        temp = Path(temp)
        classes = temp / 'classes'; classes.mkdir()
        run([javac, '-encoding', 'UTF-8', '-source', '8', '-target', '8', '-nowarn', '-cp', os.pathsep.join(map(str,libs)), '-d', classes] + sorted((ROOT/'src/sts2').glob('*.java')))
        run([javac, '-encoding', 'UTF-8', '-d', temp, ROOT/'tools/Downgrade.java'])
        run([java, '-cp', temp, 'Downgrade', classes])
        jar = temp/'StS2.jar'
        # Catalog rows already reside in ScrapedCatalogData; audit JSON, raw
        # source art and offline tooling are not runtime resources.
        roots = ['presentation','cards/pck-art','monsters/site','characters/site','animations/fx']
        with zipfile.ZipFile(jar,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
            manifest=(ROOT/'manifest.mf').read_text(encoding='utf-8').replace('\r\n','\n').strip()+'\n\n'
            z.writestr('META-INF/MANIFEST.MF',manifest.replace('\n','\r\n'))
            for file in sorted(classes.rglob('*.class')):
                z.write(file,file.relative_to(classes).as_posix())
            for folder in roots:
                for file in sorted((ROOT/'res'/folder).rglob('*.png')):
                    # Device PNGs: indexed alpha preserves transparent edges
                    # and cuts the installer size without shipping source atlases.
                    image=Image.open(file).convert('RGBA')
                    packed=io.BytesIO()
                    relative=file.relative_to(ROOT/'res').as_posix()
                    if relative.startswith(('presentation/rooms/','presentation/map/')) or relative in ('presentation/title.png','presentation/main_menu_bottom.png'):
                        # Octree quantization collapsed dark backdrops to 5-22
                        # colors. Keep every RGB shade and avoid indexed alpha
                        # support differences between MIDP implementations.
                        image.convert('RGB').save(packed,format='PNG',optimize=True)
                    else:
                        image.quantize(colors=128,method=Image.Quantize.FASTOCTREE).save(packed,format='PNG',optimize=True)
                    z.writestr(file.relative_to(ROOT).as_posix(),packed.getvalue())
        with zipfile.ZipFile(jar) as z:
            if z.testzip(): raise RuntimeError('Corrupt archive')
            assert 'sts2/StS2MIDlet.class' in z.namelist()
        size=jar.stat().st_size
        jad='\n'.join(line for line in (ROOT/'manifest.mf').read_text().splitlines() if not line.startswith('Manifest-Version:'))
        jad+='\nMIDlet-Jar-URL: StS2.jar\nMIDlet-Jar-Size: '+str(size)+'\n'
        backup=ROOT/'tools/previous-build'
        backup.mkdir(exist_ok=True)
        for name in ('StS2.jar','StS2.jad'):
            if (ROOT/name).exists() and not (backup/name).exists():shutil.copy2(ROOT/name,backup/name)
        shutil.copy2(jar,ROOT/'StS2.jar')
        (ROOT/'StS2.jad').write_text(jad,encoding='utf-8')
        print('Built StS2.jar: %.2f MiB; JAD bytes=%d' % (size/1048576,size))
    if '-r' in sys.argv:
        run(['powershell.exe','-NoProfile','-ExecutionPolicy','Bypass','-File',ROOT/'run.ps1'])

if __name__=='__main__':main()
