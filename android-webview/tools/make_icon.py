#!/usr/bin/env python3
"""Erzeugt das App-Symbol (PNG) in allen Android-Groessen – ohne externe Pakete.
Motiv: dunkles Tablet mit blauem Rahmen und '>_' (Terminal)."""
import os, struct, zlib

def png(size):
    bg = (11, 18, 32, 255)        # #0b1220
    blue = (77, 124, 254, 255)    # #4d7cfe
    white = (232, 238, 252, 255)  # #e8eefc
    px = [[bg] * size for _ in range(size)]
    def setpx(x, y, c):
        if 0 <= x < size and 0 <= y < size:
            px[y][x] = c
    def rect(x0, y0, x1, y1, c):
        for y in range(y0, y1):
            for x in range(x0, x1):
                setpx(x, y, c)
    def ring(x0, y0, x1, y1, t, c):
        rect(x0, y0, x1, y0 + t, c); rect(x0, y1 - t, x1, y1, c)
        rect(x0, y0, x0 + t, y1, c); rect(x1 - t, y0, x1, y1, c)
    m = max(1, size // 10)          # Rand
    t = max(1, size // 24)          # Strichstaerke Rahmen
    ring(m, m, size - m, size - m, t, blue)
    # '>_' als 5x7-Bitmap, zentriert
    gt = ["10000", "01000", "00100", "00010", "00100", "01000", "10000"]
    un = ["00000"] * 6 + ["11111"]
    block = max(1, size // 26)
    gw = (5 * block + block + 5 * block)
    gh = 7 * block
    ox = (size - gw) // 2
    oy = (size - gh) // 2
    for gi, glyph in enumerate((gt, un)):
        gx = ox + gi * (5 * block + block)
        for ry, row in enumerate(glyph):
            for rx, bit in enumerate(row):
                if bit == "1":
                    rect(gx + rx * block, oy + ry * block,
                         gx + (rx + 1) * block, oy + (ry + 1) * block, white)
    raw = b"".join(b"\x00" + b"".join(struct.pack("BBBB", *p) for p in row) for row in px)
    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
    ihdr = struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0)
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr)
            + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))

ROOT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res")
SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
for density, size in SIZES.items():
    d = os.path.join(ROOT, f"drawable-{density}")
    os.makedirs(d, exist_ok=True)
    with open(os.path.join(d, "ic_launcher.png"), "wb") as f:
        f.write(png(size))
    print("icon", density, size)
print("OK")
