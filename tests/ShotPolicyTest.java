package app.practice;
public class ShotPolicyTest{
 static void eq(Object a,Object b){if(!java.util.Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] a){
  eq(false,ShotPolicy.supports(29));
  eq(true,ShotPolicy.supports(30));
  eq(true,ShotPolicy.supports(36));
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
  System.out.println("13 shot-policy checks passed");
 }
}
