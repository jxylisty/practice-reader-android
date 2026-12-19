package app.practice;
import java.util.*;
public class AlignmentTest {
 static Align.Node n(String s,String p,int x,int y){return new Align.Node(s,p,x,y,x+100,y+17);}
 static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 static List<Align.Node> q(String prefix,int top,String number,String a,String b){return Arrays.asList(n(number+". 什么是 PC？",prefix+"/1",4,top),n("A. "+a,prefix+"/2",6,top+20),n("B. "+b,prefix+"/3",6,top+40));}
 public static void main(String[] a){
  List<Align.Question> original=Align.group(q("/0",0,"1","程序计数器","程序状态字"));eq(original.size(),1);
  List<Align.Question> reordered=Align.group(q("/0",0,"1","程序状态字","程序计数器"));eq(Align.locate(original.get(0),"程序计数器",reordered,4,4).label,"B");
  eq(Align.locate(original.get(0),"程",reordered,4,4),null);eq(Align.locate(original.get(0),"程序计数器",reordered,3,4),null);
  List<Align.Node> dup=new ArrayList<>(q("/0",0,"1","程序计数器","程序状态字"));dup.addAll(q("/1",90,"2","程序计数器","程序状态字"));
  List<Align.Question> two=Align.group(dup);eq(two.size(),2);eq(Align.locate(original.get(0),"程序计数器",two,4,4),null);
  List<Align.Node> split=Arrays.asList(n("1. 题干第一行", "/0/0/0",4,0),n("接着第二行", "/0/0/1",4,20),n("Ａ．第一行\n第二行","/0/1/0",6,40),n("很长选项最后一行","/0/1/1",6,60),n("B. 不选","/0/2",6,80));
  Align.Question longQ=Align.group(split).get(0);eq(Align.norm(longQ.stem),"题干第一行接着第二行");eq(Align.norm(longQ.options.get(0).text),"第一行第二行很长选项最后一行");
  List<Align.Node> mixed=new ArrayList<>(q("/0",0,"1","程序计数器","程序状态字"));mixed.addAll(q("/1",2,"2","程序计数器","程序状态字"));eq(Align.group(mixed).size(),0);
  List<Align.Node> cut=Arrays.asList(n("A. 残留选项","/0/1",4,0),n("B. 残留选项","/0/2",4,20));eq(Align.group(cut).size(),0);
  eq(Align.locate(original.get(0),"程序计数器",Align.group(q("/7",200,"1","程序状态字","程序计数器")),4,4).label,"B");
  eq(Align.locate(original.get(0),"程序计数器",Align.group(q("/0",0,"1","程序计数器","其它选项")),4,4),null);
  System.out.println("12 alignment checks passed");
 }
}
