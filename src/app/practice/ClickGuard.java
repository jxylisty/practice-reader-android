package app.practice;
final class ClickGuard {
 static boolean allow(String pkg,int win,int expected,boolean live,int matches,boolean enabled,boolean visible,boolean checkable,boolean action,boolean checked){
  return "app.practice".equals(pkg)&&win>=0&&win==expected&&live&&matches==1&&enabled&&visible&&checkable&&action&&!checked;
 }
 static boolean allowText(String pkg,int win,int expected,boolean live,int matches,boolean visible,boolean enabled,boolean editable,boolean action,boolean empty){
  return "app.practice".equals(pkg)&&win>=0&&win==expected&&live&&matches==1&&visible&&enabled&&editable&&action&&empty;
 }
 static int logicalStems(java.util.List<String> matches){
  int distinct=0;
  for(String child:matches){
   boolean ancestor=false;
   for(String other:matches)if(other.startsWith(child+"/")){ancestor=true;break;}
   if(!ancestor)distinct++;
  }
  return distinct;
 }
}
