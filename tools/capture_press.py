"""Record and verify a sustained touchscreen press on a local Android emulator."""
from argparse import ArgumentParser
from pathlib import Path
from subprocess import check_output
from time import sleep

from PIL import Image

from verify_press import check


def main():
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("--serial", required=True)
    parser.add_argument("--area", type=int, nargs=4, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--seconds", type=float, default=3.0)
    opts = parser.parse_args()
    if not opts.serial.startswith("emulator-") or opts.seconds < 1:
        parser.error("Use an emulator and a hold of at least one second")
    opts.output.mkdir(parents=True, exist_ok=True)
    left, top, right, bottom = opts.area
    x, y = (left+right)//2, (top+bottom)//2

    def emu(*args):
        result = check_output(["adb", "-s", opts.serial, "emu", *map(str, args)], timeout=15)
        if b"OK" not in result or b"KO:" in result:
            raise RuntimeError(result)

    def capture(name):
        path = opts.output.resolve() / (name + ".png")
        if path.exists():
            raise FileExistsError(path)
        emu("screenrecord", "screenshot", path)
        with Image.open(path) as image:
            return image.convert("RGB")

    package = "io.github.animalisland.compose.gallery"
    window = check_output(["adb", "-s", opts.serial, "shell", "-n", "dumpsys", "window"], timeout=40)
    if not any(b"mCurrentFocus=" in line and package.encode() in line for line in window.splitlines()):
        raise SystemExit("Bring the Demo to the foreground first")
    idle = capture("rest")
    if not (0 <= left < right <= idle.width and 0 <= top < bottom <= idle.height):
        parser.error("Invalid area")
    try:
        emu("event", "mouse", x, y, 0, 1)
        sleep(opts.seconds)
        held = capture("held")
    finally:
        emu("event", "mouse", x, y, 0, 0)
    sleep(opts.seconds)
    released = capture("release")
    # On a slow emulator the next page may take several seconds to draw.
    if released.crop(opts.area).tobytes() == held.crop(opts.area).tobytes():
        sleep(max(5, opts.seconds))
        released = capture("settled")
    if released.crop(opts.area).tobytes() == held.crop(opts.area).tobytes():
        raise SystemExit("Held feedback is unchanged after release")
    check(idle, held, opts.area)
    print("PASS")


if __name__ == "__main__":
    main()
