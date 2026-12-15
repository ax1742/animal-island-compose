"""Compare idle and pressed screenshots of one rounded gallery action. Requires Pillow."""
from argparse import ArgumentParser
from pathlib import Path

from PIL import Image, ImageChops


def check(idle, held, area):
    if idle.size != held.size:
        raise ValueError("Screenshot dimensions differ")
    left, top, right, bottom = area
    if not (0 <= left < right <= idle.width and 0 <= top < bottom <= idle.height):
        raise ValueError("Area must be inside both screenshots")
    a, b = (im.crop(area) for im in (idle, held))
    difference = ImageChops.difference(a, b)
    bounds = difference.getbbox()
    if not bounds:
        raise ValueError("No visible feedback during hold")
    x0, y0, x1, y1 = bounds
    w, h = x1 - x0, y1 - y0
    if w < 20 or h < 20 or x0 == 0 or y0 == 0 or x1 == a.width or y1 == a.height:
        raise ValueError("Include the entire action and a margin, without adjacent controls")
    print(f"Feedback bounds x={left+x0}..{left+x1-1}, y={top+y0}..{top+y1-1}")
    inset = max(2, min(w, h) // 20)
    corners = [(x, y) for x in (x0+inset, x1-1-inset) for y in (y0+inset, y1-1-inset)]
    middle = ((x0+x1)//2, y0+3*inset)
    print(f"Interior {a.getpixel(middle)} -> {b.getpixel(middle)}")
    if max(difference.getpixel(middle)) < 4:
        raise ValueError("Feedback missing in the interior")
    for x, y in corners:
        print(f"Corner ({left+x},{top+y}) {a.getpixel((x,y))} -> {b.getpixel((x,y))}")
    if any(max(difference.getpixel(p)) > 1 for p in corners):
        raise ValueError("Feedback leaked into an outer corner")
    # Padded region outside the idle outline must remain untouched, including
    # the curved edges between the four corner probes and the straight sides.
    backdrop = a.getpixel((0, 0))
    leaked = sum(
        max(difference.getpixel((x, y))) > 2 and
        all(a.getpixel((xx, yy)) == backdrop for xx in range(x-1, x+2) for yy in range(y-1, y+2))
        for x in range(x0, x1) for y in range(y0, y1)
    )
    print(f"Changed pixels beyond idle outline (1px tolerance): {leaked}")
    if leaked:
        raise ValueError("Feedback extended beyond the idle outline")


def main():
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("idle", type=Path)
    parser.add_argument("held", type=Path)
    parser.add_argument("--area", type=int, nargs=4, required=True, metavar=("LEFT","TOP","RIGHT","BOTTOM"))
    args = parser.parse_args()
    try:
        with Image.open(args.idle) as a, Image.open(args.held) as b:
            check(a.convert("RGB"), b.convert("RGB"), args.area)
    except ValueError as exc:
        raise SystemExit(f"FAIL: {exc}")
    print("PASS")


if __name__ == "__main__":
    main()
