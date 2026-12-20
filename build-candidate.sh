#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
# Preserve installed app state and package identity. Build from this checkout only, with its own
# package-restricted fixtures and a disposable test certificate. Never use the user's private signer.
base=$(pwd); d=$(mktemp -d "$base/build-candidate.XXXXXX")
cp -r AndroidManifest.xml src res assets tests build-ocr.sh "$d/"
mkdir -p "$d/tools"
cp -r tools/legacy "$d/tools/"
ln -s "$base/upstream" "$d/upstream"
cd "$d"
python3 - <<'PY'
from pathlib import Path
for f in [Path('AndroidManifest.xml'), *Path('src').rglob('*.java'),*Path('tests').rglob('*.java')]:
 s=f.read_text().replace('app.practice','app.practice.candidate'); f.write_text(s)
p=Path('res/values/strings.xml');p.write_text(p.read_text().replace('<string name="app_name">题目速读','<string name="app_name">题目速读·验收'))
p=Path('build-ocr.sh');s=p.read_text().replace('"app.practice.$x"','"app.practice.candidate.$x"').replace('"$D/classes/app/practice/"','"$D/classes/app/practice/candidate/"');p.write_text(s)
PY
bash build-ocr.sh
mkdir -p "$base/build"
cp build/PracticeReader-0.9-integration-arm64.apk "$base/build/PracticeReader-0.9-candidate-arm64.apk"
