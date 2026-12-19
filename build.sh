#!/usr/bin/env bash
set -euo pipefail
S=${ANDROID_HOME:?Set ANDROID_HOME to Android SDK root}
P=$S/platforms/android-35/android.jar
T=$S/build-tools/35.0.0
mkdir -p build/classes build/dex build/test
python3 - "$P" <<'PY'
import sys,zipfile
with zipfile.ZipFile(sys.argv[1]) as a,zipfile.ZipFile('build/android-host.jar','w',zipfile.ZIP_DEFLATED) as b:
 for n in a.namelist():
  if n.endswith('.class') and n.startswith(('android/','dalvik/','org/json/')): b.writestr(n,a.read(n))
PY
javac --release 8 -encoding UTF-8 -cp build/android-host.jar -d build/classes src/app/practice/*.java
javac -encoding UTF-8 -d build/test tests/AlignmentTest.java src/app/practice/Align.java
java -cp build/test app.practice.AlignmentTest
javac -encoding UTF-8 -d build/test tests/WindowTest.java src/app/practice/WindowPolicy.java
java -cp build/test app.practice.WindowTest
javac -encoding UTF-8 -d build/test tests/ClickGuardTest.java src/app/practice/ClickGuard.java
java -cp build/test app.practice.ClickGuardTest
"$T/aapt2" compile --dir res -o build/res.zip
"$T/aapt2" link -I "$P" --manifest AndroidManifest.xml -o build/raw.apk build/res.zip
"$T/d8" --min-api 26 --lib "$P" --output build/dex build/classes/app/practice/*.class
zip -jq build/raw.apk build/dex/classes.dex
"$T/zipalign" -f 4 build/raw.apk build/aligned.apk
if [[ ! -f build/debug.p12 ]]; then
 keytool -genkeypair -keyalg RSA -keysize 2048 -keystore build/debug.p12 -storepass android -alias practice-debug -dname 'CN=Practice Prototype Debug' -validity 3650
fi
"$T/apksigner" sign --ks build/debug.p12 --ks-pass pass:android --out build/PracticeReader-0.3.1.apk build/aligned.apk
"$T/apksigner" verify --verbose build/PracticeReader-0.3.1.apk
