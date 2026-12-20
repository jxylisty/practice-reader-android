package app.practice;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Local CPU OCR for one caller-authorized, visible practice bitmap at a time.
 * The caller owns capture, scope checks, bitmap lifetime, and any result verification.
 * This class neither captures a screen nor writes, uploads or confirms an answer.
 * Open, recognize, and close on a worker thread. A session can be reused across pages.
 */
public final class RapidLocal implements AutoCloseable {
    private static final int RECH=48, CLASSES=6625;
    private static final String VERSION="1.29.0";
    private static final float MIN_MEAN_CONFIDENCE=.70f;
    private static final String DET_SHA="d2a7720d45a54257208b1e13e36a8479894cb74155a5efe29462512d42f49da9";
    private static final String REC_SHA="48fc40f24f6d2a207a2b1091d3437eb3cc3eb6b676dc3ef9c37384005483683b";
    private static final String DICT_SHA="28b2362ad4ab2dc38769aa72feb535e3a9ddb3fd2a7585a05920e6393b1dc7f7";

    public enum Kind { ASSET, INIT, INPUT, INFERENCE, CLOSED }
    public static final class Failure extends IOException {
        public final Kind kind;
        private Failure(Kind kind,String message,Throwable cause){super(message,cause);this.kind=kind;}
    }
    public static final class Line {
        public final String text;
        /** Mean CTC probability across retained nonblank tokens, not question correctness. */
        public final float confidence;
        private final int left,top,right,bottom;
        private Line(String text,float confidence,int[] box){
            this.text=text;this.confidence=confidence;
            left=box[0];top=box[1];right=box[2];bottom=box[3];
        }
        /** Pixel rectangle in the caller's original bitmap. */
        public Rect bounds(){return new Rect(left,top,right,bottom);}
    }
    private final OrtEnvironment environment;
    private final OrtSession detector,recognizer;
    private final String[] labels;
    private boolean closed;

    private RapidLocal(OrtEnvironment environment,OrtSession detector,OrtSession recognizer,String[] labels){
        this.environment=environment;this.detector=detector;this.recognizer=recognizer;this.labels=labels;
    }

    public static RapidLocal open(Context context)throws Failure{
        if(context==null)throw new Failure(Kind.INPUT,"missing application context",null);
        final byte[] detBytes, recBytes;
        final String[] labels=new String[CLASSES];
        try{
            String[] tokens=new String(verify(context,"frames/recognition-dictionary.utf8",65536,DICT_SHA),
                StandardCharsets.UTF_8).split("\\r\\n|\\n|\\r");
            need(tokens.length==CLASSES-2,"unexpected OCR dictionary length");
            labels[0]="";System.arraycopy(tokens,0,labels,1,tokens.length);labels[CLASSES-1]=" ";
            detBytes=verify(context,"models/det.onnx",16_000_000,DET_SHA);
            recBytes=verify(context,"models/rec.onnx",16_000_000,REC_SHA);
        }catch(Exception ex){throw new Failure(Kind.ASSET,"bundled OCR assets unavailable or incompatible",ex);}
        OrtSession det=null, rec=null;
        try{
            OrtEnvironment env=OrtEnvironment.getEnvironment();
            env.setTelemetry(false);
            need(VERSION.equals(env.getVersion()),"incompatible ORT runtime");
            try(OrtSession.SessionOptions opts=new OrtSession.SessionOptions()){
                opts.setIntraOpNumThreads(2);opts.setInterOpNumThreads(1);
                det=env.createSession(detBytes,opts);
                rec=env.createSession(recBytes,opts);
            }
            return new RapidLocal(env,det,rec,labels);
        }catch(Exception|LinkageError ex){
            closeQuietly(rec);
            closeQuietly(det);
            throw new Failure(Kind.INIT,"unable to initialize bundled OCR",ex);
        }
    }
    private static void closeQuietly(OrtSession session){
        try{if(session!=null)session.close();}catch(Exception|LinkageError ignored){}
    }
    @Override public synchronized void close(){
        if(!closed){closed=true;try{closeQuietly(recognizer);}finally{closeQuietly(detector);}}
    }

    public synchronized List<Line> recognize(Bitmap source)throws Failure{
        if(closed)throw new Failure(Kind.CLOSED,"OCR session closed",null);
        if(source==null||source.isRecycled())throw new Failure(Kind.INPUT,"bitmap is unavailable",null);
        int ow=source.getWidth(),oh=source.getHeight();
        if(ow<=200||oh<=200||ow>4096||oh>4096)
            throw new Failure(Kind.INPUT,"bitmap dimensions outside supported range",null);
        double shrink=Math.min(1,2000.0/Math.max(ow,oh));
        int w=(int)Math.round(ow*shrink),h=(int)Math.round(oh*shrink);
        int tw=resize32(w),th=resize32(h);
        final int[] px;
        final float[] input;
        Bitmap scaled=null,work=null,detImage=null;
        try{
            scaled=Bitmap.createScaledBitmap(source,w,h,true);
            work=scaled.getConfig()==Bitmap.Config.HARDWARE?scaled.copy(Bitmap.Config.ARGB_8888,false):scaled;
            if(work==null)throw new IllegalArgumentException("no software bitmap");
            px=pixels(work);
            if(!hasContrast(px))return Collections.emptyList();
            detImage=Bitmap.createScaledBitmap(work,tw,th,true);
            input=bgr(pixels(detImage));
        }catch(RuntimeException ex){throw new Failure(Kind.INPUT,"unable to read bitmap pixels",ex);}
        finally{
            if(detImage!=null&&detImage!=work&&detImage!=scaled&&detImage!=source)detImage.recycle();
            if(work!=null&&work!=scaled&&work!=source)work.recycle();
            if(scaled!=null&&scaled!=source)scaled.recycle();
        }
        try{
            Tensor out=infer(environment,detector,input,new long[]{1,3,th,tw});
            need(Arrays.equals(out.shape,new long[]{1,1,th,tw}),"detector output dimensions");
            RapidLocalGeometry.Result result=RapidLocalGeometry.det(out.data,tw,th);
            need(!"CANDIDATE_LIMIT".equals(result.status)&&result.boxes.size()<180,"detector candidate limit");
            List<Line> lines=new ArrayList<>();
            for(RapidLocalGeometry.Box box:result.boxes){
                int[] crop=map(box.crop(),tw,th,w,h);int cw=crop[2]-crop[0],ch=crop[3]-crop[1];
                if(cw<2||ch<2||cw>50*ch)continue;
                int target=Math.max(320,(RECH*cw+ch-1)/ch);
                Tensor t=infer(environment,recognizer,recInput(px,w,crop,target),new long[]{1,3,RECH,target});
                need(t.shape.length==3&&t.shape[0]==1&&t.shape[2]==CLASSES&&t.shape[1]>0
                    &&t.data.length==t.shape[1]*CLASSES,"CTC output dimensions");
                StringBuilder text=new StringBuilder();int prev=0,n=0;double sum=0;
                for(int i=0;i<t.shape[1];i++){
                    int o=i*CLASSES,best=0;
                    for(int k=1;k<CLASSES;k++)if(t.data[o+k]>t.data[o+best])best=k;
                    if(best!=prev&&best!=0){text.append(labels[best]);sum+=t.data[o+best];n++;}
                    prev=best;
                }
                String s=text.toString().trim();
                if(n>0&&sum/n>=MIN_MEAN_CONFIDENCE&&!s.isEmpty())
                    lines.add(new Line(s,(float)(sum/n),map(box.crop(),tw,th,ow,oh)));
            }
            return Collections.unmodifiableList(lines);
        }catch(Exception|LinkageError ex){throw new Failure(Kind.INFERENCE,"local OCR inference did not complete",ex);}
    }

    private static boolean hasContrast(int[] px){
        // Reject blank/protected frames as unreadable; never recover or retry a protected capture.
        int lo=255,hi=0;
        for(int p:px){
            if((p>>>24)<32)continue;
            int v=(77*((p>>>16)&255)+150*((p>>>8)&255)+29*(p&255))>>8;
            lo=Math.min(lo,v);hi=Math.max(hi,v);
            if(hi-lo>=20)return true;
        }
        return false;
    }
    private static void need(boolean ok,String message)throws IOException{if(!ok)throw new IOException(message);}
    private static byte[] verify(Context c,String name,int cap,String expected)throws Exception{
        byte[] content;
        try(InputStream in=c.getAssets().open(name);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] block=new byte[32768];int n;
            while((n=in.read(block))!=-1){
                need(out.size()+n<=cap,"bundled asset exceeds allowed size");
                out.write(block,0,n);
            }
            content=out.toByteArray();
        }
        byte[] actual=MessageDigest.getInstance("SHA-256").digest(content);
        byte[] allowed=new byte[actual.length];
        for(int i=0;i<allowed.length;i++)allowed[i]=(byte)Integer.parseInt(expected.substring(2*i,2*i+2),16);
        need(MessageDigest.isEqual(actual,allowed),"bundled model content differs");
        return content;
    }
    private static int resize32(int s){return Math.max(32,32*(int)Math.rint(s/32.0));}
    private static int[] pixels(Bitmap b){int w=b.getWidth(),h=b.getHeight();int[] p=new int[w*h];b.getPixels(p,0,w,0,0,w,h);return p;}
    private static int[] map(int[] r,int w,int h,int ow,int oh){
        return new int[]{r[0]*ow/w,r[1]*oh/h,(r[2]*ow+w-1)/w,(r[3]*oh+h-1)/h};
    }
    private static float[] bgr(int[] p){
        float[] x=new float[p.length*3];for(int k=0;k<3;k++)for(int i=0;i<p.length;i++)
            x[k*p.length+i]=(((p[i]>>(8*k))&255)*(1f/255f)-.5f)*2;
        return x;
    }
    private static int[] weights(int index,int orig,int dst){
        int den=2*dst;
        int num=(2*index+1)*orig-dst;
        int left=Math.floorDiv(num,den),rem=num-left*den;
        if(left<0){left=0;rem=0;}
        if(left>=orig-1){left=orig-1;rem=0;}
        return new int[]{left,Math.min(left+1,orig-1),den-rem,rem,den};
    }
    private static float[] recInput(int[] px,int srcW,int[] crop,int target){
        int left=crop[0],top=crop[1],w=crop[2]-left,h=crop[3]-top;
        int resize=Math.min(target,(RECH*w+h-1)/h);
        float[] result=new float[3*RECH*target];
        for(int oy=0;oy<RECH;oy++){
            int[] a=weights(oy,h,RECH);
            for(int ox=0;ox<resize;ox++){
                int[] b=weights(ox,w,resize);
                int p00=px[(top+a[0])*srcW+left+b[0]],p01=px[(top+a[0])*srcW+left+b[1]];
                int p10=px[(top+a[1])*srcW+left+b[0]],p11=px[(top+a[1])*srcW+left+b[1]];
                long div=(long)a[4]*b[4];
                for(int c=0;c<3;c++){
                    int shift=8*c;
                    long weighted=((p00>>shift)&255)*(long)a[2]*b[2]+((p01>>shift)&255)*(long)a[2]*b[3]
                                  +((p10>>shift)&255)*(long)a[3]*b[2]+((p11>>shift)&255)*(long)a[3]*b[3];
                    int q=(int)((weighted+div/2)/div);
                    result[(c*RECH+oy)*target+ox]=(q/255.0f-0.5f)/0.5f;
                }
            }
        }
        return result;
    }

    private static final class Tensor {
        final long[] shape; final float[] data;
        Tensor(long[] s,float[] d){shape=s;data=d;}
    }
    private static Tensor infer(OrtEnvironment env,OrtSession session,float[] in,long[] dimensions)throws Exception{
        try(OnnxTensor value=OnnxTensor.createTensor(env,FloatBuffer.wrap(in),dimensions);
            OrtSession.Result results=session.run(Collections.singletonMap("x",value))){
            need(results.size()==1&&results.get(0) instanceof OnnxTensor,"expected one output tensor");
            OnnxTensor got=(OnnxTensor)results.get(0);
            long[] s=got.getInfo().getShape();
            FloatBuffer f=got.getFloatBuffer();need(f!=null&&f.hasRemaining(),"no float output");
            float[] data=new float[f.remaining()];f.get(data);
            for(float q:data)need(Float.isFinite(q),"non-finite output");
            return new Tensor(s,data);
        }
    }
}
