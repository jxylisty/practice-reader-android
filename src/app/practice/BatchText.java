package app.practice;
/** Preserve page order, raw text, and explicit blank markers without counting markers as successes. */
final class BatchText {
 private final StringBuilder text=new StringBuilder(); int pages,nonBlank;
 void add(String s){pages++;if(pages>1)text.append("\n\n");text.append("【第").append(pages).append("屏】\n");
 if(s==null||s.trim().isEmpty()){text.append("未确认：未识别到文字");return;}nonBlank++;text.append(s);}
 String raw(){return text.toString();}
 String summary(){return "有文字 "+nonBlank+"/"+pages+" 屏，空白或未识别 "+(pages-nonBlank)+" 屏。仅转录，未核对题目和选项。";}
}
