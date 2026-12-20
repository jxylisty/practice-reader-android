
package app.practice;
import java.util.*;

// Independent horizontal-image specialization. For an axis-aligned rectangle, the bounding
// rectangle of the Euclidean round offset by d is [xmin-d,xmax+d] x [ymin-d,ymax+d].
// DB's area*unclip/perimeter distance is used with fixed RapidOCR 1.4.4 configuration.
// Component AABB (not OpenCV minAreaRect), non-integer offset + enclosing pixel edges,
// and omitted hole contours mean this is not a general or bit-identical OpenCV DB port.
final class RapidLocalGeometry {
 static final float MASK=.30f, BOX=.50f;
 static final double UNCLIP=1.6;
 static final int MAX=1000;
 static final class Box {
   final int[] core; final int l,t,r,b,gap;final double score;final boolean edge,horizontal;
   Box(int[] c,int l,int t,int r,int b,int gap,double score,boolean edge,boolean horizontal){
     this.core=c;this.l=l;this.t=t;this.r=r;this.b=b;this.gap=gap;this.score=score;this.edge=edge;this.horizontal=horizontal;
   }
   int[] crop(){return new int[]{l,t,r,b};}
 }
 static final class Result {
   final List<Box> boxes;final String status;final int components;
   Result(List<Box> boxes,String status,int components){this.boxes=boxes;this.status=status;this.components=components;}
 }
 static Result det(float[] f,int w,int h){
   if(w<=0||h<=0||f.length!=Math.multiplyExact(w,h))throw new IllegalArgumentException("map shape");
   int n=f.length;
   // 2x2 all-ones dilation with bottom/right anchor, as cv2 default.
   byte[] mask=new byte[n];
   for(int i=0;i<n;i++)if(f[i]>MASK){
     mask[i]=1; if(i%w+1<w)mask[i+1]=1;
     if(i+w<n){mask[i+w]=1;if(i%w+1<w)mask[i+w+1]=1;}
   }
   int[] q=new int[n]; List<Box> boxes=new ArrayList<>(); int count=0;
   for(int i=0;i<n;i++){
     if(mask[i]!=1)continue;
     if(++count>MAX)return new Result(boxes,"CANDIDATE_LIMIT",count);
     int head=0,end=1,l=w,t=h,r=0,b=0;mask[i]=2;q[0]=i;
     while(head<end){
       int at=q[head++],x=at%w,y=at/w;
       l=Math.min(x,l);t=Math.min(y,t);r=Math.max(x,r);b=Math.max(y,b);
       for(int yy=Math.max(0,y-1);yy<=Math.min(h-1,y+1);yy++)
       for(int xx=Math.max(0,x-1);xx<=Math.min(w-1,x+1);xx++){
         int j=yy*w+xx;if(mask[j]==1){mask[j]=2;q[end++]=j;}
       }
     }
     int a=r-l,z=b-t;if(Math.min(a,z)<3)continue;
     double sum=0;int[] support=new int[a+1];
     for(int y=t;y<=b;y++)for(int x=l;x<=r;x++){
       float v=f[y*w+x];sum+=v;
       if(v>MASK)support[x-l]++;
     }
     double score=sum/((a+1)*(z+1));if(score<BOX)continue;
     int gap=0, streak=0, inset=Math.max(1,z/2), lowBound=Math.max(1,z/6);
     for(int x=inset;x<support.length-inset;x++){
       streak=support[x]<=lowBound?streak+1:0;gap=Math.max(gap,streak);
     }
     double d=UNCLIP*(double)a*z/(2.0*(a+z));
     if(Math.min(a,z)+2*d<5)continue;
     int x0=(int)Math.floor(l-d),y0=(int)Math.floor(t-d),x1=1+(int)Math.ceil(r+d),y1=1+(int)Math.ceil(b+d);
     // One quarter of the unexpanded line-core height, or four pixels, whichever is larger.
     int margin=Math.max(4,(z+3)/4);
     boolean edge=x0<margin||y0<margin||x1>w-margin||y1>h-margin;
     boxes.add(new Box(new int[]{l,t,r+1,b+1},Math.max(0,x0),Math.max(0,y0),Math.min(w,x1),Math.min(h,y1),
        gap,score,edge,a>=2*z));
   }
   boxes.sort(Comparator.comparingInt((Box a)->a.t).thenComparingInt(a->a.l));
   String status=boxes.isEmpty()?"NO_BOX":"HORIZONTAL_CANDIDATES";
   for(Box a:boxes)if(a.edge)return new Result(boxes,"EDGE_RISK",count);
   for(Box a:boxes)if(!a.horizontal)return new Result(boxes,"NON_HORIZONTAL",count);
   for(Box a:boxes)if(a.gap>=Math.max(5,(a.core[3]-a.core[1])/3))return new Result(boxes,"HORIZONTAL_GUTTER_RISK",count);
   for(int i=0;i<boxes.size();i++)for(int j=i+1;j<boxes.size();j++){
     Box a=boxes.get(i),b=boxes.get(j);
     if(Math.max(a.t,b.t)<Math.min(a.b,b.b))return new Result(boxes,"COLLIDING_LINES",count);
   }
   return new Result(boxes,status,count);
 }
}
