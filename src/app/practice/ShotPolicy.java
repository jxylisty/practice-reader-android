package app.practice;

/** Screenshot capability policy for AccessibilityService.takeScreenshot / takeScreenshotOfWindow. */
final class ShotPolicy {
 private ShotPolicy(){}

 static boolean supports(int sdk){
  return sdk>=30;
 }

 /** takeScreenshotOfWindow exists from Android 14 (API 34). */
 static boolean supportsWindow(int sdk){
  return sdk>=34;
 }

 /** Window-capture failures that may succeed as a plain full-screen capture (not permission/interval/secure). */
 static boolean fallbackAllowed(int code){
  return code==1||code==4||code==5;
 }

 /** Power-of-two downscale divisor keeping both sides <= maxSide; 0 for invalid input. */
 static int sampleFor(int w,int h,int maxSide){
  if(w<=0||h<=0||maxSide<=0)return 0;
  int s=1;
  while(((long)w+s-1)/s>maxSide||((long)h+s-1)/s>maxSide){
   if(s>=64)return 0;
   s*=2;
  }
  return s;
 }

 /** Swipe-up gesture inside a page area: {x, y1, x, y2} at 30% width, 72% -> 28% height (avoids the right-edge chip). */
 static int[] swipe(int left,int top,int right,int bottom){
  if(right<=left||bottom<=top)return null;
  int w=right-left,h=bottom-top;
  int x=left+w*3/10;
  return new int[]{x,top+h*72/100,x,top+h*28/100};
 }

 static String failure(int code){
  switch(code){
   case 1: return "截屏失败：系统内部错误（INTERNAL_ERROR）";
   case 2: return "截屏失败：无障碍服务没有截屏权限（需 canTakeScreenshot=true）";
   case 3: return "截屏失败：两次截屏间隔过短";
   case 4: return "截屏失败：显示器无效";
   case 5: return "截屏失败：窗口无效";
   case 6: return "截屏失败：屏幕包含受保护（FLAG_SECURE）窗口";
   default: return "截屏失败：错误码 "+code;
  }
 }
}
