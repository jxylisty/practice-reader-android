package app.practice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** In-memory only. Nothing reads these rows as authority to act on an external app. */
final class Drafts {
 enum Status { READY, UNSURE, MISSING }
 static final class Row {
  final String stem, answer;
  Status status;
  Row(String s,String a) {
   stem=s; answer=a; status=a.trim().isEmpty()?Status.MISSING:Status.READY;
  }
 }
 private final List<Row> items=new ArrayList<>();
 List<Row> rows(){return Collections.unmodifiableList(items);}
 void clear(){items.clear();}
 Row add(String stem,String answer){
  if(stem==null||stem.trim().isEmpty()||answer==null||items.size()>=100)return null;
  if(answer.trim().isEmpty())for(Row prev:items)
   if(Align.norm(prev.stem).equals(Align.norm(stem))&&prev.status==Status.READY)prev.status=Status.UNSURE;
  for(Row row:items)if(row.stem.equals(stem)&&row.answer.equals(answer))return row;
  Row row=new Row(stem,answer);
  for(Row prev:items)if(Align.norm(prev.stem).equals(Align.norm(stem))&&!prev.answer.trim().isEmpty()&&!row.answer.trim().isEmpty()){
   if(prev.status!=Status.MISSING)prev.status=Status.UNSURE;
   row.status=Status.UNSURE;
  }
  items.add(row);return row;
 }
}
