#!/usr/bin/env bash
# Captures README screenshots of the sample's in-app gallery on a running Wear OS emulator.
# The gallery draws the same documents the watch gets, but inside the app and not on the widget surface.
set -euo pipefail
source "$(dirname "$0")/screenshot-lib.sh"

install_sample
for scene in ring bars counter stat rows small small-charts; do
  fresh_launch --es scene "$scene"
  wait_for_scene "$scene" 90
  capture "gallery-$scene" "In-app gallery"
done
