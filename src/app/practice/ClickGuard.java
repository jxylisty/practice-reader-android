package app.practice;
final class ClickGuard {
 static boolean allow(String pkg,int win,int expected,boolean live,int matches,boolean enabled,boolean visible,boolean checkable,boolean action,boolean checked){
  return "app.practice".equals(pkg)&&win>=0&&win==expected&&live&&matches==1&&enabled&&visible&&checkable&&action&&!checked;
 }
}
