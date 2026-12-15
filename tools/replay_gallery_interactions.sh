#!/usr/bin/env bash
# Run from the repo root on the dedicated API 30 fixture. Output is a new folder.
set -euo pipefail
serial=${1:?Expected local emulator serial}
[[ "$serial" == emulator-* ]] || exit 2
dir=${2:?Expected new output folder}
mkdir "$dir"
dir=$(cd "$dir" && pwd)
adb -s "$serial" shell -n am start -W -f 0x10008000 -n io.github.animalisland.compose.gallery/.MainActivity
snap(){ adb -s "$serial" emu screenrecord screenshot "$dir/$1.png" >/dev/null; }
touchscreen(){ adb -s "$serial" emu event mouse "$1" "$2" 0 "$3" >/dev/null; }
tap(){ touchscreen "$1" "$2" 1; sleep 0.25; touchscreen "$1" "$2" 0; }
wait_pixel(){
 local i file=$1 x=$2 y=$3 color=$4
 for i in $(seq 1 55); do
    snap "$file"
    if python3 -c "from PIL import Image; exit(int(Image.open('$dir/$file.png').getpixel(($x,$y))[:3] != ($color)))"; then echo "Ready $file"; return; fi
    sleep 1
 done
 echo "Timeout: $file"; return 1
}
wait_pixel home 75 256 240,232,216
python3 tools/capture_press.py --serial "$serial" --seconds 5 --output "$dir/directory" --area 23 244 171 312 | tee "$dir/press-directory.log"
wait_pixel button 210 565 240,232,216
tap 110 335
wait_pixel dark 110 322 52,43,32
tap 360 265
wait_pixel reduced 360 245 35,62,56
for i in 1 2 3; do
    tap 240 588
    wait_pixel "primary$i" 210 565 35,62,56
    tap 90 588
    wait_pixel "default$i" 90 565 35,62,56
done
touchscreen 240 588 1; sleep 4; snap variant-held; touchscreen 240 588 0
wait_pixel active 210 565 35,62,56
touchscreen 145 420 1; sleep 6; snap primary-held
touchscreen 460 424 1; sleep 1; touchscreen 460 424 0; sleep 4; snap primary-cancel
touchscreen 145 420 1; sleep 4; touchscreen 145 420 0; sleep 4; snap primary-release
python3 tools/verify_gallery_interactions.py "$dir"
