#!/usr/bin/env bash
# Use a dedicated API 30 emulator, 540 x 1110, 220 dpi, default font scale.
set -euo pipefail
serial=${1:?Expected local emulator serial}
output=${2:?Expected a new output directory}
[[ "$serial" == emulator-* ]] || exit 2
tools=$(cd "$(dirname "$0")" && pwd)
mkdir "$output"
out=$(cd "$output" && pwd)
device=(adb -s "$serial")
pkg=io.github.animalisland.compose.gallery
"${device[@]}" shell -n am start -W -f 0x10008000 -n "$pkg/.MainActivity"
sleep 4

capture() {
    "${device[@]}" emu screenrecord screenshot "$out/$1.png" >/dev/null
}
touch() {
    "${device[@]}" emu event mouse "$1" "$2" 0 "$3" >/dev/null
}
tap() {
    touch "$1" "$2" 1
    sleep 0.25
    touch "$1" "$2" 0
    sleep 4
}
button() {
    capture "$1-rest"
    trap 'touch 145 420 0' EXIT
    touch 145 420 1
    sleep 8
    capture "$1-held"
    touch 145 420 0
    trap - EXIT
    sleep 4
    capture "$1-release"
}
verify_chip() {
    local name=$1
    shift
    python3 "$tools/capture_press.py" --serial "$serial" --output "$out/$name" --seconds 5 --area "$@"
}
verify_chip directory 23 244 171 312
button default
verify_chip variant 175 552 330 621
button primary
tap 110 335
button night
tap 360 265
button reduced
tap 90 267
capture restored
python3 "$tools/verify_button_frames.py" "$out"
