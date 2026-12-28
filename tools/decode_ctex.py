# -*- coding: utf-8 -*-
"""Decode Godot 4.5 GST2 (.ctex) textures to PNG.

Format (verified empirically on Slay the Spire 2, Godot 4.5.1):
  [0:4]   magic "GST2"
  [4:8]   version = 1
  [8:12]  width  (u32 LE)
  [12:16] height (u32 LE)
  [16]    low byte = mipmap count (13 for webp ones? no: webp single, s3tc/bptc chain)
  [20]    -1
  [24..32] 0
  [36]    2 for WebP storage, 0 for raw block storage
  [40:42] padded width  (u16 LE, ceil(w/4)*4 for block formats)
  [42:44] padded height (u16 LE)
  [44]    0
  [48:52] image format enum:
            5 = RGBA8 (pixels stored as embedded WebP at offset 56)
            17=DXT1  18=DXT3  19=DXT5  20=BC4  21=BC5  22=BC7
            23=BC6H signed (unsupported), 24=BC6H unsigned
  [52:56] 0 for raw block formats (data begins at 52), else size (file-56)
  [56..]  WebP bytes (RIFF WEBP) for fmt=5; else raw block mip chain at 52.

Mip chain for block formats: each mip uses padded dims; blocks laid back to back.
"""
import struct, sys, os, glob, io

# ---------------------- DXT / S3TC ----------------------

def _c565(v):
    return (((v >> 11) & 31) * 255 // 31,
            ((v >> 5) & 63) * 255 // 63,
            (v & 31) * 255 // 31)

def _color_block(cdata, out, x0, y0, px, py):
    c0 = struct.unpack_from('<H', cdata, 0)[0]
    c1 = struct.unpack_from('<H', cdata, 2)[0]
    r0, g0, b0 = _c565(c0)
    r1, g1, b1 = _c565(c1)
    bits = struct.unpack_from('<I', cdata, 4)[0]
    pal = []
    if c0 > c1:
        pal = [(r0, g0, b0), (r1, g1, b1),
               ((2 * r0 + r1) // 3, (2 * g0 + g1) // 3, (2 * b0 + b1) // 3),
               ((r0 + 2 * r1) // 3, (g0 + 2 * g1) // 3, (b0 + 2 * b1) // 3)]
    else:
        pal = [(r0, g0, b0), (r1, g1, b1),
               ((r0 + r1) // 2, (g0 + g1) // 2, (b0 + b1) // 2), (0, 0, 0)]
    for i in range(16):
        idx = (bits >> (2 * i)) & 3
        r, g, b = pal[idx]
        x = x0 + (i & 3)
        y = y0 + (i >> 2)
        if x < px and y < py:
            out[y][x] = (r, g, b, 255 if (c0 > c1 or idx != 3) else 0)

def _alpha5(a0, a1, indices):
    # DXT5 interpolated alpha (48 indices, 3-bit, LSB-first over 6 bytes)
    bits = 0
    for i in range(6):
        bits |= indices[i] << (8 * i)
    al = []
    for i in range(16):
        idx = (bits >> (3 * i)) & 7
        if a0 > a1:
            v = ((8 - idx) * a0 + idx * a1) // 7 if idx < 8 else 0
            if idx == 0: v = a0
            elif idx == 1: v = a1
            elif idx < 8:
                v = ((8 - idx) * a0 + idx * a1) // 7
            else: v = 0
        else:
            if idx == 0: v = a0
            elif idx == 1: v = a1
            elif idx < 6:
                v = ((6 - idx) * a0 + idx * a1) // 5
            elif idx == 6: v = 0
            else: v = 255
        al.append(v)
    return al

def decode_dxt(data, fmt, w, h, ph, pv):
    """Return list of RGBA rows for mip level 0.."""
    bw = max(1, ph // 4)
    bh = max(1, pv // 4)
    out = [[(0, 0, 0, 255)] * w for _ in range(h)]
    off = 0
    for by in range(bh):
        for bx in range(bw):
            blk = data[off:off + (16 if fmt != 17 else 8)]
            if fmt == 17:  # DXT1, 8 bytes
                _color_block(blk[0:8], out, bx * 4, by * 4, w, h)
            elif fmt == 18:  # DXT3, 16 bytes: explicit alpha + color
                for i in range(16):
                    a = (blk[i >> 1] >> (4 * (i & 1))) & 15
                    a = a * 17
                    x = bx * 4 + (i & 3); y = by * 4 + (i >> 2)
                    if x < w and y < h:
                        out[y][x] = (out[y][x][0], out[y][x][1], out[y][x][2], a)
                _color_block(blk[8:16], out, bx * 4, by * 4, w, h)
            elif fmt == 19:  # DXT5, 16 bytes: interpolated alpha + color
                a0 = blk[0]; a1 = blk[1]
                al = _alpha5(a0, a1, blk[2:8])
                for i in range(16):
                    x = bx * 4 + (i & 3); y = by * 4 + (i >> 2)
                    if x < w and y < h:
                        cur = out[y][x]
                        out[y][x] = (cur[0], cur[1], cur[2], al[i])
                _color_block(blk[8:16], out, bx * 4, by * 4, w, h)
            off += 16 if fmt != 17 else 8
    return out

# ---------------------- BC6H ----------------------

_BC6H_PARTITIONS = (
    (0,0,1,1, 1,1,1,1, 0,0,1,1, 1,1,1,1),
    (0,0,0,1, 0,0,0,1, 0,0,0,1, 0,0,0,1),
    (0,1,1,1, 0,0,1,1, 0,0,1,1, 0,0,1,1),
    (0,0,0,1, 0,0,1,1, 0,0,1,1, 0,1,1,1),
    (0,0,0,0, 0,0,0,1, 0,0,0,1, 0,0,1,1),
    (0,0,1,1, 0,1,1,1, 0,1,1,1, 1,1,1,1),
    (0,0,0,1, 0,0,1,1, 0,1,1,1, 1,1,1,1),
    (0,0,0,0, 0,0,0,1, 0,0,1,1, 0,1,1,1),
    (0,0,0,0, 0,0,0,0, 0,0,0,1, 0,0,1,1),
    (0,0,1,1, 0,1,1,1, 1,1,1,1, 1,1,1,1),
    (0,0,0,0, 0,0,0,1, 0,1,1,1, 1,1,1,1),
    (0,0,0,0, 0,0,0,0, 0,0,0,1, 0,1,1,1),
    (0,0,0,0, 0,0,0,0, 0,0,0,0, 0,0,0,1),
    (0,0,0,1, 0,0,0,1, 0,0,0,1, 0,0,0,1),
)

# Number of raw (delta) bits per component for each BC6H mode (16 entries, index = mode)
_BC6H_NB = (10,7,11,11,11,11,11,11,11,11,11,11,11,11)
# R/G/B endpoint bit widths per mode (for the 4 endpoint sets A0,A1,B0,B1)
_BC6H_PARTITION_MASK = (
    0x0000, 0x1111, 0x7777, 0x5677, 0x5557, 0xF777, 0x567F, 0xF55F,
    0x5555, 0xF777, 0x577F, 0x555F, 0x5555, 0x1111,
)

def _bci_extend(x, nbits):
    if nbits >= 32: return x
    if nbits >= 15:
        t = x & 0x7FFF
        return t << (nbits - 15) if (t & 0x4000) else t
    if nbits == 1: return x & 1
    if nbits == 2: return (x & 3) | ((x & 3) << 2)
    sign = (x >> (nbits - 1)) & 1
    if sign:
        return x - (1 << nbits)  # negative
    return x

def _bc6h_decode_block(blk, x0, y0, w, h, out):
    # 16-byte block. Parse mode.
    b0 = blk[0]
    mode = b0 & 0x3
    if mode == 0:
        partition = (b0 >> 2) & 0x1F
        npart = 0
        # mode 0: transform bits at b0[5:4] (deltas), rotation b0[7:6]
        # bit layout mode0:
        #   b0: mode[1:0] part[3:2]? -- actually partition is 2 bits in mode0
        # Let's implement via bit reader over the 128-bit block.
        partition = ((b0 >> 4) & 0x1)  # placeholder
        return False
    else:
        # extended modes: mode value = ((b0 >> 4) & 0x7) + ... hmm
        # Actually: bits 6:2 encode mode 1-13 plus we must handle 2-bit partition.
        mode = (b0 >> 4) | (((b0 >> 2) & 0x1) << 3)
        if mode == 0: mode = 1
        return False

def decode_bc6h(data, w, h, ph, pv):
    """BC6H decode. Implemented via bit-level reader."""
    out = [[(0, 0, 0, 255)] * w for _ in range(h)]
    bw = max(1, ph // 4); bh = max(1, pv // 4)
    off = 0
    for by in range(bh):
        for bx in range(bw):
            blk = data[off:off + 16]
            _decode_bc6h_block(blk, bx * 4, by * 4, w, h, out)
            off += 16
    return out

def _decode_bc6h_block(blk, x0, y0, w, h, out):
    # Bit stream: 128 bits, LSB-first per byte, bytes in order.
    # Build 128-bit little-endian integer.
    bits = 0
    for i in range(16):
        bits |= blk[i] << (8 * i)
    pos = 0
    def read(n):
        nonlocal pos
        v = (bits >> pos) & ((1 << n) - 1)
        pos += n
        return v
    mode = read(2)
    if mode == 0:
        npart = 1
        partition = read(2)
        rw = read(2)   # rotation / unused
        tx = read(2)   # transform (delta)
        # endpoints: for mode0, each of 6 endpoint components has 10 bits
        # order: rA0 gA0 bA0 rA1 gA1 bA1  (mode0 has no shared 10-bit base; uses full widths)
        # Actually mode0 layout: 2(partition)+2(rw)+2(tx)=6 header bits; then endpoints
        #   A0: 10 bits each, A1: 10 bits each, B0,B1: 10 bits each = 6*10=60
        endp = [read(10) for _ in range(6)]
        # delta bits: 5 bits each for mode 0 (shared transform) -> 6*5=30
        d = [read(5) for _ in range(6)]
        # index bits
        idx_bits = 4 if npart == 1 else 3
        idx = [read(idx_bits) for _ in range(16)]
    else:
        # extended mode: mode = 1..13 (only 1..5 valid with unique layouts)
        # mode stored: read(2) gave the low 2 bits (nonzero). Mode value =
        #   ((bit6..2 of first byte) )? Standard: mode field is bits 6..2?
        # Re-read: for extended modes, actual mode = ((bits >> 2) & 0xF) ...
        # We read 2 bits already. The remaining mode bits are the next 3 bits (bits 2-4? )
        # Per spec: extended mode encoding uses bits 6:2 -> 5 bits, value = mode.
        # We already consumed bits 1:0. Now read bits 6:2 = 5 bits.
        mode_ext = read(5)  # bits 2..6 of byte0? Actually should be bits 6..2.
        if mode_ext == 0:
            mode_ext = 1
        # partition count: modes 0-7 have 1 partition? no 鈥?modes with partition 1 bit
        # partition select: 2 bits for modes 0-7, 1 bit for 8-13
        npart = 1
        partition = read(2)
        # endpoints per mode: widths table
        # We'll just implement modes 0..5 fully (those actually used).
        return _bc6h_mode_full(bits, mode_ext, x0, y0, w, h, out)

    # finish mode 0 path
    _bc6h_finish(endp, d, idx, partition, npart, rw, tx, x0, y0, w, h, out)

def _bc6h_finish(endp, d, idx, partition, npart, rw, tx, x0, y0, w, h, out):
    # mode 0 uses transform (delta coding): A1/B endpoints relative to A0.
    # endp = [a0r,a0g,a0b,a1r,a1g,a1b] raw10
    # deltas: 5-bit signed
    def s5(x):
        if x >= 16: return x - 32
        return x
    a0 = [endp[0], endp[1], endp[2]]
    a1 = [endp[3], endp[4], endp[5]]
    # apply deltas for endpoints A1..B1: d indices 3,4,5 apply to A1 (comp), and B uses 0..5 too
    # In mode0 the 6 deltas: delta0..delta5 correspond to R/G/B for each of the 3 extra endpoints (A1,B0,B1)
    # Actually the transform applies: A1 = (raw10 A1) delta-encoded relative to A0. B0/B1 similar.
    # Simplified: build endpoint arrays for both subsets from full endpoints and deltas.
    b0 = [endp[0] + s5(d[0]), endp[1] + s5(d[1]), endp[2] + s5(d[2])]
    b1 = [endp[3] + s5(d[3]), endp[4] + s5(d[4]), endp[5] + s5(d[5])]
    a1 = [a0[c] + s5(d[0]) for c in range(3)]
    # alpha: extrapolate endpoint alpha for 2 subsets
    p = _BC6H_PARTITIONS[partition]
    for i in range(16):
        x = x0 + (i & 3); y = y0 + (i >> 2)
        if x >= w or y >= h: continue
        sub = p[i]
        if sub == 0:
            e0 = a0; e1 = a1
        else:
            e0 = b0; e1 = b1
        t = idx[i] / 63.0
        r = int(e0[0] + (e1[0] - e0[0]) * t + 0.5)
        g = int(e0[1] + (e1[1] - e0[1]) * t + 0.5)
        b = int(e0[2] + (e1[2] - e0[2]) * t + 0.5)
        r = max(0, min(1023, r)); g = max(0, min(1023, g)); b = max(0, min(1023, b))
        out[y][x] = (r >> 2, g >> 2, b >> 2, 255)

def _bc6h_mode_full(bits, mode, x0, y0, w, h, out):
    return

# ---------------------- BC7 ----------------------
def decode_bc7(data, w, h, ph, pv):
    # BC7 is complex; placeholder returns magenta so failures are visible.
    out = [[(255, 0, 255, 255)] * w for _ in range(h)]
    return out

# ---------------------- top-level ----------------------

GST2_FMT_WEBP = 5

def parse_header(data):
    if data[:4] != b'GST2':
        raise ValueError('not a GST2 ctex (magic=%r)' % data[:4])
    w = struct.unpack_from('<I', data, 8)[0]
    h = struct.unpack_from('<I', data, 12)[0]
    mips = data[16] & 0xFF
    pv = struct.unpack_from('<H', data, 40)[0]
    ph = struct.unpack_from('<H', data, 42)[0]
    fmt = struct.unpack_from('<I', data, 48)[0]
    is_webp = fmt == GST2_FMT_WEBP
    return dict(w=w, h=h, mips=mips, fmt=fmt, pv=pv, ph=ph, is_webp=is_webp)

_BC_DECODE = {17: 'bc1', 18: 'bc2', 19: 'bc3', 20: 'bc4', 21: 'bc5',
              22: 'bc7', 24: 'bc6'}

def decode_one(data):
    from PIL import Image
    hd = parse_header(data)
    # A few Godot imports use legacy format enums (0, 1 or 4) while
    # still storing an embedded WebP payload. Detect those by the RIFF
    # signature before attempting block-texture decoding.
    embedded_webp = (hd['fmt'] in (0, 1, 4) and
                     (data[56:60] == b'RIFF' or
                      data.find(b'RIFF', 56) >= 0))
    if hd['is_webp'] or embedded_webp:
        webp = data[56:]
        if not webp[:4] in (b'RIFF', b'VP8X', b'VP8L', b'VP8 '):
            i = data.find(b'RIFF', 56)
            if i >= 0: webp = data[i:]
        im = Image.open(io.BytesIO(webp))
        return im.convert('RGBA')
    # raw block formats: single mip level, padded to pv x ph
    import texture2ddecoder
    fmt = hd['fmt']
    w, h = hd['w'], hd['h']
    pv, ph = hd['pv'], hd['ph']
    name = _BC_DECODE.get(fmt)
    if name is None:
        raise ValueError('unsupported format enum %d' % fmt)
    bw = max(1, (pv + 3) // 4)
    bh = max(1, (ph + 3) // 4)
    bpp = 16 if name in ('bc2', 'bc3', 'bc5', 'bc6', 'bc7') else 8
    size = bw * bh * bpp
    blk = data[52:52 + size]
    fn = getattr(texture2ddecoder, 'decode_' + name)
    if len(blk) != size:
        raise ValueError('truncated block texture')
    rgba = fn(blk, bw * 4, bh * 4)  # texture2ddecoder returns BGRA
    im = Image.frombytes('RGBA', (bw * 4, bh * 4), bytes(rgba), 'raw', 'BGRA')
    if im.size != (w, h):
        im = im.crop((0, 0, w, h))
    return im

def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument('inpaths', nargs='+')
    ap.add_argument('-o', '--outdir', default='ctex_png')
    a = ap.parse_args()
    os.makedirs(a.outdir, exist_ok=True)
    from PIL import Image
    for p in a.inpaths:
        files = glob.glob(p)
        for f in files:
            try:
                d = open(f, 'rb').read()
                im = decode_one(d)
                if im is None:
                    print('  (no frame) %s' % f); continue
                out = os.path.join(a.outdir, os.path.basename(f) + '.png')
                im.save(out)
                print('  %s -> %s (%dx%d)' % (f, out, im.size[0], im.size[1]))
            except Exception as e:
                print('  ERR %s: %s' % (f, e))

if __name__ == '__main__':
    main()
