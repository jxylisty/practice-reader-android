package app.practice;

/** Conservative evidence only; a low-texture frame, no unique offset or changing page proves nothing. */
final class Settle {
 static final long INITIAL_DELAY_MS=300, FRAME_DELAY_MS=350, TIMEOUT_MS=2800;
 static final int MAX_FRAMES=5;
 static boolean same(byte[] a,byte[] b){
  if(a==null||b==null||a.length!=Pages.N*Pages.N||b.length!=a.length)return false;
  int sum=0, changed=0;
  for(int i=0;i<a.length;i++){
   int d=Math.abs((a[i]&255)-(b[i]&255)); sum+=d; if(d>22)changed++;
  }
  return changed<=8 && sum<=a.length*1.5;
 }
 static boolean overlap(byte[] a,byte[] b){
  if(a==null||b==null||a.length!=Pages.N*Pages.N||b.length!=a.length||same(a,b))return false;
  int n=Pages.N, best=256, second=256;
  for(int offset=3;offset<=n-8;offset++){
   int sum=0, count=0, edge=0;
   // Exclude outer columns and chrome at the very top/bottom.
   for(int y=2;y<n-offset-2;y++)for(int x=2;x<n-2;x++){
    int ai=(y+offset)*n+x,bi=y*n+x,av=a[ai]&255,bv=b[bi]&255;
    sum+=Math.abs(av-bv);count++;
    if(Math.abs(av-(a[ai+1]&255))>=17&&Math.abs(bv-(b[bi+1]&255))>=17)edge++;
   }
   if(count==0||edge<Math.max(12,count/15))continue;
   int score=sum/count;
   if(score<best){second=best;best=score;}else if(score<second){second=score;}
  }
  return best<=6&&second-best>=4;
 }
}
