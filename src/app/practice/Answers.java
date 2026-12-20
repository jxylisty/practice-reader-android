package app.practice;
import java.util.*;

/** Parses the structured JSON answer (questions -> option letters) and renders a compact answer card. Pure Java, host-testable. */
final class Answers {
 static final class Item {
  final String number,answer,optionText,reason,stem;
  Item(String n,String a,String o,String r){this(n,a,o,r,"");}
  Item(String n,String a,String o,String r,String s){number=n;answer=a;optionText=o;reason=r;stem=s;}
 }
 static final class Parsed {
  final boolean structured;final List<Item> items;final String note;final String raw;
  Parsed(boolean s,List<Item> i,String n){this(s,i,n,"");}
  Parsed(boolean s,List<Item> i,String n,String r){structured=s;items=i;note=n==null?"":n;raw=r==null?"":r;}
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
  return new Parsed(false,new ArrayList<>(),"",content==null?"":content);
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
   if(o instanceof String){String a=normalizeAnswer((String)o);items.add(new Item(String.valueOf(items.size()+1),a,"",""));continue;}
   if(!(o instanceof Map))continue;
   Map<?,?> m=(Map<?,?>)o;
   String num=numStr(first(m,"number","no","id","题号"));
   String ans=normalizeAnswer(str(first(m,"answer","correct","correct_answer","correctAnswer","答案")));
   String opt=str(first(m,"option_text","optionText","option","text","选项")).trim();
   String reason=str(first(m,"reason","rationale","explanation","analysis","依据","解析")).trim();
   if(num.isEmpty()&&ans.isEmpty()&&opt.isEmpty())continue;
   items.add(new Item(num,ans,opt,reason,str(first(m,"stem","question_text")).trim()));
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

 /** The API requests letters only. Never infer letters from natural-language responses. */
 static String normalizeAnswer(String raw){
  if(raw==null)return "";
  String s=raw.trim();
  if(!s.matches("[A-H](?:[\\s,，、&]*[A-H]){0,7}"))return "";
  String labels=s.replaceAll("[^A-H]","");
  boolean[] seen=new boolean[8];
  for(int i=0;i<labels.length();i++){int n=labels.charAt(i)-'A';if(seen[n])return "";seen[n]=true;}
  // Without explicit delimiters, accept only conventional ascending lists (not prose such as BAD).
  if(labels.length()>1&&labels.length()==s.length())
    for(int i=1;i<labels.length();i++) if(labels.charAt(i)<=labels.charAt(i-1))return "";
  StringBuilder canonical=new StringBuilder();
  for(int i=0;i<seen.length;i++)if(seen[i])canonical.append((char)('A'+i));
  return canonical.toString();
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

 /** Key for duplicate question numbers: "3", "3.", "第3题", " 3 " -> "3"; empty when no digits. */
 static String numberKey(String raw){
  if(raw==null)return "";
  String s=raw.trim();
  if(s.startsWith("第"))s=s.substring(1).trim();
  while(s.endsWith("题")||s.endsWith(".")||s.endsWith("．")||s.endsWith("。")||s.endsWith("、")||s.endsWith(")")||s.endsWith("）"))s=s.substring(0,s.length()-1).trim();
  if(s.matches("0+[0-9]+"))s=s.replaceFirst("^0+","");
  return s;
 }

 /** Result of collapsing repeated question numbers across multiple screenshots. */
 static final class Merge {
  final List<Item> items;final int duplicates;final int filled;final List<String> conflicts;
  Merge(List<Item> i,int d,int f,List<String> c){items=i;duplicates=d;filled=f;conflicts=c;}
 }

 /**
  * Collapses repeated question numbers keeping the first occurrence; empty fields are filled from a later
  * duplicate, and different non-empty answers are reported as conflicts (the ambiguous answer is suppressed).
  */
 static Merge merge(List<Item> items){
  List<Item> out=new ArrayList<>();
  Map<String,Integer> at=new LinkedHashMap<>();Set<String> ambiguous=new HashSet<>();
  int duplicates=0,filled=0;List<String> conflicts=new ArrayList<>();
  if(items!=null)for(Item it:items){
   String k=numberKey(it.number);
   if(k.isEmpty()){out.add(it);continue;}
   Integer pos=at.get(k);
   if(pos==null){at.put(k,out.size());out.add(it);continue;}
   duplicates++;
   if(ambiguous.contains(k))continue;
   Item prev=out.get(pos);
   String ans=prev.answer,opt=prev.optionText,reason=prev.reason;
   boolean changed=false;
   if(ans.isEmpty()&&!it.answer.isEmpty()){ans=it.answer;changed=true;}
   else if(!ans.isEmpty()&&!it.answer.isEmpty()&&!ans.equals(it.answer)){conflicts.add(prev.number+": "+ans+" / "+it.answer);ambiguous.add(k);out.set(pos,new Item(prev.number,"","","答案冲突，待核对原文"));continue;}
   if(opt.isEmpty()&&!it.optionText.isEmpty()){opt=it.optionText;changed=true;}
   if(reason.isEmpty()&&!it.reason.isEmpty()){reason=it.reason;changed=true;}
   if(changed){out.set(pos,new Item(prev.number,ans,opt,reason));filled++;}
  }
  return new Merge(out,duplicates,filled,conflicts);
 }

 /** Renders a compact answer card + per-question lines, or the raw text when the model did not return JSON. */
 static String render(String content){return render(parse(content==null?"":content));}

 static String render(Parsed p){
  if(!p.structured){String raw=p.raw==null?"":p.raw.trim();return raw.isEmpty()?"网关返回了空内容":raw;}
  Merge mg=merge(p.items);
  List<Item> items=mg.items;
  StringBuilder b=new StringBuilder();
  if(items.isEmpty()){
   b.append("未解析到题目（已收到 JSON，但 questions 为空）\n");
  }else{
   String c=card(items);
   if(!c.isEmpty())b.append("答案卡：").append(c).append("\n\n");
   for(int i=0;i<items.size();i++){
    Item it=items.get(i);
    b.append(it.number.isEmpty()?String.valueOf(i+1):it.number).append(". ").append(it.answer.isEmpty()?"?":it.answer);
    if(!it.optionText.isEmpty())b.append("（").append(it.optionText).append("）");
    if(!it.reason.isEmpty())b.append(" — ").append(it.reason);
    b.append("\n");
   }
  }
  if(mg.duplicates>0)b.append("合并重复题 ").append(mg.duplicates).append(" 条");
  if(mg.filled>0)b.append("，补齐 ").append(mg.filled).append(" 条");
  if(mg.duplicates>0&&mg.conflicts.isEmpty())b.append("，无冲突");
  if(!mg.conflicts.isEmpty()){
   if(mg.duplicates>0)b.append("；");
   b.append("答案冲突 ").append(mg.conflicts.size()).append(" 处（未确认，不入答案卡）：").append(join(mg.conflicts,"；"));
  }
  if(mg.duplicates>0||!mg.conflicts.isEmpty())b.append("\n");
  if(!p.note.isEmpty())b.append("备注：").append(p.note).append("\n");
  String out=b.toString().trim();
  return out.isEmpty()?"未解析到题目":out;
 }

 private static String join(List<String> xs,String sep){
  StringBuilder b=new StringBuilder();
  for(int i=0;i<xs.size();i++){if(i>0)b.append(sep);b.append(xs.get(i));}
  return b.toString();
 }

 /** One page's outcome for the parallel per-page request mode: content on success, error text on failure. */
 static final class PageResult {
  final String content;final String error;
  PageResult(String content,String error){this.content=content;this.error=error;}
  static PageResult ok(String content){return new PageResult(content,null);}
  static PageResult fail(String error){return new PageResult(null,error==null?"请求失败":error);}
 }

 /** Renders several pages' results (one page per parallel request): merged card + per-question lines + page notes/failures. */
 static String renderPages(List<PageResult> pages){
  if(pages==null||pages.isEmpty())return "网关返回了空内容";
  if(pages.size()==1){PageResult only=pages.get(0);return only==null||only.error!=null?"第 1 页请求失败："+(only==null?"无结果":only.error):render(only.content);}
  List<Item> all=new ArrayList<>();List<String> notes=new ArrayList<>();List<String> fails=new ArrayList<>();
  for(int i=0;i<pages.size();i++){
   PageResult r=pages.get(i);
   if(r==null||r.error!=null){fails.add("第 "+(i+1)+" 页请求失败："+(r==null?"无结果":r.error));continue;}
   String raw=r.content==null?"":r.content;
   Parsed p=parse(raw);
   if(!p.structured){
    if(raw.trim().isEmpty())fails.add("第 "+(i+1)+" 页请求失败：网关返回了空内容");
    else notes.add("第 "+(i+1)+" 页未返回 JSON："+truncate(raw.trim(),300));
    continue;
   }
   all.addAll(p.items);
   if(!p.note.isEmpty())notes.add("第 "+(i+1)+" 页备注："+p.note);
  }
  Merge mg=merge(all);
  List<Item> items=mg.items;
  StringBuilder b=new StringBuilder();
  if(items.isEmpty()){
   b.append("未解析到题目（已收到 JSON，但 questions 为空）\n");
  }else{
   String c=card(items);
   if(!c.isEmpty())b.append("答案卡：").append(c).append("\n\n");
   for(int i=0;i<items.size();i++){
    Item it=items.get(i);
    b.append(it.number.isEmpty()?String.valueOf(i+1):it.number).append(". ").append(it.answer.isEmpty()?"?":it.answer);
    if(!it.optionText.isEmpty())b.append("（").append(it.optionText).append("）");
    if(!it.reason.isEmpty())b.append(" — ").append(it.reason);
    b.append("\n");
   }
  }
  if(mg.duplicates>0)b.append("合并重复题 ").append(mg.duplicates).append(" 条");
  if(mg.filled>0)b.append("，补齐 ").append(mg.filled).append(" 条");
  if(mg.duplicates>0&&mg.conflicts.isEmpty())b.append("，无冲突");
  if(!mg.conflicts.isEmpty()){
   if(mg.duplicates>0)b.append("；");
   b.append("答案冲突 ").append(mg.conflicts.size()).append(" 处（未确认，不入答案卡）：").append(join(mg.conflicts,"；"));
  }
  if(mg.duplicates>0||!mg.conflicts.isEmpty())b.append("\n");
  for(String n:notes)b.append(n).append("\n");
  for(String f:fails)b.append(f).append("\n");
  String out=b.toString().trim();
  return out.isEmpty()?"未解析到题目":out;
 }

 static String truncate(String s,int max){
  if(s==null)return "";
  return s.length()<=max?s:s.substring(0,max)+"…";
 }

 /** Joins the per-page raw gateway contents (or failure text) for the 「查看原始返回」 toggle. */
 static String rawPages(List<PageResult> pages){
  StringBuilder b=new StringBuilder();
  if(pages!=null)for(int i=0;i<pages.size();i++){
   if(i>0)b.append("\n\n");
   PageResult r=pages.get(i);
   b.append("[页 ").append(i+1).append("]\n");
   if(r==null)b.append("请求失败：无结果");
   else if(r.error!=null)b.append("请求失败：").append(r.error);
   else b.append(r.content==null?"":r.content);
  }
  return b.toString();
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
