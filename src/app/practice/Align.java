package app.practice;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;
class Align {
 static final Pattern STEM=Pattern.compile("^\\s*(\\d{1,4})[.、)．：:]\\s*(.+)$",Pattern.DOTALL), CHOICE=Pattern.compile("^\\s*([A-Ha-h])[.、)．：:]\\s*(.*)$",Pattern.DOTALL);
 static String nf(String s){return Normalizer.normalize(s,Normalizer.Form.NFKC);}
 static String norm(String s){return nf(s).replaceAll("[\\p{Z}\\s]+","");}
 static class Node{
  final String text,path;final int x,y,r,b;
  Node(String t,String p,int x,int y,int r,int b){text=t;path=p;this.x=x;this.y=y;this.r=r;this.b=b;}
 }
 static class Option{String label,text;Node node;Option(String l,String t,Node n){label=l;text=t;node=n;}}
 static class Question{String number,stem;Node node;List<Option> options=new ArrayList<>();boolean valid=true; Question(String n,String s,Node x){number=n;stem=s;node=x;}}
 static String parent(String p){int i=p.lastIndexOf('/');return i<0?"":p.substring(0,i);}
 static boolean related(String a,String b){
  String pa=parent(a), pb=parent(b);
  return pa.equals(pb)||(!pa.isEmpty()&&(pb.startsWith(pa+"/")||pa.startsWith(pb+"/")))||(!parent(pa).isEmpty()&&parent(pa).equals(parent(pb)));
 }
 static boolean overlap(Node a,Node b){return Math.min(a.r,b.r)>Math.max(a.x,b.x)&&Math.min(a.b,b.b)>Math.max(a.y,b.y);}
 static String key(Question q){
  ArrayList<String> opts=new ArrayList<>();for(Option o:q.options)opts.add(norm(o.text));Collections.sort(opts);
  String stem=norm(q.stem);StringBuilder key=new StringBuilder().append(stem.length()).append(':').append(stem);
  for(String o:opts)key.append('|').append(o.length()).append(':').append(o);return key.toString();
 }
 static void finish(List<Question> out,Question q){
  if(q==null||!q.valid||q.options.size()<2)return;
  Set<String> labels=new HashSet<>(),texts=new HashSet<>();for(Option a:q.options)if(norm(a.text).isEmpty()||!labels.add(a.label)||!texts.add(norm(a.text)))return;
  out.add(q);
 }
 static List<Question> group(List<Node> in){
  ArrayList<Node> nodes=new ArrayList<>(in);nodes.sort(Comparator.comparingInt((Node n)->n.y).thenComparingInt(n->n.x));
  List<Question> out=new ArrayList<>(); Question q=null; Option o=null;Node prev=null;
  for(Node n:nodes){
   if(prev!=null&&overlap(prev,n))return Collections.emptyList();
   Matcher s=STEM.matcher(nf(n.text)), c=CHOICE.matcher(nf(n.text));
   if(s.matches()){finish(out,q);q=new Question(s.group(1),s.group(2),n);o=null;}
   else if(q!=null && c.matches()){
    if(!related(q.node.path,n.path))q.valid=false;
    o=new Option(c.group(1).toUpperCase(Locale.ROOT),c.group(2),n);q.options.add(o);
   }else if(q!=null){
    Node base=o==null?q.node:o.node;
    boolean sibling=related(base.path,n.path), near=prev!=null&&n.y-prev.b<=Math.max(24,prev.b-prev.y)&&Math.abs(n.x-prev.x)<=Math.max(24,prev.b-prev.y);
    if(sibling&&near){if(o==null)q.stem+="\n"+n.text;else o.text+="\n"+n.text;}else q.valid=false;
   }prev=n;
  }finish(out,q);return out;
 }
 static Option locate(Question ref,String option,List<Question> current,long expected,long actual){
  if(expected!=actual)return null; Question hit=null;String k=key(ref);
  for(Question q:current)if(k.equals(key(q))){if(hit!=null)return null;hit=q;}
  if(hit==null)return null;
  for(Option o:hit.options)if(norm(o.text).equals(norm(option)))return o;
  return null;
 }
}
