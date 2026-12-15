"""Check Button demo frame sequences for the 540x1110, 220dpi API 30 fixture."""
from argparse import ArgumentParser
from pathlib import Path

from PIL import Image, ImageChops


def require(ok, message):
    if not ok:
        raise ValueError(message)


def verify(folder):
    def frame(name):
        with Image.open(folder / (name + ".png")) as file:
            require(file.size == (540, 1110), "Expected a 540x1110 capture")
            return file.convert("RGB")

    def same_area(a, b, area):
        return ImageChops.difference(a.crop(area), b.crop(area)).getbbox() is None

    label = (28, 468, 264, 506)
    button = (18, 382, 278, 464)
    corners = [(x, y) for x in (30, 262) for y in (394, 451)]
    for name in ("default", "primary", "night", "reduced"):
        images = [frame(name+"-"+state) for state in ("rest", "held", "release")]
        idle, held, released = images
        require(same_area(idle, held, label), f"{name} activated before release")
        require(not same_area(held, released, label), f"{name} did not update after release")
        require(same_area(idle, released, button), f"{name} stayed pressed")
        require(not same_area(idle, held, button), f"{name} has no press feedback")
        for x, y in corners:
            require(idle.getpixel((x,y)) == held.getpixel((x,y)), f"{name} leaked to ({x},{y})")
        if name != "default":
            depths = [sum(im.getpixel((145,y)) == (189,174,160) for y in range(445,465)) for im in images]
            require(depths == [6,1,6], f"{name} unexpected shadow thickness {depths}")
            print(name, "opaque shadow pixels (idle, pressed, released)", depths)
        else:
            print(name, "outline changed during hold and recovered on release")
    for state in ("rest", "held", "release"):
        require(same_area(frame("night-"+state), frame("reduced-"+state), button),
                f"Off and Normal disagree in {state}")
    for state, active in [("night-release", 90), ("reduced-release", 360), ("restored", 90)]:
        im = frame(state)
        for x in (90, 215, 360):
            expected = (35,62,56) if x == active else (52,43,32)
            require(im.getpixel((x,245)) == expected, f"Motion chip stuck at {state}, x={x}")
        require(im.getpixel((110,322)) == (52,43,32), f"Theme chip stuck at {state}")
    print("PASS: normal/off endpoints match and theme/motion controls recover after switching")


if __name__ == "__main__":
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path)
    try:
        verify(parser.parse_args().directory)
    except ValueError as exc:
        raise SystemExit(f"FAIL: {exc}")
