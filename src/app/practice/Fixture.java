package app.practice;
import android.app.*;import android.os.*;import android.widget.*;import android.webkit.*;
public final class Fixture extends Activity{
 private WebView web;private TextView status;private boolean loaded;
 private static final String BASE="https://practice.invalid/";
 static final String HTML="<!doctype html><html lang='zh'><meta charset='utf-8'><meta name='viewport' content='width=device-width'><style>body{font:19px sans-serif;padding:16px}label{display:block;margin:16px 0}</style><h2>本地模拟题</h2><fieldset><legend>1. PC 表示什么？</legend><label><input type='radio' name='q1' id='a'> A. 程序计数器</label><label><input type='radio' name='q1' id='b'> B. 程序状态字</label></fieldset></html>";
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(22,52,22,16);setContentView(l);
  status=new TextView(this);status.setText("本地 WebView：不提交任何答案");l.addView(status);
  Button choose=new Button(this);choose.setText("确认选择模拟题 A");choose.setOnClickListener(v->{
   if(!loaded||web==null){status.setText("样例尚未加载");return;}
   new AlertDialog.Builder(this).setMessage("只在内置模拟题选择 A「程序计数器」，不提交。").setNegativeButton("取消",null).setPositiveButton("确认",(_d,_w)->select()).show(); 
  });l.addView(choose);web=new WebView(this);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);web.getSettings().setBlockNetworkLoads(true);
  web.setWebViewClient(new WebViewClient(){public void onPageFinished(WebView v,String url){loaded=BASE.equals(url);}public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){return true;}});
  l.addView(web,new LinearLayout.LayoutParams(-1,0,1));web.loadDataWithBaseURL(BASE,HTML,"text/html","UTF-8",null);
 }
 private void select(){if(web==null||!loaded||!BASE.equals(web.getUrl()))return;
  String script="(()=>{const a=document.querySelector('#a'),b=document.querySelector('#b'); if(!a||!b||a.name!=='q1'||a.type!=='radio'||a.disabled||!a.getClientRects().length)return false; a.click(); return a.checked&&!b.checked;})()";
  web.evaluateJavascript(script,result->{if(!isFinishing())status.setText("true".equals(result)?"已核实：本地样例 A 已选中（未提交）":"未能核实选中状态");});
 }
 protected void onDestroy(){loaded=false;if(web!=null){web.destroy();web=null;}super.onDestroy();}
}
