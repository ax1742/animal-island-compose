"""Decode the pinned WOFF2 subsets into Android SFNT assets using fonttools[woff]."""

import argparse
import json
from pathlib import Path

from fontTools.ttLib import TTFont


ROOT = Path(__file__).resolve().parents[1]
FONT_DIR = ROOT / "tokens/src/main/res/font"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Verify glyph coverage and metrics without rewriting.")
    options = parser.parse_args()
    snapshot = json.loads((ROOT / "upstream-map.json").read_text(encoding="utf-8"))["upstream"]["snapshot"]
    upstream = ROOT / snapshot / "src/assets/fonts"
    FONT_DIR.mkdir(parents=True, exist_ok=True)

    for path in sorted(upstream.glob("*.woff2")):
        if path.name.startswith("noto-sans-sc-latin"):
            continue
        asset = FONT_DIR / (path.stem.replace("-", "_") + ".ttf")
        with TTFont(path, recalcTimestamp=False) as original:
            if not options.check:
                original.flavor = None
                original.save(asset)
            with TTFont(asset) as android:
                assert original.getBestCmap() == android.getBestCmap(), asset
                assert original["hmtx"].metrics == android["hmtx"].metrics, asset
                assert original["OS/2"].usWeightClass == android["OS/2"].usWeightClass, asset
                assert original["head"].unitsPerEm == android["head"].unitsPerEm, asset
                assert original["name"].getDebugName(0) == android["name"].getDebugName(0), asset
                print(f"{asset.name}: {len(android.getBestCmap())} glyph mappings, weight {android['OS/2'].usWeightClass}")


if __name__ == "__main__":
    main()
