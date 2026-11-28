#!/usr/bin/env python3
"""Convert the original "Phone theme" PNG folder into the app's WebP resources.

Usage: python3 tools/convert_assets.py "/path/to/Phone theme"

Writes:
  app/src/main/res/drawable-nodpi/icon_<colour>_<n>.webp     (icon pack)
  app/src/main/res/drawable-nodpi/widget_<colour>_<n>.webp   (home-screen widgets, trimmed)
  app/src/main/assets/wallpapers/<group>/<set>/<n>.webp      (full wallpapers)
  app/src/main/assets/thumbs/<group>/<set>/<n>.webp          (grid thumbnails)
Existing outputs are skipped, so the script can be re-run as more files arrive.
"""
import re
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app/src/main/res/drawable-nodpi"
ASSETS = ROOT / "app/src/main/assets"

COLOURS = {
    "main color": "main",
    "black & white": "bw",
    "blue purple color": "bluepurple",
    "green red color": "greenred",
    "red grey color": "redgrey",
}
GROUPS = {
    "homescreen wallpapers": "home",
    "lockscreen wallpapers": "lock",
    "illustrated wallpapers": "illustrated",
}
WALL_MAX = (1440, 3200)   # plenty for current phone screens
THUMB_W = 360


def num(name):
    m = re.search(r"(\d+)", name)
    return int(m.group(1)) if m else 0


def slug(s):
    s = s.lower().replace(" background", "").replace(" wallpapers", "")
    return re.sub(r"[^a-z0-9]+", "_", s).strip("_")


def save(im, out, quality):
    if out.exists():
        return False
    out.parent.mkdir(parents=True, exist_ok=True)
    im.save(out, "WEBP", quality=quality, method=6)
    return True


def colour_key(folder):
    for k, v in COLOURS.items():
        if folder.startswith(k):
            return v
    raise SystemExit(f"Unknown colourway folder: {folder}")


def main(src):
    base = Path(src) / "android"
    made = 0
    for p in sorted((base / "android icons").glob("*/*.png")):
        out = RES / f"icon_{colour_key(p.parent.name)}_{num(p.name):02d}.webp"
        if not out.exists():
            made += save(Image.open(p).convert("RGBA"), out, 90)
    for p in sorted((base / "android widgets").glob("*/*.png")):
        out = RES / f"widget_{colour_key(p.parent.name)}_{num(p.name):02d}.webp"
        if not out.exists():
            im = Image.open(p).convert("RGBA")
            box = im.getchannel("A").getbbox()
            if box:
                im = im.crop(box)
            made += save(im, out, 90)
    for p in sorted((base / "android wallpapers").glob("*/*/*.png")):
        group = GROUPS[p.parent.parent.name]
        sset = slug(p.parent.name)
        n = num(p.name)
        # illustrated sets have "border wallpaper N" plus one "wallpaper no border"
        stem = "00" if "no border" in p.name else f"{n:02d}"
        full = ASSETS / "wallpapers" / group / sset / f"{stem}.webp"
        thumb = ASSETS / "thumbs" / group / sset / f"{stem}.webp"
        if full.exists() and thumb.exists():
            continue
        im = Image.open(p).convert("RGB")
        if not full.exists():
            w = im.copy()
            w.thumbnail(WALL_MAX, Image.LANCZOS)
            made += save(w, full, 85)
        t = im.copy()
        t.thumbnail((THUMB_W, THUMB_W * 3), Image.LANCZOS)
        made += save(t, thumb, 75)
    print(f"wrote {made} files")


if __name__ == "__main__":
    main(sys.argv[1])
