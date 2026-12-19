package app.practice;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Bitmap;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import java.io.ByteArrayOutputStream;

/** API 30+ AccessibilityService.takeScreenshot wrapper, isolated so older runtimes never verify it. */
final class Shot {
 interface Done { void ok(byte[] jpeg, String info); void fail(String message); }

 private static final Handler MAIN = new Handler(Looper.getMainLooper());
 private static final int MAX_SIDE = 3200;

 private Shot(){}

 static void capture(final AccessibilityService svc, final Done done){
  if(Build.VERSION.SDK_INT<30){done.fail("无障碍截屏需要 Android 11 及以上");return;}
  try{
   svc.takeScreenshot(Display.DEFAULT_DISPLAY, MAIN::post, new AccessibilityService.TakeScreenshotCallback(){
    @Override public void onSuccess(AccessibilityService.ScreenshotResult result){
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
      ByteArrayOutputStream out=new ByteArrayOutputStream();
      int quality=85;
      scaled.compress(Bitmap.CompressFormat.JPEG,quality,out);
      while(out.size()>Vision.MAX_JPEG_BYTES&&quality>40){out.reset();quality-=15;scaled.compress(Bitmap.CompressFormat.JPEG,quality,out);}
      if(scaled!=full)scaled.recycle();
      full.recycle();
      byte[] jpeg=out.toByteArray();
      if(!Vision.fits(jpeg)){done.fail("截屏压缩后仍过大（"+jpeg.length+" 字节）；已放弃上传");return;}
      done.ok(jpeg,"原图 "+w+"x"+h+"，缩放 1/"+s+" → "+outW+"x"+outH+"，JPEG "+Math.max(1,jpeg.length/1024)+" KB，质量 "+quality);
     }catch(Throwable t){
      done.fail("处理截屏失败："+t.getClass().getSimpleName());
     }finally{
      if(buffer!=null)buffer.close();
     }
    }
    @Override public void onFailure(int code){done.fail(ShotPolicy.failure(code));}
   });
  }catch(Throwable t){
   done.fail("发起截屏失败："+t.getClass().getSimpleName());
  }
 }
}
