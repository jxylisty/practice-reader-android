package app.practice;
import java.util.*;
public class WindowTest {
 static WindowPolicy.Info w(int i, boolean app, boolean active,boolean focused){return new WindowPolicy.Info(i,app,active,focused);}
 static void eq(int x,int y){if(x!=y)throw new AssertionError(x+" != "+y);}
 public static void main(String[] args){
  eq(WindowPolicy.choose(Arrays.asList(w(9,false,true,true),w(1,true,false,true))),1);
  eq(WindowPolicy.choose(Arrays.asList(w(8,false,true,true),w(1,true,true,true),w(2,true,false,false))),1);
  eq(WindowPolicy.choose(Arrays.asList(w(1,true,false,false))),-1);
  eq(WindowPolicy.choose(Arrays.asList(w(1,true,true,true),w(2,true,true,false))),-1);
  eq(WindowPolicy.choose(Arrays.asList(w(1,true,false,true),w(2,true,false,true))),-1);
  eq(WindowPolicy.choose(Collections.emptyList()),-1);
  System.out.println("6 window-policy checks passed");
 }
}
