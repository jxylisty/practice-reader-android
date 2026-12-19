package app.practice;

/** Screenshot capability policy for AccessibilityService.takeScreenshot (API 30+). */
final class ShotPolicy {
 private ShotPolicy(){}

 static boolean supports(int sdk){
  return sdk>=30;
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
