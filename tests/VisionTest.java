package app.practice;
public class VisionTest{
 static void eq(Object a,Object b){if(!java.util.Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 static boolean threw(Runnable r){try{r.run();return false;}catch(Exception e){return true;}}
 public static void main(String[] a){
  eq(true,Vision.fits(new byte[]{1,2,3}));
  eq(false,Vision.fits(new byte[0]));
  eq(false,Vision.fits(null));
  eq(false,Vision.fits(new byte[Vision.MAX_JPEG_BYTES+1]));
  eq(true,Vision.fits(new byte[Vision.MAX_JPEG_BYTES]));
  String b=Vision.body("gemini-3-flash","看图",new byte[]{(byte)0xff,(byte)0xd8,(byte)0xff});
  eq(true,b.contains("\"model\":\"gemini-3-flash\""));
  eq(true,b.contains("\"type\":\"image_url\""));
  eq(true,b.contains("\"url\":\"data:image/jpeg;base64,/9j/\""));
  eq(true,b.contains("\"stream\":false"));
  eq(true,b.contains("看图"));
  String q=Vision.quote("a\"b\\c\nd");
  eq("\"a\\\"b\\\\c\\nd\"",q);
  eq("\"\\u0001\"",Vision.quote("\u0001"));
  // multiple images in order
  java.util.List<byte[]> two=java.util.Arrays.asList(new byte[]{(byte)0xff,(byte)0xd8,(byte)0xff,1},new byte[]{(byte)0xff,(byte)0xd8,(byte)0xff,2});
  String mb=Vision.body("m","p",two);
  eq(2,count(mb,"\"type\":\"image_url\""));
  eq(true,mb.contains("/9j/"));
  eq(true,mb.indexOf("/9j/AQ==")>0);
  eq(true,mb.indexOf("/9j/Ag==")>mb.indexOf("/9j/AQ=="));
  eq(1,count(Vision.body("m","p",java.util.Collections.singletonList(new byte[]{1})),"\"type\":\"image_url\""));
  eq(true,threw(()->Vision.body("m","p",new java.util.ArrayList<byte[]>())));
  eq(true,threw(()->Vision.body("m","p",java.util.Collections.nCopies(Vision.MAX_IMAGES+1,new byte[]{1}))));
  eq(true,threw(()->Vision.body("m","p",java.util.Arrays.asList((byte[])null))));
  eq(true,Vision.allFit(two));
  eq(false,Vision.allFit(null));
  eq(true,Vision.DEFAULT_PROMPT.contains("\"questions\""));
  eq(true,Vision.DEFAULT_PROMPT.contains("\"answer\""));
  eq(false,Vision.content("p",null).contains("image_url"));
  eq(true,Vision.content("p",new byte[]{1}).contains("image_url"));
  System.out.println("21 vision checks passed");
 }
 static int count(String s,String k){int n=0,i=0;while((i=s.indexOf(k,i))>=0){n++;i+=k.length();}return n;}
}
