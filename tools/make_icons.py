"""Draws the 15x15 Options sprite in the look of the game's icons (white, dark drop shadow to the
bottom right, like icon/accessibility) and the 504x504 mod icon (a big gear on a flat colour).

Run with PIL: python tools/make_icons.py
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/options-icon"

WHITE = (252, 252, 252, 255)
SHADOW = (42, 42, 42, 255)

# 11x11 gear plus a 1 px shadow = 12x12, in rows 1..12 and columns 1..12 of the 15x15 sprite.
# The icon button draws the sprite at (x + 3, y + 3) (20 / 2 - 15 / 2), so this puts the gear on
# button columns 4..15 and rows 4..15: centred left to right, and at the same height as the
# game's friends icon and Mod Menu's and Flashback's icons (measured on a screenshot, 2026-12-02).
GEAR = [
    "....###....",
    ".##.###.##.",
    ".#########.",
    "..#######..",
    "####...####",
    "####...####",
    "####...####",
    "..#######..",
    ".#########.",
    ".##.###.##.",
    "....###....",
]


def sprite():
    im = Image.new("RGBA", (15, 15), (0, 0, 0, 0))
    white = {(x + 1, y + 1) for y, row in enumerate(GEAR) for x, c in enumerate(row) if c == "#"}
    for x, y in white:
        for dx, dy in ((1, 0), (0, 1)):
            p = (x + dx, y + dy)
            if p not in white:
                im.putpixel(p, SHADOW)
    for p in white:
        im.putpixel(p, WHITE)
    return im


# The mod icon: like the other mods' icons (Random Teleport, Centered Loading Bar), a flat colour
# and one big pixel symbol with a shadow like the game's text, on a 28x28 grid scaled 18x to 504.
BIG_GEAR = [
    "........####........",
    "........####........",
    "...##..######..##...",
    "..####.######.####..",
    "..################..",
    "...##############...",
    "....############....",
    "...######..######...",
    "#######......#######",
    "#######......#######",
    "#######......#######",
    "#######......#######",
    "...######..######...",
    "....############....",
    "...##############...",
    "..################..",
    "..####.######.####..",
    "...##..######..##...",
    "........####........",
    "........####........",
]
BACKGROUND = (59, 107, 176, 255)
BIG_SHADOW = (27, 48, 79, 255)


def mod_icon():
    im = Image.new("RGBA", (28, 28), BACKGROUND)
    white = {(x + 4, y + 4) for y, row in enumerate(BIG_GEAR) for x, c in enumerate(row) if c == "#"}
    for x, y in white:
        if (x + 1, y + 1) not in white:
            im.putpixel((x + 1, y + 1), BIG_SHADOW)
    for p in white:
        im.putpixel(p, WHITE)
    return im.resize((504, 504), Image.NEAREST)


def main():
    s = sprite()
    out = ASSETS / "textures/gui/sprites/icon/options.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    s.save(out)
    mod_icon().save(ASSETS / "icon.png")


main()
