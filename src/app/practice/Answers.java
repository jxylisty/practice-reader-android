package app.practice;
import java.util.*;

/** Parses the structured JSON answer (questions -> option letters) and renders a compact answer card. Pure Java, host-testable. */
final class Answers {
 static final class Item {
  final String number,answer,optionText,reason;
  Item(String n,String a,String o,String r){number=n;answer=a;optionText=o;reason=r;}
 }
 static final class Parsed {
  final boolean structured;final List<Item> items;final String note;
  Parsed(boolean s,List<Item> i,String n){structured=s;items=i;note=n==null?"":n;}
 }
 private Answers(){}

 static Parsed parse(String content){
  String s=content==null?"":content;
  int f=s.indexOf("```");
  if(f>=0){int nl=s.indexOf('\n',f);if(nl>0)s=s.substring(nl+1);int end=s.indexOf("```");if(end>=0)s=s.substring(0,end);s=s.trim();}
  int i=0;
  while(true){
   int st=-1;
   for(int k=i;k<s.length();k++){char c=s.charAt(k);if(c=='{'||c=='['){st=k;break;}}
   if(st<0)break;
   String cand=balanced(s,st);
   if(cand!=null){
    try{
     Parsed p=fromRoot(parseValue(cand));
     if(p!=null)return p;
    }catch(RuntimeException ignored){}
   }
   i=st+1;
  }
  return new Parsed(false,new ArrayList<>(),"");
 }

 /** Extracts one candidate JSON value starting at st, or null when brackets are unbalanced. */
 private static String balanced(String s,int st){
  int depth=0;boolean inStr=false,esc=false;
  for(int i=st;i<s.length();i++){
   char c=s.charAt(i);
   if(inStr){if(esc)esc=false;else if(c=='\\')esc=true;else if(c=='"')inStr=false;continue;}
   if(c=='"'){inStr=true;continue;}
   if(c=='{'||c=='[')depth++;
   else if(c=='}'||c==']'){depth--;if(depth==0)return s.substring(st,i+1);if(depth<0)return null;}
  }
  return null;
 }

 private static Parsed fromRoot(Object root){
  List<?> list=null;String note="";boolean ok=false;
  if(root instanceof Map){
   Map<?,?> m=(Map<?,?>)root;
   Object n=first(m,"note","notes","备注");
   if(n!=null)note=str(n);
   Object q=first(m,"questions","items","answers");
   if(q instanceof List){list=(List<?>)q;ok=true;}
   else if(q instanceof Map){list=mapItems((Map<?,?>)q);ok=true;}
   else if(isNumberMap(m)){list=mapItems(m);ok=true;}
   else if(m.containsKey("questions")||m.containsKey("items")||m.containsKey("answers")){list=new ArrayList<>();ok=true;}
  }else if(root instanceof List){list=(List<?>)root;ok=true;}
  if(!ok)return null;
  List<Item> items=new ArrayList<>();
  for(Object o:list){
   if(o instanceof String){String a=normalizeAnswer((String)o);if(!a.isEmpty())items.add(new Item(String.valueOf(items.size()+1),a,"",""));continue;}
   if(!(o instanceof Map))continue;
   Map<?,?> m=(Map<?,?>)o;
   String num=numStr(first(m,"number","no","id","题号"));
   String ans=normalizeAnswer(str(first(m,"answer","correct","correct_answer","correctAnswer","答案")));
   String opt=str(first(m,"option_text","optionText","option","text","选项")).trim();
   String reason=str(first(m,"reason","rationale","explanation","analysis","依据","解析")).trim();
   if(num.isEmpty()&&ans.isEmpty()&&opt.isEmpty())continue;
   items.add(new Item(num,ans,opt,reason));
  }
  return new Parsed(true,items,note);
 }

 private static boolean isNumberMap(Map<?,?> m){
  if(m.isEmpty())return false;
  for(Map.Entry<?,?> e:m.entrySet()){
   String k=String.valueOf(e.getKey()).trim();
   Object v=e.getValue();
   if(!k.matches("[0-9]{1,4}"))return false;
   if(!(v instanceof String)&&!(v instanceof Map))return false;
  }
  return true;
 }

 private static List<?> mapItems(Map<?,?> m){
  List<Object> out=new ArrayList<>();
  for(Map.Entry<?,?> e:m.entrySet()){
   Object v=e.getValue();
   Map<String,Object> item=new LinkedHashMap<>();
   String k=String.valueOf(e.getKey()).trim();
   if(v instanceof Map){
    for(Map.Entry<?,?> x:((Map<?,?>)v).entrySet())item.put(String.valueOf(x.getKey()),x.getValue());
    if(!item.containsKey("number")&&!item.containsKey("no")&&!item.containsKey("id")&&!item.containsKey("题号"))item.put("number",k);
   }else{
    item.put("number",k);item.put("answer",v);
   }
   out.add(item);
  }
  return out;
 }

 private static Object first(Map<?,?> m,String... keys){
  for(String k:keys)if(m.containsKey(k))return m.get(k);
  return null;
 }

 private static String str(Object v){
  if(v==null)return "";
  if(v instanceof String)return (String)v;
  return numStr(v);
 }

 private static String numStr(Object v){
  if(v==null)return "";
  if(v instanceof Number){
   double d=((Number)v).doubleValue();
   if(d==Math.rint(d)&&!Double.isInfinite(d))return String.valueOf((long)d);
   return String.valueOf(d);
  }
  return v.toString().trim();
 }

 /** "B. 脾" / "选B" / "答案：B" / "A、C" -> "B" / "B" / "B" / "AC"; empty when no A-H letter found. */
 static String normalizeAnswer(String raw){
  if(raw==null)return "";
  String s=raw.trim();
  if(s.isEmpty())return "";
  String up=s.toUpperCase(Locale.ROOT);
  StringBuilder b=new StringBuilder();
  if(up.matches("[A-H]([\\s,，、/&]*[A-H]){0,5}")){
   for(int i=0;i<up.length();i++){char c=up.charAt(i);if(c>='A'&&c<='H')b.append(c);}
   return b.toString();
  }
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?<![A-Za-z])([A-H])(?![A-Za-z])").matcher(up);
  while(m.find()&&b.length()<6)b.append(m.group(1));
  return b.toString();
 }

 static String card(List<Item> items){
  StringBuilder b=new StringBuilder();
  for(Item it:items){
   if(it.number.isEmpty()||it.answer.isEmpty())continue;
   if(b.length()>0)b.append(' ');
   b.append(it.number).append('-').append(it.answer);
  }
  return b.toString();
 }

 /** Renders a compact answer card + per-question lines, or the raw text when the model did not return JSON. */
 static String render(String content){
  String raw=content==null?"":content;
  Parsed p=parse(raw);
  if(!p.structured)return raw.trim().isEmpty()?"网关返回了空内容":raw.trim();
  StringBuilder b=new StringBuilder();
  if(p.items.isEmpty()){
   b.append("未解析到题目（已收到 JSON，但 questions 为空）\n");
  }else{
   String c=card(p.items);
   if(!c.isEmpty())b.append("答案卡：").append(c).append("\n\n");
   for(int i=0;i<p.items.size();i++){
    Item it=p.items.get(i);
    b.append(it.number.isEmpty()?String.valueOf(i+1):it.number).append(". ").append(it.answer.isEmpty()?"?":it.answer);
    if(!it.optionText.isEmpty())b.append("（").append(it.optionText).append("）");
    if(!it.reason.isEmpty())b.append(" — ").append(it.reason);
    b.append("\n");
   }
  }
  if(!p.note.isEmpty())b.append("备注：").append(p.note).append("\n");
  String out=b.toString().trim();
  return out.isEmpty()?"未解析到题目":out;
 }

 static Object parseValue(String s){
  int[] p={0};
  Object v=value(s,p);
  ws(s,p);
  if(p[0]<s.length())throw new RuntimeException("trailing");
  return v;
 }

 private static void ws(String s,int[] p){while(p[0]<s.length()&&Character.isWhitespace(s.charAt(p[0])))p[0]++;}

 private static Object value(String s,int[] p){
  ws(s,p);
  if(p[0]>=s.length())throw new RuntimeException("eof");
  char c=s.charAt(p[0]);
  switch(c){
   case '{': return object(s,p);
   case '[': return array(s,p);
   case '"': return string(s,p);
   case 't': expect(s,p,"true");return Boolean.TRUE;
   case 'f': expect(s,p,"false");return Boolean.FALSE;
   case 'n': expect(s,p,"null");return null;
   default: return number(s,p);
  }
 }

 private static void expect(String s,int[] p,String lit){
  if(!s.startsWith(lit,p[0]))throw new RuntimeException("literal");
  p[0]+=lit.length();
 }

 private static Map<String,Object> object(String s,int[] p){
  Map<String,Object> m=new LinkedHashMap<>();
  p[0]++;ws(s,p);
  if(p[0]<s.length()&&s.charAt(p[0])=='}'){p[0]++;return m;}
  while(true){
   ws(s,p);
   if(p[0]>=s.length())throw new RuntimeException("eof");
   if(s.charAt(p[0])!='"')throw new RuntimeException("key");
   String k=string(s,p);
   ws(s,p);
   if(p[0]>=s.length()||s.charAt(p[0])!=':')throw new RuntimeException("colon");
   p[0]++;
   Object v=value(s,p);
   m.put(k,v);
   ws(s,p);
   if(p[0]>=s.length())throw new RuntimeException("eof");
   char c=s.charAt(p[0]);
   if(c==','){p[0]++;ws(s,p);if(p[0]<s.length()&&s.charAt(p[0])=='}'){p[0]++;break;}continue;}
   if(c=='}'){p[0]++;break;}
   throw new RuntimeException("object");
  }
  return m;
 }

 private static List<Object> array(String s,int[] p){
  List<Object> l=new ArrayList<>();
  p[0]++;ws(s,p);
  if(p[0]<s.length()&&s.charAt(p[0])==']'){p[0]++;return l;}
  while(true){
   ws(s,p);
   if(p[0]>=s.length())throw new RuntimeException("eof");
   if(s.charAt(p[0])==']'){p[0]++;break;}
   l.add(value(s,p));
   ws(s,p);
   if(p[0]>=s.length())throw new RuntimeException("eof");
   char c=s.charAt(p[0]);
   if(c==','){p[0]++;ws(s,p);if(p[0]<s.length()&&s.charAt(p[0])==']'){p[0]++;break;}continue;}
   if(c==']'){p[0]++;break;}
   throw new RuntimeException("array");
  }
  return l;
 }

 private static String string(String s,int[] p){
  StringBuilder b=new StringBuilder();
  p[0]++;
  while(p[0]<s.length()){
   char c=s.charAt(p[0]++);
   if(c=='"')return b.toString();
   if(c=='\\'){
    if(p[0]>=s.length())throw new RuntimeException("esc");
    char e=s.charAt(p[0]++);
    switch(e){
     case '"': b.append('"');break;
     case '\\': b.append('\\');break;
     case '/': b.append('/');break;
     case 'b': b.append('\b');break;
     case 'f': b.append('\f');break;
     case 'n': b.append('\n');break;
     case 'r': b.append('\r');break;
     case 't': b.append('\t');break;
     case 'u':
      if(p[0]+4>s.length())throw new RuntimeException("u");
      b.append((char)Integer.parseInt(s.substring(p[0],p[0]+4),16));
      p[0]+=4;break;
     default: throw new RuntimeException("esc");
    }
   }else b.append(c);
  }
  throw new RuntimeException("string");
 }

 private static Object number(String s,int[] p){
  int st=p[0];
  while(p[0]<s.length()){
   char c=s.charAt(p[0]);
   if((c>='0'&&c<='9')||c=='-'||c=='+'||c=='.'||c=='e'||c=='E')p[0]++;else break;
  }
  if(st==p[0])throw new RuntimeException("number");
  String t=s.substring(st,p[0]);
  try{
   if(t.contains(".")||t.contains("e")||t.contains("E"))return Double.parseDouble(t);
   return Long.parseLong(t);
  }catch(NumberFormatException e){throw new RuntimeException("number");}
 }
}
