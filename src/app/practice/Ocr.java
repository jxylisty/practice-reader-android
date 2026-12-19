package app.practice;
import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.graphics.*;
import android.widget.*;
import com.googlecode.tesseract.android.TessBaseAPI;
import java.io.*;
public final class Ocr extends Activity {
 private final int PICK=52;
 private Button choose; private TextView status; private EditText result;
 protected void onCreate(Bundle b){super.onCreate(b);
  LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(30,54,30,20);
  status=new TextView(this);status.setText("只读你本次所选图片；简体中文离线识别。若截图内容为空或系统禁止截图，此功能不能恢复原画面。");box.addView(status);
  choose=new Button(this);choose.setText("选择一张本地截图");choose.setOnClickListener(v->{
   Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");i.putExtra(Intent.EXTRA_LOCAL_ONLY,true);
   try{startActivityForResult(i,PICK);}catch(ActivityNotFoundException ex){status.setText("系统未提供文件选择器");}
  });box.addView(choose);result=new EditText(this);result.setHint("识别结果，可编辑或手动复制。不会自动发送。");result.setGravity(48);result.setMinLines(8);box.addView(result);
  ScrollView sc=new ScrollView(this);sc.addView(box);setContentView(sc);
 }
 protected void onActivityResult(int req,int code,Intent i){super.onActivityResult(req,code,i);
  if(req!=PICK||code!=RESULT_OK||i==null||i.getData()==null)return;
  Uri u=i.getData();if(!"content".equals(u.getScheme())){status.setText("只接受系统选择器授权的图片");return;}
  choose.setEnabled(false);status.setText("正在设备上识别…");result.setText("");
  new Thread(()->{String text="",message;long start=SystemClock.elapsedRealtime();
   try{text=recognize(u);message=text.isEmpty()?"没有检测到可用文字":"离线识别完成（"+(SystemClock.elapsedRealtime()-start)+" ms）；请校对后再用。";}
   catch(IllegalArgumentException e){message=e.getMessage();}
   catch(Exception | LinkageError e){message="无法读取图片或启动本地 OCR。";}
   final String t=text,m=message;runOnUiThread(()->{if(!isFinishing()&&!isDestroyed()){choose.setEnabled(true);status.setText(m);result.setText(t);}});
  },"local-ocr").start();
 }
 private String recognize(Uri uri)throws Exception{
  BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
  try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}
  int sample=OcrPolicy.sample(opts.outWidth,opts.outHeight);if(sample==0)throw new IllegalArgumentException("图片无法解析或尺寸过大");
  opts.inJustDecodeBounds=false;opts.inSampleSize=sample;opts.inPreferredConfig=Bitmap.Config.ARGB_8888;
  Bitmap img;try(InputStream in=getContentResolver().openInputStream(uri)){img=BitmapFactory.decodeStream(in,null,opts);}
  if(img==null)throw new IllegalArgumentException("图片无法解析");
  TessBaseAPI tess=null;
  try{
   int lo=255,hi=0;
   for(int y=0;y<img.getHeight();y+=3)for(int x=0;x<img.getWidth();x+=3){
    int px=img.getPixel(x,y),alpha=(px>>>24)&255;if(alpha<32)continue;
    int shade=(77*((px>>>16)&255)+150*((px>>>8)&255)+29*(px&255))>>8;lo=Math.min(lo,shade);hi=Math.max(hi,shade);
   }
   if(!OcrPolicy.hasContrast(lo,hi))throw new IllegalArgumentException("所选图像几乎是纯色，没有可识别内容。");
   File dir=new File(getFilesDir(),"tessdata");if(!dir.exists()&&!dir.mkdir())throw new IOException();
   File model=new File(dir,"chi_sim.traineddata");
   if(!model.isFile()||model.length()!=ASSET_BYTES){
    File tmp=new File(dir,"chi_sim.partial");try(InputStream in=getAssets().open("tessdata/chi_sim.traineddata");OutputStream out=new FileOutputStream(tmp)){
     byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
    }
    if(tmp.length()!=ASSET_BYTES||!tmp.renameTo(model))throw new IOException();
   }
   tess=new TessBaseAPI();
   if(!tess.init(getFilesDir().getAbsolutePath(),"chi_sim",1))throw new IOException();
   tess.setPageSegMode(6);tess.setImage(img);
   String raw=tess.getUTF8Text();if(raw==null)return "";String t=raw.trim();return t.substring(0,Math.min(12000,t.length()));
  }finally{if(tess!=null)tess.recycle();img.recycle();}
 }
 static final long ASSET_BYTES=2469156;
}
