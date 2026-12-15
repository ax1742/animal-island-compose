"""Verify dark-mode option taps, cancellation and release in the API 30 button fixture."""
from pathlib import Path
from argparse import ArgumentParser
from PIL import Image, ImageChops
from verify_press import check


def verify(folder):
    def capture(name):
        with Image.open(folder / (name + ".png")) as source:
            if source.size != (540, 1110):
                raise ValueError("Reference device must be 540 x 1110, 220 dpi")
            return source.convert("RGB")

    def expect(test, reason):
        if not test:
            raise ValueError(reason)

    def compare(a, b, area):
        return ImageChops.difference(a.crop(area), b.crop(area)).getbbox() is None

    selected = (35, 62, 56)
    unselected = (52, 43, 32)
    for i in range(1, 4):
        for variant, expected in (("primary", (unselected, selected)), ("default", (selected, unselected))):
            screen = capture(variant + str(i))
            colors = (screen.getpixel((90, 565)), screen.getpixel((210, 565)))
            expect(colors == expected, f"{variant} tap {i}: {colors} != {expected}")
            expect(screen.getpixel((110,322)) == unselected, "Theme feedback stuck")
            expect(screen.getpixel((360,245)) == selected, "Motion feedback stuck")
        print(f"Primary -> Default, pass {i}: selected and unselected colors restored")

    check(capture("default3"), capture("variant-held"), (175,552,330,621))
    idle, pressed, cancelled, released = map(capture, ["active","primary-held","primary-cancel","primary-release"])
    box = (18,382,278,464)
    activation = (28,468,264,506)
    for image in (pressed, cancelled):
        expect(compare(idle, image, activation), "Activation before release or after cancel")
    expect(not compare(idle, released, activation), "Missing activation on release")
    expect(not compare(idle, pressed, box), "No press state")
    for image in (pressed, cancelled, released):
        expect(image.getpixel((210,565)) == selected, "Stale option overlay")
    for image in (cancelled, released):
        expect(compare(idle, image, box), "Button did not recover")
    shadows = [sum(im.getpixel((145,y)) == (189,174,160) for y in range(445,465))
               for im in (idle, pressed, cancelled, released)]
    expect(shadows == [6,1,6,6], f"Unexpected shadow profile {shadows}")
    print("PASS: press, drag out, release. Shadow profile", shadows)


if __name__ == "__main__":
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("folder", type=Path)
    try:
        verify(parser.parse_args().folder)
    except ValueError as e:
        raise SystemExit(f"FAIL: {e}")
