package app.practice;
public class OcrPolicyTest{
 static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
  eq(1,OcrPolicy.sample(1080,1920));eq(2,OcrPolicy.sample(2160,3840));eq(0,OcrPolicy.sample(0,1920));eq(0,OcrPolicy.sample(30000,30000));eq(4,OcrPolicy.sample(8192,8192));
  eq(0,OcrPolicy.hasContrast(0,0)?1:0);eq(0,OcrPolicy.hasContrast(245,251)?1:0);eq(1,OcrPolicy.hasContrast(12,200)?1:0);
  System.out.println("8 OCR input policy checks passed");
 }
}
