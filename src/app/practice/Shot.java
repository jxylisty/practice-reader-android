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
  * Captures the given accessibility window (API 34+) when windowId >= 0, else the whole display.
  * A window-capture failure that a full-screen capture can recover from falls back automatically.
  */
 static void capture(final AccessibilityService svc, final int windowId, final Done done){
  if(Build.VERSION.SDK_INT<30){done.fail("无障碍截屏需要 Android 11 及以上");return;}
  if(windowId>=0&&ShotPolicy.supportsWindow(Build.VERSION.SDK_INT)){
   try{
    svc.takeScreenshotOfWindow(windowId, MAIN::post, new AccessibilityService.TakeScreenshotCallback(){
     @Override public void onSuccess(final AccessibilityService.ScreenshotResult result){
      io().post(()->handle(result,"窗口 #"+windowId+" · ",done));
     }
     @Override public void onFailure(int code){
      if(ShotPolicy.fallbackAllowed(code))captureFull(svc,"窗口截屏失败（"+ShotPolicy.failure(code)+"），已回退整屏 · ",done);
      else done.fail(ShotPolicy.failure(code));
     }
    });
    return;
   }catch(Throwable t){
    captureFull(svc,"窗口截屏不可用，已回退整屏 · ",done);
    return;
   }
  }
  captureFull(svc,"",done);
 }

 private static void captureFull(final AccessibilityService svc, final String prefix, final Done done){
  try{
   svc.takeScreenshot(Display.DEFAULT_DISPLAY, MAIN::post, new AccessibilityService.TakeScreenshotCallback(){
    @Override public void onSuccess(final AccessibilityService.ScreenshotResult result){io().post(()->handle(result,prefix,done));}
    @Override public void onFailure(int code){done.fail(ShotPolicy.failure(code));}
   });
  }catch(Throwable t){
   done.fail("发起截屏失败："+t.getClass().getSimpleName());
  }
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

 /** Vertical swipe-up used only to scroll to the next screen of the page. */
 static boolean swipeUp(AccessibilityService svc, int[] pts){
  return swipeUp(svc,pts,null);
 }

 /** Same swipe, invoking {@code end} on the main thread once the gesture completed (or was cancelled). */
 static boolean swipeUp(AccessibilityService svc, int[] pts, final Runnable end){
  if(pts==null||pts.length!=4)return false;
  try{
   Path path=new Path();
   path.moveTo(pts[0],pts[1]);
   path.lineTo(pts[2],pts[3]);
   GestureDescription g=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,320)).build();
   AccessibilityService.GestureResultCallback cb=end==null?null:new AccessibilityService.GestureResultCallback(){
    @Override public void onCompleted(GestureDescription gesture){end.run();}
    @Override public void onCancelled(GestureDescription gesture){end.run();}
   };
   return svc.dispatchGesture(g,cb,MAIN);
  }catch(Throwable t){
   return false;
  }
 }
}
