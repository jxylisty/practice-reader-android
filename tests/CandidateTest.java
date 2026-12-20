package app.practice;
import java.util.*;
public class CandidateTest {
 static int n;
 static void check(boolean ok) { if (!ok) throw new AssertionError("candidate check " + (n+1)); n++; }
 public static void main(String[] args) {
  Drafts d=new Drafts();
  d.add("Stem", "  exact  text  ");
  check(d.rows().get(0).answer.equals("  exact  text  "));
  check(d.rows().get(0).status==Drafts.Status.READY);
  d.add("Other", "");
  check(d.rows().get(1).status==Drafts.Status.MISSING);
  d.rows().get(0).status=Drafts.Status.UNSURE;
  check(d.rows().get(0).status==Drafts.Status.UNSURE);
  d.add("Stem","conflicting text");
  check(d.rows().get(0).status==Drafts.Status.UNSURE);
  check(d.rows().get(2).status==Drafts.Status.UNSURE);
  check(d.add("Stem","conflicting text")==d.rows().get(2));
  check(Core.overlap(Arrays.asList("one","two","three"),Arrays.asList("two","three","four"))==2);
  check(Core.overlap(Arrays.asList("one","two","three"),Arrays.asList("four","five"))==0);
  d.clear();
  check(d.rows().isEmpty());
  Drafts.Row prior=d.add("same stem","previous exact answer");
  d.add(" same stem ","");
  check(prior.status==Drafts.Status.UNSURE&&prior.answer.equals("previous exact answer"));
  byte[] a=new byte[32*32], b=a.clone();
  check(Settle.same(a,b));
  for(int i=0;i<30;i++)b[i]=100;
  check(!Settle.same(a,b));
  check(!Settle.same(a,new byte[2]));
  check(!Settle.overlap(a,a));
  for(int y=0;y<32;y++)for(int x=0;x<32;x++)a[y*32+x]=(byte)((x*17+y*37+x*y*3)%251);
  for(int y=0;y<32;y++)for(int x=0;x<32;x++)b[y*32+x]=y+11<32?a[(y+11)*32+x]:(byte)(x*2+y);
  check(Settle.overlap(a,b));
  check(!Settle.overlap(b,a));
  check(ClickGuard.allowText("app.practice",1,1,true,1,true,true,true,true,true));
  check(!ClickGuard.allowText("external.app",1,1,true,1,true,true,true,true,true));
  check(!ClickGuard.allowText("app.practice",2,1,true,1,true,true,true,true,true));
  check(!ClickGuard.allowText("app.practice",1,1,false,1,true,true,true,true,true));
  check(!ClickGuard.allowText("app.practice",1,1,true,2,true,true,true,true,true));
  check(!ClickGuard.allowText("app.practice",1,1,true,1,true,true,true,true,false));
  check(ClickGuard.logicalStems(Arrays.asList("0/1","0/1/2"))==1);
  check(ClickGuard.logicalStems(Arrays.asList("0/1","0/1/2","0/3"))==2);
  check(ClickGuard.logicalStems(Arrays.asList("0/1","0/10"))==2);
  check(ClickGuard.logicalStems(Collections.emptyList())==0);
  System.out.println("CandidateTest: "+n+" checks");
 }
}
