package app.practice;
public class AnswersTest{
 static int n;
 static void eq(Object a,Object b){n++;if(!java.util.Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] x){
  Answers.Parsed p=Answers.parse("{\"questions\":[{\"number\":\"1\",\"answer\":\"B\",\"option_text\":\"脾\",\"reason\":\"肝属木，木克土\"},{\"number\":2,\"answer\":\"B. 脾\",\"option_text\":\"脾\",\"reason\":\"命门之火\"}],\"note\":\"第3题看不清\"}");
  eq(true,p.structured);
  eq(2,p.items.size());
  eq("1",p.items.get(0).number);
  eq("B",p.items.get(0).answer);
  eq("脾",p.items.get(0).optionText);
  eq("2",p.items.get(1).number);
  eq("",p.items.get(1).answer);
  eq("第3题看不清",p.note);
  eq("1-B",Answers.card(p.items));

  // markdown fence + prose before/after
  Answers.Parsed f=Answers.parse("好的，结果如下：\n```json\n{\"questions\":[{\"number\":\"3\",\"answer\":\"选C\"}]}\n```\n以上。");
  eq(true,f.structured);
  eq(1,f.items.size());
  eq("",f.items.get(0).answer);

  // map form {"1":"A","2":"C"}
  Answers.Parsed m=Answers.parse("{\"answers\":{\"1\":\"A\",\"2\":\"C\"}}");
  eq(true,m.structured);
  eq(2,m.items.size());
  eq("1-A 2-C",Answers.card(m.items));

  // list of strings
  Answers.Parsed l=Answers.parse("[\"A\",\"C\",\"D\"]");
  eq(true,l.structured);
  eq("1-A 2-C 3-D",Answers.card(l.items));

  // plain text fallback
  Answers.Parsed t=Answers.parse("1. B 2. C");
  eq(false,t.structured);
  eq("1. B 2. C",Answers.render("1. B 2. C"));

  // normalizeAnswer cases
  eq("",Answers.normalizeAnswer("B. 脾"));
  eq("",Answers.normalizeAnswer("选B"));
  eq("",Answers.normalizeAnswer("答案：B"));
  eq("AC",Answers.normalizeAnswer("A、C"));
  eq("AC",Answers.normalizeAnswer("A, C"));
  eq("",Answers.normalizeAnswer("看不清"));
  eq("",Answers.normalizeAnswer(""));

  for(String bad:new String[]{"可能是 B，也可能是 C","A，不是 B","附图 B 不清晰","B.看不清","BAD","B/B","A,,","B、B","答案：C？","选C"}){
   eq("",Answers.normalizeAnswer(bad));
   eq("",Answers.card(Answers.parse("{\"answers\":{\"5\":\""+bad+"\"}}").items));
  }
  eq("AC",Answers.normalizeAnswer("AC"));eq("ACD",Answers.normalizeAnswer("D、A、C"));eq("ABC",Answers.normalizeAnswer("A B C"));
  eq("1-B 3-D",Answers.card(Answers.parse("[\"B\",\"可能是 A\",\"D\"]").items));

  // render: answer card + lines + note
  String r=Answers.render("{\"questions\":[{\"number\":\"1\",\"answer\":\"B\",\"option_text\":\"脾\",\"reason\":\"木克土\"},{\"number\":\"2\",\"answer\":\"\"}],\"note\":\"第2题看不清\"}");
  eq(true,r.startsWith("答案卡：1-B\n\n1. B（脾） — 木克土\n2. ?\n备注：第2题看不清"));

  // empty questions JSON
  eq("未解析到题目（已收到 JSON，但 questions 为空）",Answers.render("{\"questions\":[]}"));
  // unbalanced JSON falls back to raw
  eq("{\"questions\":[",Answers.render("{\"questions\":["));
  // escaped unicode in strings
  Answers.Parsed u=Answers.parse("{\"questions\":[{\"number\":\"1\",\"answer\":\"A\",\"reason\":\"\\u80be\"}]}");
  eq("肾",u.items.get(0).reason);
  // invalid answer letter is dropped from card but question still listed
  Answers.Parsed z=Answers.parse("{\"questions\":[{\"number\":\"1\",\"answer\":\"Z\"}]}");
  eq(1,z.items.size());
  eq("",Answers.card(z.items));

  // numberKey normalization for duplicate detection
  eq("3",Answers.numberKey("3"));
  eq("3",Answers.numberKey("第3题"));
  eq("3",Answers.numberKey(" 03 "));
  eq("3",Answers.numberKey("3."));
  eq("",Answers.numberKey(""));
  eq("",Answers.numberKey(null));

  // merge keeps first occurrence, fills empty fields from duplicates, reports conflicting answers
  Answers.Parsed d=Answers.parse("{\"questions\":[{\"number\":\"1\",\"answer\":\"B\",\"option_text\":\"脾\"},{\"number\":\"第1题\",\"answer\":\"B\",\"reason\":\"木克土\"},{\"number\":\"2\",\"answer\":\"\"},{\"number\":\"02\",\"answer\":\"C\",\"option_text\":\"肾\"}]}");
  Answers.Merge mg=Answers.merge(d.items);
  eq(2,mg.items.size());
  eq(2,mg.duplicates);
  eq(2,mg.filled);
  eq(0,mg.conflicts.size());
  eq("脾",mg.items.get(0).optionText);
  eq("木克土",mg.items.get(0).reason);
  eq("C",mg.items.get(1).answer);
  eq("肾",mg.items.get(1).optionText);
  eq("1-B 2-C",Answers.card(mg.items));
  String dm=Answers.render("{\"questions\":[{\"number\":\"1\",\"answer\":\"B\"},{\"number\":\"1\",\"answer\":\"B\"},{\"number\":\"2\",\"answer\":\"\"},{\"number\":\"02\",\"answer\":\"C\"}]}");
  eq(true,dm.startsWith("答案卡：1-B 2-C\n\n1. B\n2. C\n合并重复题 2 条，补齐 1 条，无冲突"));

  // conflicting duplicate answers: conflict withheld
  Answers.Parsed cf=Answers.parse("{\"questions\":[{\"number\":\"1\",\"answer\":\"B\"},{\"number\":\"1\",\"answer\":\"C\"}]}");
  Answers.Merge cm=Answers.merge(cf.items);
  eq(1,cm.items.size());
  eq("",cm.items.get(0).answer);
  eq(1,cm.duplicates);
  eq(0,cm.filled);
  eq(1,cm.conflicts.size());
  eq("1: B / C",cm.conflicts.get(0));
  eq(true,Answers.render("{\"questions\":[{\"number\":\"1\",\"answer\":\"B\"},{\"number\":\"1\",\"answer\":\"C\"}]}").contains("合并重复题 1 条；答案冲突 1 处（未确认，不入答案卡）：1: B / C"));

  eq("",Answers.card(cm.items));
  eq("",Answers.merge(java.util.Arrays.asList(new Answers.Item("2","A","",""),new Answers.Item("02","C","",""),new Answers.Item("2","A","",""))).items.get(0).answer);
  // items without a number are never merged
  Answers.Parsed nn=Answers.parse("{\"questions\":[{\"answer\":\"A\"},{\"answer\":\"B\"}]}");
  Answers.Merge nm=Answers.merge(nn.items);
  eq(2,nm.items.size());
  eq(0,nm.duplicates);
  eq(0,Answers.merge(null).items.size());

  // parallel per-page results: merged card, duplicate/conflict, page notes and failures
  java.util.List<Answers.PageResult> pages=java.util.Arrays.asList(
   Answers.PageResult.ok("{\"questions\":[{\"number\":\"3\",\"answer\":\"B\",\"option_text\":\"肺\"},{\"number\":\"4\",\"answer\":\"B\",\"option_text\":\"母令子虚\"}]}"),
   Answers.PageResult.ok("{\"questions\":[{\"number\":\"3\",\"answer\":\"B\",\"reason\":\"勾选\"},{\"number\":\"6\",\"answer\":\"B\",\"option_text\":\"气能生血\"}],\"note\":\"第5题截断\"}"),
   Answers.PageResult.fail("HTTP 502"));
  String rp=Answers.renderPages(pages);
  eq(true,rp.startsWith("答案卡：3-B 4-B 6-B\n\n3. B（肺） — 勾选\n4. B（母令子虚）\n6. B（气能生血）\n合并重复题 1 条，补齐 1 条，无冲突\n第 2 页备注：第5题截断\n第 3 页请求失败：HTTP 502"));
  // conflicting answers across pages are surfaced
  String rc=Answers.renderPages(java.util.Arrays.asList(Answers.PageResult.ok("{\"questions\":[{\"number\":\"1\",\"answer\":\"A\"}]}"),Answers.PageResult.ok("{\"questions\":[{\"number\":\"1\",\"answer\":\"C\"}]}")));
  eq(true,rc.contains("合并重复题 1 条；答案冲突 1 处（未确认，不入答案卡）：1: A / C"));
  // non-JSON page content is reported as a note, not silently dropped
  String rn=Answers.renderPages(java.util.Arrays.asList(Answers.PageResult.ok("{\"questions\":[{\"number\":\"1\",\"answer\":\"A\"}]}"),Answers.PageResult.ok("1. B\n2. C")));
  eq(true,rn.contains("第 2 页未返回 JSON：1. B"));
  // empty content page is a failure
  eq(true,Answers.renderPages(java.util.Arrays.asList(Answers.PageResult.ok(""),Answers.PageResult.ok("{\"questions\":[{\"number\":\"2\",\"answer\":\"D\"}]}"))).contains("第 1 页请求失败：网关返回了空内容"));
  // single page delegates to render
  eq("答案卡：1-A\n\n1. A",Answers.renderPages(java.util.Collections.singletonList(Answers.PageResult.ok("{\"questions\":[{\"number\":\"1\",\"answer\":\"A\"}]}"))));
  eq("第 1 页请求失败：HTTP 500",Answers.renderPages(java.util.Collections.singletonList(Answers.PageResult.fail("HTTP 500"))));
  // all pages fail: no questions but failures listed
  eq(true,Answers.renderPages(java.util.Arrays.asList(Answers.PageResult.fail("超时"),Answers.PageResult.fail("HTTP 500"))).contains("第 1 页请求失败：超时\n第 2 页请求失败：HTTP 500"));
  // raw view keeps per-page markers
  String raw=Answers.rawPages(java.util.Arrays.asList(Answers.PageResult.ok("{\"questions\":[]}"),Answers.PageResult.fail("HTTP 502")));
  eq("[页 1]\n{\"questions\":[]}\n\n[页 2]\n请求失败：HTTP 502",raw);
  // truncate helper
  eq("abc",Answers.truncate("abc",3));
  eq("ab…",Answers.truncate("abcdef",2));
  eq("",Answers.truncate(null,5));

  System.out.println(n+" answers checks passed");
 }
}
