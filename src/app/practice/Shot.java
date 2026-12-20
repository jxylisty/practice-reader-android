package app.practice;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.view.Display;
import java.io.ByteArrayOutputStream;

/** API 30+ AccessibilityService screenshot + gesture wrappers, isolated so older runtimes never verify them. */
final class Shot {
 interface Done { void ok(Frame frame); void fail(String message); }

 static final class Frame {
  final byte[] jpeg; final String info; final byte[] sig;
  Frame(byte[] j, String i, byte[] s){jpeg=j;info=i;sig=s;}
 }

 private static final Handler MAIN = new Handler(Looper.getMainLooper());
 private static final int MAX_SIDE = 3200;
 private static Handler IO;

 /** Background worker for bitmap copy/scale/JPEG encode/signature, so captures do not block the UI thread. */
 private static synchronized Handler io(){
  if(IO==null){HandlerThread t=new HandlerThread("shot-io");t.start();IO=new Handler(t.getLooper());}
  return IO;
 }

 private Shot(){}

 /**
  * Captures only the explicitly selected accessibility window (API 34+).
  * Fail closed on missing or secure windows; no full-display fallback.
  */
 static void capture(final AccessibilityService svc, final int windowId, final Done done){
  if(!ShotPolicy.supportsWindow(Build.VERSION.SDK_INT)||windowId<0){done.fail("无法安全截取指定窗口，请手动选图");return;}
  try{
   svc.takeScreenshotOfWindow(windowId,MAIN::post,new AccessibilityService.TakeScreenshotCallback(){
    @Override public void onSuccess(AccessibilityService.ScreenshotResult r){io().post(()->handle(r,"指定窗口 · ",done));}
    @Override public void onFailure(int code){done.fail(ShotPolicy.failure(code));}
   });
  }catch(RuntimeException e){done.fail("窗口截屏被拒绝");}
 }
 private static void handle(AccessibilityService.ScreenshotResult result, String prefix, Done done){
  HardwareBuffer buffer=null;
  try{
   buffer=result.getHardwareBuffer();
   Bitmap hardware=Bitmap.wrapHardwareBuffer(buffer, result.getColorSpace());
   if(hardware==null){done.fail("系统返回的截图无法解码");return;}
   int w=hardware.getWidth(), h=hardware.getHeight();
   Bitmap full=hardware.copy(Bitmap.Config.ARGB_8888,false);
   hardware.recycle();
   if(full==null){done.fail("系统返回的截图无法复制");return;}
   int s=ShotPolicy.sampleFor(w,h,MAX_SIDE);
   if(s==0){full.recycle();done.fail("截屏尺寸异常 "+w+"x"+h);return;}
   Bitmap scaled=s>1?Bitmap.createScaledBitmap(full,(w+s-1)/s,(h+s-1)/s,true):full;
   int outW=scaled.getWidth(), outH=scaled.getHeight();
   byte[] sig=signature(scaled);
   ByteArrayOutputStream out=new ByteArrayOutputStream();
   int quality=85;
   scaled.compress(Bitmap.CompressFormat.JPEG,quality,out);
   while(out.size()>Vision.MAX_JPEG_BYTES&&quality>40){out.reset();quality-=15;scaled.compress(Bitmap.CompressFormat.JPEG,quality,out);}
   if(scaled!=full)scaled.recycle();
   full.recycle();
   byte[] jpeg=out.toByteArray();
   if(!Vision.fits(jpeg)){done.fail("截屏压缩后仍过大（"+jpeg.length+" 字节）；已放弃上传");return;}
   done.ok(new Frame(jpeg,prefix+"原图 "+w+"x"+h+"，缩放 1/"+s+" → "+outW+"x"+outH+"，JPEG "+Math.max(1,jpeg.length/1024)+" KB，质量 "+quality,sig));
  }catch(Throwable t){
   done.fail("处理截屏失败："+t.getClass().getSimpleName());
  }finally{
   if(buffer!=null)buffer.close();
  }
 }

 private static byte[] signature(Bitmap b){
  Bitmap small=Bitmap.createScaledBitmap(b,Pages.N,Pages.N,true);
  int[] px=new int[Pages.N*Pages.N];
  small.getPixels(px,0,Pages.N,0,0,Pages.N,Pages.N);
  if(small!=b)small.recycle();
  return Pages.signature(px);
 }

}
