package app.practice;
public class ClickGuardTest{
 static void eq(boolean exp, boolean got){if(exp!=got)throw new AssertionError();}
 static boolean check(String pkg,int id,int expected,boolean live,int matches,boolean enabled,boolean visible,boolean checkable,boolean clickable,boolean checked){return ClickGuard.allow(pkg,id,expected,live,matches,enabled,visible,checkable,clickable,checked);}
 public static void main(String[] args){
  eq(true,check("app.practice",9,9,true,1,true,true,true,true,false));
  eq(false,check("other.example",9,9,true,1,true,true,true,true,false));
  eq(false,check("app.practice",9,8,true,1,true,true,true,true,false));
  eq(false,check("app.practice",9,9,false,1,true,true,true,true,false));
  eq(false,check("app.practice",9,9,true,2,true,true,true,true,false));
  eq(false,check("app.practice",9,9,true,0,true,true,true,true,false));
  eq(false,check("app.practice",9,9,true,1,false,true,true,true,false));
  eq(false,check("app.practice",9,9,true,1,true,false,true,true,false));
  eq(false,check("app.practice",9,9,true,1,true,true,false,true,false));
  eq(false,check("app.practice",9,9,true,1,true,true,true,false,false));
  eq(false,check("app.practice",9,9,true,1,true,true,true,true,true));
  System.out.println("11 click-guard checks passed");
 }
}
