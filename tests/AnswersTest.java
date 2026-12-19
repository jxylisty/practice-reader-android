package app.practice;
public class AnswersTest{
 static void eq(Object a,Object b){if(!java.util.Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] x){
  Answers.Parsed p=Answers.parse("{\"questions\":[{\"number\":\"1\",\"answer\":\"B\",\"option_text\":\"脾\",\"reason\":\"肝属木，木克土\"},{\"number\":2,\"answer\":\"B. 脾\",\"option_text\":\"脾\",\"reason\":\"命门之火\"}],\"note\":\"第3题看不清\"}");
  eq(true,p.structured);
  eq(2,p.items.size());
  eq("1",p.items.get(0).number);
  eq("B",p.items.get(0).answer);
  eq("脾",p.items.get(0).optionText);
  eq("2",p.items.get(1).number);
  eq("B",p.items.get(1).answer);
  eq("第3题看不清",p.note);
  eq("1-B 2-B",Answers.card(p.items));

  // markdown fence + prose before/after
  Answers.Parsed f=Answers.parse("好的，结果如下：\n```json\n{\"questions\":[{\"number\":\"3\",\"answer\":\"选C\"}]}\n```\n以上。");
  eq(true,f.structured);
  eq(1,f.items.size());
  eq("C",f.items.get(0).answer);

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
  eq("B",Answers.normalizeAnswer("B. 脾"));
  eq("B",Answers.normalizeAnswer("选B"));
  eq("B",Answers.normalizeAnswer("答案：B"));
  eq("AC",Answers.normalizeAnswer("A、C"));
  eq("AC",Answers.normalizeAnswer("A, C"));
  eq("",Answers.normalizeAnswer("看不清"));
  eq("",Answers.normalizeAnswer(""));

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

  System.out.println("28 answers checks passed");
 }
}
