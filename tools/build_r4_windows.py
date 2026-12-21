
from pathlib import Path
import hashlib,os,secrets,shutil,subprocess as sp,tempfile,zipfile
root=Path(__file__).resolve().parent.parent
sdk=Path(os.environ.get('ANDROID_HOME',r'D:\AndroidSdk'))
platform=sdk/'platforms/android-35/android.jar'
bt=sdk/'build-tools/35.0.0'
up=Path(os.environ.get('SHITI_TESS_INPUT',str(root/'upstream')))
ort=Path(os.environ['SHITI_ORT_AAR'])
assets=Path(os.environ['SHITI_RAPID_ASSETS'])
pure='Align WindowPolicy ClickGuard OcrPolicy Core Vision ShotPolicy Pages Answers CaptureGate BatchText Drafts Settle OwnedAuto'.split()
application=os.environ.get('SHITI_APP_ID','app.practice.integrated.r4')
label=os.environ.get('SHITI_APP_LABEL','\u62fe\u9898 R4')
version=os.environ.get('SHITI_APP_VERSION','0.9-r4')
version_code=os.environ.get('SHITI_APP_CODE','14')
assert all(x.isidentifier() for x in application.split('.')) and version_code.isdigit()
pins={
 'tess.aar':'bce5d6413a1a5ae3d7240033fbbc851ba3217d0a08d9769400e17a077f42cb2a',
 'chi_sim.traineddata':'a5fcb6f0db1e1d6d8522f39db4e848f05984669172e584e8d76b6b3141e1f730',
}
for name,val in pins.items():
 if hashlib.sha256((up/name).read_bytes()).hexdigest()!=val: raise SystemExit('Tesseract input pin mismatch: '+name)
if hashlib.sha256(ort.read_bytes()).hexdigest()!='e97540ca78fe36f6fe2013f82843414fb843b6c7681fb04644cba5e1406662dd':
 raise SystemExit('ONNX Runtime Android 1.29.0 AAR pin mismatch')
with zipfile.ZipFile(ort) as z:
 ort_entries=['classes.jar','jni/arm64-v8a/libonnxruntime.so','jni/arm64-v8a/libonnxruntime4j_jni.so']
 for n in ort_entries:
  if n not in z.namelist():raise SystemExit('missing ORT Android input: '+n)
asset_pins={'models/det.onnx': 'd2a7720d45a54257208b1e13e36a8479894cb74155a5efe29462512d42f49da9', 'models/rec.onnx': '48fc40f24f6d2a207a2b1091d3437eb3cc3eb6b676dc3ef9c37384005483683b', 'frames/recognition-dictionary.utf8': '28b2362ad4ab2dc38769aa72feb535e3a9ddb3fd2a7585a05920e6393b1dc7f7'}
for n,expected in asset_pins.items():
 if hashlib.sha256((assets/n).read_bytes()).hexdigest()!=expected:raise SystemExit('RapidOCR input pin mismatch: '+n)
dest=root/'build';dest.mkdir(exist_ok=True)
d=Path(tempfile.mkdtemp(prefix='r4-',dir=dest))
for name in ('src','res','tests','assets'):
 shutil.copytree(root/name,d/name)
shutil.copy2(root/'AndroidManifest.xml',d)
for f in [d/'AndroidManifest.xml',*(d/'src').rglob('*.java'),*(d/'tests').glob('*.java')]:
 t=f.read_text(encoding='utf-8').replace('app.practice',application)
 if f.name=='AndroidManifest.xml':
  t=t.replace('versionCode="10"',f'versionCode="{version_code}"').replace('0.9-integration',version)
 f.write_text(t,encoding='utf-8')
strings=d/'res/values/strings.xml'
strings.write_text(strings.read_text(encoding='utf-8').replace('\u9898\u76ee\u901f\u8bfb',label),encoding='utf-8')
for n in ('classes','testclasses','dex'):(d/n).mkdir()
def run(*args,**kw):
 sp.run(list(map(str,args)),cwd=d,check=True,**kw)
aw=d/'android-host.jar'; tess=d/'tess.jar'; wrap=d/'ort.jar'
with zipfile.ZipFile(platform) as z,zipfile.ZipFile(aw,'w',zipfile.ZIP_DEFLATED) as out:
 for n in z.namelist():
  if n.endswith('.class') and n.startswith(('android/','dalvik/','org/json/')):out.writestr(n,z.read(n))
with zipfile.ZipFile(up/'tess.aar') as z:tess.write_bytes(z.read('classes.jar'))
with zipfile.ZipFile(ort) as z:wrap.write_bytes(z.read('classes.jar'))
source=d/'src/app/practice'
for f in source.glob('*.java'):
 if '\ufffd' in f.read_text(encoding='utf-8'):raise SystemExit('source encoding: '+f.name)
run('javac','--release','8','-encoding','UTF-8','-cp',os.pathsep.join(map(str,(aw,tess,wrap))),'-d',d/'classes',*source.glob('*.java'))
tests=sorted((d/'tests').glob('*.java'))
run('javac','-encoding','UTF-8','-d',d/'testclasses',*tests,*(source/(n+'.java') for n in pure))
for t in tests:run('java','-cp',d/'testclasses',application+'.'+t.stem)
run(bt/'aapt2.exe','compile','--dir','res','-o','res.zip')
run(bt/'aapt2.exe','link','-I',platform,'-A','assets','--manifest','AndroidManifest.xml','-o','raw.apk','res.zip')
code=d/'app.jar'
with zipfile.ZipFile(code,'w',zipfile.ZIP_DEFLATED) as z:
 for f in (d/'classes').rglob('*.class'):z.write(f,f.relative_to(d/'classes').as_posix())
run('java','-cp',bt/'lib/d8.jar','com.android.tools.r8.D8','--min-api','26','--lib',platform,'--output',d/'dex',tess,wrap,code)
with zipfile.ZipFile(d/'raw.apk','a',zipfile.ZIP_DEFLATED) as out:
 for f in (d/'dex').glob('*.dex'):out.write(f,f.name)
 out.write(up/'chi_sim.traineddata','assets/tessdata/chi_sim.traineddata')
 for n in asset_pins:out.write(assets/n,'assets/'+n)
 for archive in (ort,up/'tess.aar'):
  with zipfile.ZipFile(archive) as z:
   for n in z.namelist():
    if n.startswith('jni/arm64-v8a/') and n.endswith('.so'):
     out.writestr(n.replace('jni/','lib/',1),z.read(n))
run(bt/'zipalign.exe','-f','-P','16','4','raw.apk','aligned.apk')
# Local-only preview signing, unrelated to any installed version or credentials.
env=os.environ.copy()
env['SHITI_EPHEMERAL_PASSWORD']=secrets.token_hex(24)
key=d/'fresh-preview.p12'
run('keytool','-genkeypair','-storetype','PKCS12','-keystore',key,'-alias','preview',
    '-storepass:env','SHITI_EPHEMERAL_PASSWORD','-keypass:env','SHITI_EPHEMERAL_PASSWORD',
    '-keyalg','RSA','-keysize','2048','-validity','365','-dname','CN=Shiti R4 Independent Preview',env=env)
out=d/f'Shiti-{version}-arm64.apk'
run(bt/'apksigner.bat','sign','--ks',key,'--ks-pass','env:SHITI_EPHEMERAL_PASSWORD','--out',out,'aligned.apk',env=env)
run(bt/'apksigner.bat','verify','--verbose',out)
run(bt/'zipalign.exe','-c','-P','16','4',out)
print('ARTIFACT',out,hashlib.sha256(out.read_bytes()).hexdigest())
