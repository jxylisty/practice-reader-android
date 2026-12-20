package app.practice;
final class OcrPolicy {
 static int sample(int w,int h){
  if(w<=0||h<=0||w>16000||h>16000||(long)w*h>80000000L)return 0;
  int s=1;while((((long)w+s-1)/s)*(((long)h+s-1)/s)>4500000L)s*=2;return s;
 }
 static boolean hasContrast(int lo,int hi){return hi-lo>=20;}
}
