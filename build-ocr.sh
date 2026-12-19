#!/usr/bin/env bash
set -euo pipefail
S=${ANDROID_HOME:?Set ANDROID_HOME}
P=$S/platforms/android-35/android.jar
T=$S/build-tools/35.0.0
AAR=upstream/tess.aar
mkdir -p build/ocr/{classes,dex,test,pkg/assets/tessdata,pkg/lib}
D=build/ocr
python3 - "$P" "$D/android-host.jar" <<'PY'
import sys,zipfile
with zipfile.ZipFile(sys.argv[1]) as a,zipfile.ZipFile(sys.argv[2],'w',zipfile.ZIP_DEFLATED) as b:
 for n in a.namelist():
  if n.endswith('.class') and n.startswith(('android/','dalvik/','org/json/')): b.writestr(n,a.read(n))
PY
unzip -p "$AAR" classes.jar > "$D/tess-wrapper.jar"
unzip -qo "$AAR" 'jni/arm64-v8a/*.so' -d "$D/pkg"
mkdir -p "$D/pkg/lib/arm64-v8a"
cp "$D/pkg/jni/arm64-v8a/"*.so "$D/pkg/lib/arm64-v8a/"
cp upstream/chi_sim.traineddata "$D/pkg/assets/tessdata/"
javac --release 8 -encoding UTF-8 -cp "$D/android-host.jar:$D/tess-wrapper.jar" -d "$D/classes" src/app/practice/*.java
javac -encoding UTF-8 -d "$D/test" tests/*.java src/app/practice/{Align,WindowPolicy,ClickGuard,OcrPolicy,Core,Vision,ShotPolicy,Pages,Answers}.java
for x in AlignmentTest WindowTest ClickGuardTest OcrPolicyTest CoreTest VisionTest ShotPolicyTest PagesTest AnswersTest; do java -cp "$D/test" "app.practice.$x"; done
"$T/aapt2" compile --dir res -o "$D/res.zip"
"$T/aapt2" link -I "$P" --manifest AndroidManifest.xml -o "$D/raw.apk" "$D/res.zip"
"$T/d8" --min-api 26 --lib "$P" --output "$D/dex" "$D/tess-wrapper.jar" "$D/classes/app/practice/"*.class
zip -jq "$D/raw.apk" "$D/dex/classes.dex"
(cd "$D/pkg"; zip -qr ../raw.apk assets lib)
"$T/zipalign" -f 4 "$D/raw.apk" "$D/aligned.apk"
if [[ ! -f build/debug.p12 ]]; then keytool -genkeypair -keyalg RSA -keysize 2048 -keystore build/debug.p12 -storepass android -alias practice-debug -dname 'CN=Practice Prototype Debug' -validity 3650; fi
"$T/apksigner" sign --ks build/debug.p12 --ks-pass pass:android --out build/PracticeReader-0.7-fold-dedupe-arm64.apk "$D/aligned.apk"
"$T/apksigner" verify --verbose build/PracticeReader-0.7-fold-dedupe-arm64.apk
