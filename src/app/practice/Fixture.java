package app.practice;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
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
    private WebView web;
    private TextView status;
    private LinearLayout statusCard;
    private ImageView statusIcon;
    private boolean loaded;
    private static final String BASE = "https://practice.invalid/";

    static final String HTML =
            "<!doctype html><html lang='zh'><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>"
            + "body{margin:0;padding:18px 16px;background:#f8f9fc;color:#18181b;"
            + "font:16px/1.5 -apple-system,'Noto Sans SC',sans-serif;}"
            + ".tag{display:inline-block;margin-bottom:10px;padding:3px 10px;border-radius:999px;"
            + "background:#eef2ff;border:1px solid #c7d2fe;color:#4f46e5;font-size:12px;font-weight:600;}"
            + "h2{margin:0 0 14px;font-size:18px;font-weight:600;color:#18181b;letter-spacing:-0.01em;}"
            + "fieldset{margin:0;padding:16px;background:#ffffff;border:1px solid #e4e4e7;border-radius:14px;"
            + "box-shadow:0 1px 3px rgba(24,24,27,0.05);}"
            + "legend{float:left;width:100%;padding:0;margin:0 0 14px;font-size:17px;font-weight:600;color:#18181b;}"
            + "label{clear:both;display:flex;align-items:center;gap:12px;margin:0 0 10px;padding:14px 14px;"
            + "background:#f8f9fc;border:1px solid #e4e4e7;border-radius:11px;font-size:16px;color:#18181b;}"
            + "label:last-child{margin-bottom:0;}"
            + "label:has(input:checked){background:#eef2ff;border-color:#6366f1;color:#312e81;font-weight:600;}"
            + "input[type='radio']{width:20px;height:20px;margin:0;accent-color:#4f46e5;flex-shrink:0;}"
            + ".hint{margin:14px 2px 0;font-size:12.5px;color:#71717a;}"
            + "</style></head><body>"
            + "<div class='tag'>内置单选样例</div>"
            + "<h2>本地模拟题</h2>"
            + "<fieldset><legend>1. PC 表示什么？</legend>"
            + "<label><input type='radio' name='q1' id='a' aria-label='A. 程序计数器'> A. 程序计数器</label>"
            + "<label><input type='radio' name='q1' id='b' aria-label='B. 程序状态字'> B. 程序状态字</label>"
            + "</fieldset>"
            + "<p class='hint'>页面已禁用 JavaScript 与网络加载，可配合悬浮窗测试读屏与无障碍点击核实。</p>"
            + "</body></html>";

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
            public void onPageFinished(WebView v, String url) {
                loaded = BASE.equals(url);
            }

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
        LinearLayout choose = Ui.primaryButton(this, "确认选择模拟题 A", Ui.IC_CHECK, new Runnable() {
            @Override public void run() {
                if (!loaded || web == null) {
                    report("样例尚未加载");
                    return;
                }
                new AlertDialog.Builder(Fixture.this)
                        .setTitle("确认操作")
                        .setMessage("只在内置模拟题选择 A「程序计数器」，不提交。")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("确认", new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                select();
                            }
                        })
                        .show();
            }
        });
        dock.addView(choose, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView foot = Ui.text(this, "二次确认后仅通过无障碍 ACTION_CLICK 操作内置页面", 11.5f, Ui.INK_MUTED, false);
        foot.setGravity(Gravity.CENTER);
        dock.addView(foot, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 8, 0, 0));
        body.addView(dock, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(body, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        web.loadDataWithBaseURL(BASE, HTML, "text/html", "UTF-8", null);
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

    boolean live() {
        return foreground == this && !isFinishing() && loaded && web != null && BASE.equals(web.getUrl());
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

    private void select() {
        if (!live()) return;
        final Reader r = Reader.instance;
        if (r == null) {
            report("请先启用「题目速读悬浮窗」无障碍服务");
            return;
        }
        web.postDelayed(new Runnable() {
            @Override public void run() {
                if (live()) r.confirmFixture(Fixture.this);
            }
        }, 180);
    }

    @Override
    protected void onDestroy() {
        loaded = false;
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
