package app.practice;
public class IntegrationTest{
 static void require(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] a){
 require(CaptureGate.same("sample",1,"sample",1));require(!CaptureGate.same("sample",1,"sample",2));require(!CaptureGate.same("sample",1,"other",1));require(!CaptureGate.same("",1,"",1));require(!CaptureGate.same(null,1,"sample",1));require(!CaptureGate.same("sample",-1,"sample",-1));System.out.println("6 capture session gate checks passed");
 }}
