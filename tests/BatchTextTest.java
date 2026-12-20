package app.practice;
public class BatchTextTest {
 static int n; static void req(boolean ok){n++;if(!ok)throw new AssertionError("case "+n);}
 public static void main(String[] a){BatchText b=new BatchText();req(b.nonBlank==0&&b.pages==0);b.add("  ");req(b.pages==1&&b.nonBlank==0);b.add(null);req(b.pages==2&&b.nonBlank==0);String str="A".repeat(12001)+"END";b.add(str);req(b.pages==3&&b.nonBlank==1);req(b.raw().endsWith(str));req(b.raw().contains("【第1屏】\n未确认"));req(b.raw().contains("【第3屏】\n"));req(b.summary().contains("1/3")&&b.summary().contains("2 屏"));b.add(" 最后一个选项 ");req(b.raw().endsWith(" 最后一个选项 "));System.out.println(n+" raw transcript integrity checks passed");}
}
