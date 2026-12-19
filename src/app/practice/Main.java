package app.practice;
import android.app.*;import android.os.*;import android.content.*;import android.provider.Settings;import android.widget.*;
public class Main extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);show(false,false);}
 void show(boolean demo,boolean shuffle){
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(36,54,36,36);
  ScrollView sc=new ScrollView(this);sc.addView(l);setContentView(sc);
  if(!demo){label(l,"题目速读 0.4\n只在你点击悬浮窗时读取；编辑预览后才发送。不替你选择、签到或提交。");btn(l,"打开无障碍设置",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));btn(l,"打开样例练习",()->show(true,false));btn(l,"本地截图识别",()->startActivity(new Intent(this,Ocr.class)));btn(l,"打开 WebView 样例",()->startActivity(new Intent(this,Fixture.class)));return;}
  btn(l,"切换 A / B 顺序",()->show(true,!shuffle));
  for(int i=1;i<=24;i++){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(0,6,0,20);l.addView(box);
    label(box,i+". 样例 "+i+"：PC 表示什么？");label(box,shuffle?"A. 程序状态字":"A. 程序计数器");label(box,shuffle?"B. 程序计数器":"B. 程序状态字");
  }
 }
 void label(LinearLayout l,String s){TextView t=new TextView(this);t.setTextSize(18);t.setPadding(0,3,0,3);t.setText(s);l.addView(t);}
 void btn(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);b.setOnClickListener(v->r.run());l.addView(b);}
}
