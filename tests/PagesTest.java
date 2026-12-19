package app.practice;
public class PagesTest{
 static int n;
 static void eq(Object a,Object b){n++;if(!java.util.Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 static byte[] fill(int v){byte[] b=new byte[Pages.N*Pages.N];java.util.Arrays.fill(b,(byte)v);return b;}
 static int[] argb(int v){int[] p=new int[Pages.N*Pages.N];java.util.Arrays.fill(p,0xff000000|(v<<16)|(v<<8)|v);return p;}
 public static void main(String[] x){
  byte[] a=fill(100),b=fill(102),c=fill(200);
  eq(1024,a.length);
  eq(2,Pages.diff(a,b));
  eq(0,Pages.diff(a,a));
  eq(255,Pages.diff(null,a));
  eq(255,Pages.diff(a,new byte[3]));
  eq(true,Pages.same(a,b));
  eq(true,Pages.same(a,a));
  eq(false,Pages.same(a,c));
  eq(false,Pages.same(a,null));
  eq(false,Pages.same(a,new byte[3]));
  eq(true,Pages.repeats(java.util.Arrays.asList(a,c),b));
  eq(false,Pages.repeats(java.util.Arrays.asList(a,c),fill(50)));
  eq(false,Pages.repeats(null,a));
  eq(true,Pages.reachedLimit(6,6));
  eq(false,Pages.reachedLimit(5,6));
  eq("已截取 3 页（画面未变化，已到页底）",Pages.summary(3,"画面未变化，已到页底"));
  eq("已截取 1 页",Pages.summary(1,null));
  eq("当前页只有一屏或已在页底",Pages.bottomReason(0));
  eq("当前页只有一屏或已在页底",Pages.bottomReason(1));
  eq("画面未变化，已到页底",Pages.bottomReason(2));
  eq("画面未变化，已到页底",Pages.bottomReason(3));
  // signature from ARGB pixels: grayscale weights (r*299+g*587+b*114)/1000
  byte[] sig=Pages.signature(argb(255));
  eq((byte)255,sig[0]);
  int[] red=new int[Pages.N*Pages.N];java.util.Arrays.fill(red,0xffff0000);
  eq((byte)76,Pages.signature(red)[0]);
  boolean threw=false;try{Pages.signature(new int[3]);}catch(IllegalArgumentException e){threw=true;}
  eq(true,threw);
  System.out.println(n+" pages checks passed");
 }
}
