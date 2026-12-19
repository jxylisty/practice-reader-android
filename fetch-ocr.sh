#!/usr/bin/env bash
set -euo pipefail
mkdir -p upstream
curl -fSL --retry 2 https://jitpack.io/cz/adaptech/tesseract4android/tesseract4android/4.9.0/tesseract4android-4.9.0.aar -o upstream/tess.aar
curl -fSL --retry 2 https://raw.githubusercontent.com/tesseract-ocr/tessdata_fast/4.1.0/chi_sim.traineddata -o upstream/chi_sim.traineddata
printf '%s\n' 'bce5d6413a1a5ae3d7240033fbbc851ba3217d0a08d9769400e17a077f42cb2a  upstream/tess.aar' 'a5fcb6f0db1e1d6d8522f39db4e848f05984669172e584e8d76b6b3141e1f730  upstream/chi_sim.traineddata' | sha256sum -c -
