package app.practice;
import android.content.Context;
import android.graphics.*;
import com.googlecode.tesseract.android.TessBaseAPI;
import java.io.*;
import java.util.*;
/** One engine per explicitly selected batch. Never opens a socket or saves an image. */
final class LocalOcr implements AutoCloseable {
 private final TessBaseAPI tess;
 private static synchronized void stage(Context c)throws IOException{
  File d=new File(c.getFilesDir(),"tessdata");if(!d.isDirectory()&&!d.mkdir())throw new IOException();
  File target=new File(d,"chi_sim.traineddata");if(target.isFile()&&target.length()==2469156)return;
  File tmp=File.createTempFile("chi_sim",".partial",d);
  try{try(InputStream in=c.getAssets().open("tessdata/chi_sim.traineddata"); OutputStream out=new FileOutputStream(tmp)){
   byte[] b=new byte[32768];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
   if(tmp.length()!=2469156||!tmp.renameTo(target))throw new IOException();
  } finally{tmp.delete();}
 }
 LocalOcr(Context c)throws IOException{stage(c);tess=new TessBaseAPI();if(!tess.init(c.getFilesDir().getAbsolutePath(),"chi_sim",1)){tess.recycle();throw new IOException();}tess.setPageSegMode(6);}
 String read(Bitmap img){
  int lo=255,hi=0;int[] row=new int[img.getWidth()];
  for(int y=0;y<img.getHeight()&&hi-lo<20;y+=3){img.getPixels(row,0,row.length,0,y,row.length,1);
   for(int k=0;k<row.length;k+=3){int v=row[k];if((v>>>24)<32)continue;
    int z=(77*((v>>>16)&255)+150*((v>>>8)&255)+29*(v&255))>>8;lo=Math.min(lo,z);hi=Math.max(hi,z);}}
  if(!OcrPolicy.hasContrast(lo,hi))return "";
  tess.setImage(img);try{String s=tess.getUTF8Text();return s==null?"":s.trim();}finally{tess.clear();}
 }
 static String rapidText(RapidLocal rapid,Bitmap img,Cancel cancel)throws RapidLocal.Failure,IOException {
  StringBuilder text=new StringBuilder();
  for(RapidLocal.Line line:rapid.recognize(img)){
   if(cancel.cancelled())throw new IOException("cancelled");
   if(line.text==null||line.text.trim().isEmpty())continue;
   if(text.length()>0)text.append('\n');
   text.append(line.text);
  }
  return text.toString();
 }
 static String bestEffort(Context context,Bitmap img)throws IOException {
  try(RapidLocal rapid=RapidLocal.open(context)) {
   String text=rapidText(rapid,img,()->false);
   if(!text.isEmpty())return text;
  } catch(RapidLocal.Failure unavailable){ /* Retain the old on-device engine. */ }
  try(LocalOcr fallback=new LocalOcr(context)){return fallback.read(img);}
 }
 interface Cancel{boolean cancelled();}
 static BatchText batch(Context c,List<byte[]> images,Cancel cancel)throws IOException{
  BatchText b=new BatchText();
  RapidLocal rapid=null;
  LocalOcr tess=null;
  try {
   try {rapid=RapidLocal.open(c);} catch(RapidLocal.Failure unavailable) { /* Legacy fallback. */ }

   int i=0;for(byte[] image:images){if(cancel.cancelled())throw new IOException("cancelled");i++;
    BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(image,0,image.length,opts);
    int n=OcrPolicy.sample(opts.outWidth,opts.outHeight);if(n<=0)throw new IOException();opts.inJustDecodeBounds=false;opts.inSampleSize=n;
    Bitmap img=BitmapFactory.decodeByteArray(image,0,image.length,opts);if(img==null)throw new IOException();
    try {
     String result="";
     if(rapid!=null) {
      try {
       result=rapidText(rapid,img,cancel);
      } catch(RapidLocal.Failure unusable) { /* Try legacy OCR for this page. */ }
     }
     if(cancel.cancelled())throw new IOException("cancelled");
     if(result.isEmpty()){
      if(tess==null)tess=new LocalOcr(c);
      result=tess.read(img);
     }
     b.add(result);
    } finally{img.recycle();}
   }
  } finally {
   if(rapid!=null)rapid.close();
   if(tess!=null)tess.close();
  }
  return b;
 }
 public void close(){tess.recycle();}
}
