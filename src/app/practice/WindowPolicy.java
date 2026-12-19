package app.practice;
import java.util.*;
class WindowPolicy{
 static class Info{final int id;final boolean app,active,focused;Info(int i,boolean a,boolean b,boolean c){id=i;app=a;active=b;focused=c;}}
 static int choose(List<Info> windows){
  int active=-1,focus=-1,ac=0,fc=0;
  for(Info w:windows){if(!w.app)continue;if(w.active){active=w.id;ac++;}if(w.focused){focus=w.id;fc++;}}
  if(ac==1)return active;if(ac>1)return -1;return fc==1?focus:-1;
 }
}
