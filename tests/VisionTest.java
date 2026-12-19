package app.practice;
public class VisionTest{
 static void eq(Object a,Object b){if(!java.util.Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] a){
  eq(true,Vision.fits(new byte[]{1,2,3}));
  eq(false,Vision.fits(new byte[0]));
  eq(false,Vision.fits(null));
  eq(false,Vision.fits(new byte[Vision.MAX_JPEG_BYTES+1]));
  String b=Vision.body("gemini-3-flash","看图",new byte[]{(byte)0xff,(byte)0xd8,(byte)0xff});
  eq(true,b.contains("\"model\":\"gemini-3-flash\""));
  eq(true,b.contains("\"type\":\"image_url\""));
  eq(true,b.contains("\"url\":\"data:image/jpeg;base64,/9j/\""));
  eq(true,b.contains("\"stream\":false"));
  eq(true,b.contains("看图"));
  String q=Vision.quote("a\"b\\c\nd");
  eq("\"a\\\"b\\\\c\\nd\"",q);
  System.out.println("10 vision checks passed");
 }
}
