package app.practice;
public class ShotPolicyTest{
 static void eq(Object a,Object b){if(!java.util.Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] a){
  eq(false,ShotPolicy.supports(29));
  eq(true,ShotPolicy.supports(30));
  eq(true,ShotPolicy.supports(36));
  eq(false,ShotPolicy.supportsWindow(33));
  eq(true,ShotPolicy.supportsWindow(34));
  eq(true,ShotPolicy.supportsWindow(36));
  eq(false,ShotPolicy.fallbackAllowed(1));
  eq(false,ShotPolicy.fallbackAllowed(4));
  eq(false,ShotPolicy.fallbackAllowed(5));
  eq(false,ShotPolicy.fallbackAllowed(2));
  eq(false,ShotPolicy.fallbackAllowed(3));
  eq(false,ShotPolicy.fallbackAllowed(6));
  eq(1,ShotPolicy.sampleFor(1260,2800,3200));
  eq(2,ShotPolicy.sampleFor(1260,2800,1600));
  eq(2,ShotPolicy.sampleFor(4000,1000,3200));
  eq(2,ShotPolicy.sampleFor(1260*3,2800,3200));
  eq(0,ShotPolicy.sampleFor(0,2800,1600));
  eq(0,ShotPolicy.sampleFor(100,100,0));
  eq(1,ShotPolicy.sampleFor(1600,1600,1600));
  eq(2,ShotPolicy.sampleFor(1601,100,1600));
  eq(true,ShotPolicy.failure(6).contains("受保护"));
  eq(true,ShotPolicy.failure(2).contains("canTakeScreenshot"));
  eq(true,ShotPolicy.failure(3).contains("间隔"));
  int[] sw=ShotPolicy.swipe(0,0,1260,2800);
  eq(378,sw[0]);eq(2016,sw[1]);eq(378,sw[2]);eq(784,sw[3]);
  eq(null,ShotPolicy.swipe(100,100,100,200));
  eq(null,ShotPolicy.swipe(100,200,200,200));
  System.out.println("27 shot-policy checks passed");
 }
}
