#!/usr/bin/env bash
set -euo pipefail
S=${ANDROID_HOME:?Set ANDROID_HOME}
P=$S/platforms/android-35/android.jar
T=$S/build-tools/35.0.0
AAR=upstream/tess.aar
[[ ! -d build/ocr ]] || { echo "请为此源码快照使用干净的 build/ocr 输出路径" >&2; exit 1; }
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
mkdir -p "$D/legacy"
pkg="$(sed -n 's/^package \([a-zA-Z0-9_.]*\);$/\1/p' src/app/practice/LocalOcr.java)"
test -n "$pkg"
sed "s/^package app.practice;/package $pkg;/" tools/legacy/RapidLocal.java.in > "$D/legacy/RapidLocal.java"
sources=()
for f in src/app/practice/*.java; do
  case "$f" in */RapidLocal.java|*/RapidLocalGeometry.java) ;; *) sources+=("$f");; esac
done
javac -source 8 -target 8 -encoding UTF-8 -cp "$D/android-host.jar:$D/tess-wrapper.jar" -d "$D/classes" "${sources[@]}" "$D/legacy/RapidLocal.java"
javac -encoding UTF-8 -d "$D/test" tests/*.java src/app/practice/{Align,WindowPolicy,ClickGuard,OcrPolicy,Core,Vision,ShotPolicy,Pages,Answers,CaptureGate,BatchText,Drafts,Settle,OwnedAuto}.java
for x in AlignmentTest WindowTest ClickGuardTest OcrPolicyTest CoreTest VisionTest ShotPolicyTest PagesTest AnswersTest IntegrationTest BatchTextTest CandidateTest; do java -cp "$D/test" "app.practice.$x"; done
"$T/aapt2" compile --dir res -o "$D/res.zip"
"$T/aapt2" link -I "$P" -A assets --manifest AndroidManifest.xml -o "$D/raw.apk" "$D/res.zip"
"$T/d8" --min-api 26 --lib "$P" --output "$D/dex" "$D/tess-wrapper.jar" "$D/classes/app/practice/"*.class
zip -jq "$D/raw.apk" "$D/dex/classes.dex"
(cd "$D/pkg"; zip -qr ../raw.apk assets lib)
"$T/zipalign" -f 4 "$D/raw.apk" "$D/aligned.apk"
if [[ ! -f build/debug.p12 ]]; then keytool -genkeypair -keyalg RSA -keysize 2048 -keystore build/debug.p12 -storepass android -alias practice-debug -dname 'CN=Practice Prototype Debug' -validity 3650; fi
"$T/apksigner" sign --ks build/debug.p12 --ks-pass pass:android --out build/PracticeReader-0.9-integration-arm64.apk "$D/aligned.apk"
"$T/apksigner" verify --verbose build/PracticeReader-0.9-integration-arm64.apk
