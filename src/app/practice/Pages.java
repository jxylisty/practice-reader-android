package app.practice;
import java.util.*;

/** Multi-page capture policy: grayscale-signature duplicate detection so a scroll to the bottom stops capture. Pure Java, host-testable. */
final class Pages {
 static final int N=32;
 static final int SAME_THRESHOLD=6;
 private Pages(){}

 /** 32x32 grayscale sample (ARGB pixels row-major) -> 1024 bytes in 0..255. */
 static byte[] signature(int[] argb){
  if(argb==null||argb.length!=N*N)throw new IllegalArgumentException("expects "+N+"x"+N);
  byte[] g=new byte[N*N];
  for(int i=0;i<g.length;i++){
   int p=argb[i];
   int r=(p>>16)&0xff, gg=(p>>8)&0xff, b=p&0xff;
   g[i]=(byte)((r*299+gg*587+b*114)/1000);
  }
  return g;
 }

 /** Mean absolute grayscale difference (0..255) between two signatures. */
 static int diff(byte[] a,byte[] b){
  if(a==null||b==null||a.length!=b.length||a.length==0)return 255;
  int sum=0;
  for(int i=0;i<a.length;i++)sum+=Math.abs((a[i]&0xff)-(b[i]&0xff));
  return sum/a.length;
 }

 static boolean same(byte[] a,byte[] b){
  return a!=null&&b!=null&&a.length==b.length&&a.length>0&&diff(a,b)<=SAME_THRESHOLD;
 }

 /** True when the new screen matches any screen already captured (scroll did not move or reached the bottom). */
 static boolean repeats(List<byte[]> sigs,byte[] next){
  if(sigs==null||next==null)return false;
  for(byte[] s:sigs)if(same(s,next))return true;
  return false;
 }

 static boolean reachedLimit(int pages,int max){
  return pages>=max;
 }

 static String summary(int pages,String why){
  return "已截取 "+pages+" 页"+(why==null||why.isEmpty()?"":"（"+why+"）");
 }

 /** Reason for a scroll that produced no visual change: one captured page means the page is one screen or already at the bottom. */
 static String bottomReason(int capturedPages){
  return capturedPages<=1?"当前页只有一屏或已在页底":"画面未变化，已到页底";
 }
}
