package app.practice;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Fixture extends Activity {
    static Fixture foreground;
    static final String LABEL = "A. 程序计数器";
    static final String OTHER="B. 程序状态字";
    static final String STEM="1. PC 表示什么？";
    static final String DRAFT_STEM="PC 表示什么？";
    static final String DRAFT_ANSWER="程序计数器";
    private boolean secure;
    private WebView web;
    private TextView status;
    private LinearLayout statusCard;
    private ImageView statusIcon;
    private static final String BASE = "file:///android_asset/practice-fixture.html";

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = Ui.col(this);
        root.setBackgroundColor(Ui.BG);

        // Top Bar
        LinearLayout topBar = Ui.row(this);
        topBar.setBackgroundColor(Ui.SURFACE);
        topBar.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 10));
        Ui.applySystemBarsSplit(this, topBar, root);
        topBar.addView(Ui.iconButton(this, Ui.IC_BACK, Ui.INK, Ui.SURFACE_SOFT, Ui.BORDER, Ui.RIPPLE_DARK, 36, 18, "返回", new Runnable() {
            @Override public void run() { finish(); }
        }));
        topBar.addView(Ui.text(this, "WebView 样例", 17f, Ui.INK, true), Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 10, 0, 8, 0));
        topBar.addView(Ui.pill(this, "离线 · 无 JS", Ui.SUCCESS_BG, Ui.SUCCESS, Ui.SUCCESS_BORDER, true, Ui.SUCCESS));
        root.addView(topBar, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(Ui.divider(this, Ui.BORDER));

        LinearLayout body = Ui.col(this);
        body.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 14));

        // Live Status Banner
        statusCard = Ui.row(this);
        statusCard.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        statusCard.setBackground(Ui.roundRect(Ui.PRIMARY_SOFT, Ui.dpF(this, 12), Ui.PRIMARY_BORDER, Ui.dpF(this, 1)));
        statusIcon = Ui.iconView(this, Ui.IC_INFO, Ui.PRIMARY, 17);
        statusCard.addView(statusIcon, Ui.lpM(this, Ui.dp(this, 17), Ui.dp(this, 17), 0, 0, 8, 0));
        status = Ui.text(this, "本地 WebView：不提交任何答案", 12.8f, Ui.PRIMARY, true);
        status.setLineSpacing(0f, 1.25f);
        statusCard.addView(status, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(statusCard, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        // Framed WebView Card
        LinearLayout webWrap = Ui.col(this);
        webWrap.setBackground(Ui.roundRect(Ui.SURFACE_SOFT, Ui.dpF(this, 16), Ui.BORDER, Ui.dpF(this, 1)));
        webWrap.setClipToOutline(true);
        Ui.shadow(webWrap, 1.5f, 0x1218181B);

        web = new WebView(this);
        web.setBackgroundColor(0xFFF8F9FC);
        web.getSettings().setJavaScriptEnabled(false);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setBlockNetworkLoads(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                return true;
            }
        });
        webWrap.addView(web, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        body.addView(webWrap, Ui.lpWM(this, ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f, 0, 0, 0, 12));

        // Bottom Action Dock
        LinearLayout dock = Ui.card(this, Ui.SURFACE, 16, Ui.BORDER, 14, 13);
        Ui.shadow(dock, 2f, 0x1218181B);
        dock.addView(Ui.tonalButton(this,"切换受保护截图样例",0,Ui.SURFACE_MUTED,Ui.INK_SECONDARY,Ui.BORDER,()->{
            secure=!secure;
            if(secure)getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
            else getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
            report(secure?"受保护样例已开启；悬浮窗截图应被拒绝":"受保护样例已关闭");
        }));
        dock.addView(Ui.tonalButton(this,"打开内置单选样例",0,Ui.SURFACE_MUTED,Ui.INK_SECONDARY,Ui.BORDER,
                ()->startActivity(new android.content.Intent(this,NativePractice.class).putExtra(NativePractice.RADIO_MODE,true))));
        dock.addView(Ui.tonalButton(this,"打开内置填空样例",0,Ui.SURFACE_MUTED,Ui.INK_SECONDARY,Ui.BORDER,
                ()->startActivity(new android.content.Intent(this,NativePractice.class))));
        TextView foot = Ui.text(this, "此 WebView 只读采集；填入验证在独立的内置样例。", 11.5f, Ui.INK_MUTED, false);
        foot.setGravity(Gravity.CENTER);
        dock.addView(foot, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 8, 0, 0));
        body.addView(dock, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(body, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        web.loadUrl(BASE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        foreground = this;
    }

    @Override
    protected void onPause() {
        if (foreground == this) foreground = null;
        super.onPause();
    }

    void report(String text) {
        if (foreground != this || isFinishing()) return;
        status.setText(text);
        if (text.contains("已核实") || text.contains("已选中")) {
            setStatusStyle(Ui.SUCCESS_BG, Ui.SUCCESS_BORDER, Ui.SUCCESS, Ui.IC_CHECK);
        } else if (text.contains("未接受") || text.contains("没有核实")) {
            setStatusStyle(Ui.DANGER_BG, Ui.DANGER_BORDER, Ui.DANGER, Ui.IC_ALERT);
        } else if (text.contains("未操作") || text.contains("请先") || text.contains("尚未") || text.contains("变化") || text.contains("无法")) {
            setStatusStyle(Ui.WARNING_BG, Ui.WARNING_BORDER, Ui.WARNING, Ui.IC_ALERT);
        } else {
            setStatusStyle(Ui.PRIMARY_SOFT, Ui.PRIMARY_BORDER, Ui.PRIMARY, Ui.IC_INFO);
        }
    }

    private void setStatusStyle(int bg, int border, int fg, int icon) {
        if (statusCard == null || statusIcon == null || status == null) return;
        statusCard.setBackground(Ui.roundRect(bg, Ui.dpF(this, 12), border, Ui.dpF(this, 1)));
        statusIcon.setImageDrawable(new Ui.IconDrawable(icon, fg, Ui.dpF(this, 1.9f)));
        status.setTextColor(fg);
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
