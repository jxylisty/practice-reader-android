package app.practice;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class Main extends Activity {
    private enum Screen { HOME, RESULTS, TOOLS, DEVELOPER, DEMO }
    private static Main foreground;
    private Screen screen = Screen.HOME;
    private boolean currentShuffle;
    private boolean onlyReview;

    static boolean launcherSurfaceVisible() {
        return foreground != null && foreground.screen != Screen.DEMO;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) {
            try { screen = Screen.valueOf(state.getString("screen", Screen.HOME.name())); }
            catch (IllegalArgumentException ignored) { screen = Screen.HOME; }
            currentShuffle = state.getBoolean("shuffle");
            onlyReview = state.getBoolean("review");
        }
        readNavigation();
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        foreground = this;
        if (screen == Screen.HOME || screen == Screen.RESULTS) render();
    }

    @Override protected void onPause() {
        if (foreground == this) foreground = null;
        super.onPause();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (readNavigation()) render();
    }

    // A process-local, one-shot request can only be set by this app's own floating results action.
    private boolean readNavigation() {
        if (!Reader.takeResultsRequest()) return false;
        screen = Screen.RESULTS;
        onlyReview = false;
        return true;
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("screen", screen.name());
        state.putBoolean("shuffle", currentShuffle);
        state.putBoolean("review", onlyReview);
    }

    @Override public void onBackPressed() {
        switch (screen) {
            case RESULTS: case TOOLS: open(Screen.HOME); break;
            case DEVELOPER: open(Screen.TOOLS); break;
            case DEMO: open(Screen.DEVELOPER); break;
            default: super.onBackPressed();
        }
    }

    private void open(Screen next) {
        if (next != Screen.RESULTS) onlyReview = false;
        screen = next;
        render();
    }

    private void show(boolean demo, boolean shuffle) {
        currentShuffle = shuffle;
        open(demo ? Screen.DEMO : Screen.DEVELOPER);
    }

    private void render() {
        // The results surface may contain captured text, keep it out of system screenshots.
        if (screen == Screen.RESULTS) getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        if (screen == Screen.HOME) renderHome();
        else if (screen == Screen.RESULTS) renderResults();
        else if (screen == Screen.TOOLS) renderTools();
        else if (screen == Screen.DEVELOPER) renderDeveloper();
        else renderDemo(currentShuffle);
    }

    private LinearLayout page(String title, String eyebrow, Screen back) {
        LinearLayout root = Ui.col(this);
        root.setBackgroundColor(Ui.BG);
        Ui.applySystemBars(this, root, 0, 0, 0, 0);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        root.addView(scroll, Ui.lp(-1, -1));
        LinearLayout body = Ui.col(this);
        body.setPadding(dp(22), dp(12), dp(22), dp(24));
        scroll.addView(body, Ui.lp(-1, -2));
        if (back != null) {
            LinearLayout nav=Ui.row(this);
            nav.addView(Ui.iconButton(this, Ui.IC_BACK, Ui.PRIMARY, Ui.PRIMARY_SOFT, Ui.PRIMARY_BORDER,
                    Ui.RIPPLE_DARK, 48, 19, "返回", () -> open(back)));
            body.addView(nav, Ui.lpM(this, -1, -2, 0, 0, 0, 13));
        }
        TextView kicker=Ui.text(this,eyebrow,12f,Ui.PRIMARY,true);
        body.addView(kicker, Ui.lpM(this, -1, -2, 0, 0, 0, 11));
        body.addView(Ui.divider(this,Ui.BORDER));
        TextView heading=Ui.text(this,title,back==null?43f:32f,Ui.INK,true);
        heading.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        if (Build.VERSION.SDK_INT>=28) heading.setAccessibilityHeading(true);
        body.addView(heading, Ui.lpM(this,-1,-2,0,15,0,6));
        setContentView(root);
        return body;
    }

    private void renderHome() {
        LinearLayout body=page("拾题", "练习工作台", null);
        body.addView(note("在练习页面读题，在这里核对。"),Ui.lpM(this,-1,-2,0,0,0,19));
        Reader reader=Reader.instance;
        boolean connected=reader!=null&&!reader.destroyed;
        LinearLayout service=Ui.card(this,Ui.SURFACE,16,Ui.BORDER,17,15);
        service.addView(Ui.text(this,connected?"悬浮窗已连接":"悬浮窗待开启",17f,Ui.INK,true));
        service.addView(note(connected?"到练习页面点悬浮球，再点「开始读题」。":"首次使用请在系统无障碍设置中开启拾题服务。"),
                Ui.lpM(this,-1,-2,0,6,0,12));
        primary(service,connected?"显示悬浮球":"开启悬浮窗",Ui.IC_SCAN,()->{
            Reader current=Reader.instance;
            if (current==null || current.destroyed) startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            else current.showBubbleFromHome();
        });
        body.addView(service,Ui.lpM(this,-1,-2,0,0,0,17));

        int count=connected?reader.drafts.rows().size():0;
        boolean hasRead=connected&&!reader.latestReading().isEmpty();
        String detail=count>0?count+" 条草稿 · 本次会话":hasRead?"查看最近读题原文":"查看最近读题与本次会话草稿";
        entry(body,Ui.IC_BOOK,"结果与草稿",detail,()->open(Screen.RESULTS));
        entry(body,Ui.IC_SETTINGS,"工具与设置","截图识别、悬浮窗与模型连接",()->open(Screen.TOOLS));
        body.addView(note("外部页面仅供读取。选填仅在本机练习内执行；拾题不会提交。"),
                Ui.lpM(this,-1,-2,0,8,0,0));
    }

    private void renderResults() {
        LinearLayout body=page("结果与草稿","本次会话",Screen.HOME);
        Reader reader=Reader.instance;
        List<Drafts.Row> rows=reader==null?new ArrayList<>():new ArrayList<>(reader.drafts.rows());
        String reading=reader==null?"":reader.latestReading();
        if (rows.isEmpty() && reading.isEmpty()) {
            LinearLayout empty=Ui.card(this,Ui.SURFACE,16,Ui.BORDER,16,15);
            empty.addView(Ui.text(this,"这里会显示读题记录",17f,Ui.INK,true));
            empty.addView(note("到练习页面，从悬浮窗开始读题。读到的原文和生成的草稿会出现在这里。"),
                    Ui.lpM(this,-1,-2,0,6,0,0));
            body.addView(empty);
            return;
        }
        body.addView(note("草稿需要手动核对。记录仅在本次服务会话中保留。"),Ui.lpM(this,-1,-2,0,0,0,9));
        if (!reading.isEmpty()) {
            LinearLayout local=Ui.card(this, Ui.SURFACE,14,Ui.BORDER,14,12);
            TextView transcript=Ui.text(this,shorten(reading,150),14f,Ui.INK,false);
            transcript.setTextIsSelectable(false);
            local.addView(Ui.text(this,"最近读题原文",16f,Ui.INK,true));
            local.addView(transcript,Ui.lpM(this,-1,-2,0,7,0,8));
            TextView toggle=Ui.text(this,"展开原文",13f,Ui.PRIMARY,true);
            toggle.setMinHeight(dp(48));
            toggle.setGravity(Gravity.CENTER_VERTICAL);
            toggle.setBackground(Ui.rippleRound(Ui.PRIMARY_SOFT,Ui.RIPPLE_DARK,dp(8),0,0));
            toggle.setPadding(dp(10),0,dp(10),0);
            toggle.setFocusable(true);
            toggle.setOnClickListener(v->{
                boolean open=!toggle.isSelected();
                toggle.setSelected(open);
                toggle.setText(open?"收起原文":"展开原文");
                transcript.setText(open?reading:shorten(reading,150));
                transcript.setTextIsSelectable(open);
            });
            local.addView(toggle);
            body.addView(local,Ui.lpM(this,-1,-2,0,1,0,17));
        }
        body.addView(Ui.text(this,"答案草稿",21f,Ui.INK,true),Ui.lpM(this,-1,-2,0,0,0,8));
        if (rows.isEmpty()) {
            body.addView(note("本次会话还没有草稿。"));
            return;
        }
        int review=0;
        for (Drafts.Row row:rows) if (row.status!=Drafts.Status.READY) review++;
        LinearLayout filters=Ui.row(this);
        filter(filters,"全部 "+rows.size(),!onlyReview,()->{onlyReview=false;renderResults();});
        filter(filters,"待核对 "+review,onlyReview,()->{onlyReview=true;renderResults();});
        body.addView(filters,Ui.lpM(this,-1,-2,0,0,0,12));
        if (onlyReview&&review==0) body.addView(note("当前没有标记为缺失或不确定的草稿。"));
        for (int i=rows.size()-1;i>=0;i--) {
            Drafts.Row draft=rows.get(i);
            if (onlyReview && draft.status==Drafts.Status.READY) continue;
            LinearLayout tile=Ui.card(this,Ui.SURFACE,14,Ui.BORDER,14,12);
            String status=draft.status==Drafts.Status.MISSING?"缺失":draft.status==Drafts.Status.UNSURE?"不确定":"草稿";
            tile.addView(Ui.text(this,status,12f,draft.status==Drafts.Status.READY?Ui.PRIMARY:0xFF992C48,true));
            tile.addView(Ui.text(this,draft.stem,15f,Ui.INK,true),Ui.lpM(this,-1,-2,0,4,0,7));
            tile.addView(note(draft.answer.isEmpty()?"未记录答案":draft.answer));
            if (draft.status==Drafts.Status.READY&&!draft.answer.trim().isEmpty()) {
                LinearLayout copy=Ui.tonalButton(this,"复制答案",Ui.IC_COPY,Ui.PRIMARY_SOFT,Ui.PRIMARY,Ui.PRIMARY_BORDER,()->copy(draft.answer));
                copy.setMinimumHeight(dp(48));
                tile.addView(copy,Ui.lpM(this,-1,-2,0,8,0,0));
            }
            body.addView(tile,Ui.lpM(this,-1,-2,0,0,0,8));
        }
    }

    private void renderTools() {
        LinearLayout body=page("工具与设置","拾题",Screen.HOME);
        entry(body,Ui.IC_IMAGES,"本地截图识别","从系统文件选择器选图，设备内转成文字",()->startActivity(new Intent(this,Ocr.class)));
        entry(body,Ui.IC_SETTINGS,"悬浮窗设置","大小、停靠位置与交互选项",()->settings(SettingsActivity.TAB_OVERLAY));
        entry(body,Ui.IC_KEY,"模型连接","配置网关与模型",()->settings(SettingsActivity.TAB_API));
        entry(body,Ui.IC_POWER,"系统无障碍设置","管理拾题服务",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        body.addView(Ui.divider(this,Ui.BORDER),Ui.lpM(this,-1,dp(1),0,9,0,12));
        entry(body,Ui.IC_TARGET,"开发者工具","只放验证和演示页面",()->open(Screen.DEVELOPER));
    }

    private void renderDeveloper() {
        LinearLayout body=page("开发者工具","测试与演示",Screen.TOOLS);
        body.addView(note("这些页面仅用于验证读题、重排和本机控件回读。"),Ui.lpM(this,-1,-2,0,0,0,14));
        entry(body,Ui.IC_TARGET,"原生单选样例","测试本机单选与回读",()->startActivity(new Intent(this,NativePractice.class).putExtra(NativePractice.RADIO_MODE,true)));
        entry(body,Ui.IC_BOOK,"原生填空样例","测试本机填空与回读",()->startActivity(new Intent(this,NativePractice.class)));
        entry(body,Ui.IC_SHUFFLE,"选项重排样例","验证选项换序后重新核对",()->show(true,false));
        entry(body,Ui.IC_GLOBE,"WebView 只读样例","验证自有网页的可读边界",()->startActivity(new Intent(this,Fixture.class)));
    }

    private void entry(LinearLayout body,int icon,String title,String sub,Runnable click) {
        LinearLayout tile=Ui.row(this);
        tile.setPadding(dp(12),dp(10),dp(12),dp(10));
        tile.setMinimumHeight(dp(68));
        tile.setBackground(Ui.rippleRound(Ui.SURFACE,Ui.RIPPLE_DARK,dp(13),Ui.BORDER,dp(1)));
        tile.addView(Ui.iconBadge(this,icon,Ui.PRIMARY,Ui.PRIMARY_SOFT,0,36,18,10));
        LinearLayout text=Ui.col(this);
        text.addView(Ui.text(this,title,15f,Ui.INK,true));
        text.addView(note(sub),Ui.lpM(this,-1,-2,0,3,0,0));
        tile.addView(text,Ui.lpWM(this,0,-2,1f,9,0,7,0));
        ImageView arrow=Ui.iconView(this,Ui.IC_CHEV_RIGHT,Ui.INK_MUTED,17);
        tile.addView(arrow);
        tile.setContentDescription(title+"，"+sub);
        tile.setFocusable(true);
        tile.setOnClickListener(v->{Ui.tapHaptic(v);click.run();});
        body.addView(tile,Ui.lpM(this,-1,-2,0,0,0,9));
    }

    private void primary(LinearLayout body,String title,int icon,Runnable click) {
        LinearLayout b=Ui.primaryButton(this,title,icon,click);
        b.setMinimumHeight(dp(52));
        body.addView(b,Ui.lp(-1,-2));
    }

    private void filter(LinearLayout bar,String title,boolean selected,Runnable click) {
        TextView t=Ui.text(this,title,14f,selected?Ui.PRIMARY:Ui.INK_SECONDARY,true);
        t.setMinHeight(dp(48));t.setGravity(Gravity.CENTER);t.setFocusable(true);t.setSelected(selected);
        t.setBackground(Ui.rippleRound(selected?Ui.PRIMARY_SOFT:Ui.SURFACE,Ui.RIPPLE_DARK,dp(9),selected?Ui.PRIMARY:Ui.BORDER,dp(1)));
        t.setOnClickListener(v->click.run());
        bar.addView(t,Ui.lpWM(this,0,-2,1f,bar.getChildCount()==0?0:7,0,0,0));
    }

    private void settings(String tab) {
        startActivity(new Intent(this,SettingsActivity.class).putExtra(SettingsActivity.EXTRA_TAB,tab));
    }

    private void copy(String value) {
        ClipboardManager cb=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        if (cb==null) return;
        ClipData clip=ClipData.newPlainText("答案草稿",value);
        if (Build.VERSION.SDK_INT>=33) {
            android.os.PersistableBundle extras=new android.os.PersistableBundle();
            extras.putBoolean(android.content.ClipDescription.EXTRA_IS_SENSITIVE,true);
            clip.getDescription().setExtras(extras);
        }
        cb.setPrimaryClip(clip);
        Toast.makeText(this,"已复制答案草稿",Toast.LENGTH_SHORT).show();
    }

    private TextView note(String value) {
        TextView t=Ui.text(this,value,13f,Ui.INK_SECONDARY,false);
        t.setLineSpacing(0f,1.22f);
        return t;
    }

    private int dp(int value) { return Ui.dp(this,value); }

    private static String shorten(String text,int max) {
        if (text.length()<=max) return text;
        int end=Character.isHighSurrogate(text.charAt(max-1))?max-1:max;
        return text.substring(0,end)+"…";
    }

    private void renderDemo(final boolean shuffle) {
        LinearLayout root = Ui.col(this);
        root.setBackgroundColor(Ui.BG);

        // Sticky Header Bar (above ScrollView so Align.group never sees overlap with questions)
        LinearLayout topBar = Ui.col(this);
        topBar.setBackgroundColor(Ui.SURFACE);
        topBar.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 12));
        Ui.applySystemBarsSplit(this, topBar, root);

        LinearLayout navRow = Ui.row(this);
        LinearLayout back = Ui.iconButton(this, Ui.IC_BACK, Ui.INK, Ui.SURFACE_SOFT, Ui.BORDER, Ui.RIPPLE_DARK, 48, 18, "返回开发者工具", new Runnable() {
            @Override public void run() { show(false, false); }
        });
        navRow.addView(back);

        TextView pageTitle = Ui.text(this, "本地样例练习", 17f, Ui.INK, true);
        navRow.addView(pageTitle, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 10, 0, 8, 0));

        LinearLayout orderBadge = shuffle
                ? Ui.pill(this, "A / B 已互换", Ui.WARNING_BG, Ui.WARNING, Ui.WARNING_BORDER, true, Ui.WARNING_ICON)
                : Ui.pill(this, "默认顺序", Ui.PRIMARY_SOFT, Ui.PRIMARY, Ui.PRIMARY_BORDER, true, Ui.PRIMARY);
        navRow.addView(orderBadge);
        topBar.addView(navRow);

        LinearLayout toggleBtn = Ui.actionButton(
                this,
                shuffle ? "恢复默认 A / B 顺序" : "切换 A / B 顺序",
                Ui.IC_SHUFFLE,
                shuffle ? Ui.WARNING_BG : Ui.PRIMARY,
                shuffle ? Ui.WARNING : 0xFFFFFFFF,
                shuffle ? Ui.WARNING_BORDER : 0,
                shuffle ? Ui.RIPPLE_DARK : Ui.RIPPLE_WHITE,
                42,
                new Runnable() {
                    @Override public void run() { show(true, !shuffle); }
                }
        );
        topBar.addView(toggleBtn, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 10, 0, 8));

        TextView tip = Ui.text(this, "从悬浮窗「更多」选「读文字」并保存目标，再切换顺序，点「样例核对」。", 11.8f, Ui.INK_MUTED, false);
        topBar.addView(tip);
        root.addView(topBar, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(Ui.divider(this, Ui.BORDER));

        // Question list (strictly 3 unmodified text nodes per card: stem, A, B — preserves Align.group())
        ScrollView sc = new ScrollView(this);
        LinearLayout list = Ui.col(this);
        list.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 28));

        for (int i = 1; i <= 24; i++) {
            LinearLayout box = Ui.card(this, Ui.SURFACE, 15, Ui.BORDER, 15, 14);
            Ui.shadow(box, 1f, 0x0E18181B);

            String stemStr = i + ". 样例 " + i + "：PC 表示什么？";
            TextView stem = Ui.text(this, stemStr, 15.5f, Ui.INK, true);
            stem.setText(Ui.styledPrefix(stemStr, i + ".", Ui.PRIMARY));
            stem.setLineSpacing(0f, 1.28f);
            box.addView(stem, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

            String optAStr = shuffle ? "A. 程序状态字" : "A. 程序计数器";
            String optBStr = shuffle ? "B. 程序计数器" : "B. 程序状态字";
            box.addView(optionPill(optAStr, "A.", shuffle), Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 7));
            box.addView(optionPill(optBStr, "B.", shuffle), Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            list.addView(box, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));
        }

        sc.addView(list, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sc, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private TextView optionPill(String full, String prefix, boolean shuffled) {
        TextView t = Ui.text(this, full, 14.5f, Ui.INK, false);
        t.setText(Ui.styledPrefix(full, prefix, shuffled ? Ui.WARNING : Ui.PRIMARY));
        t.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        t.setBackground(Ui.roundRect(
                shuffled ? Ui.WARNING_BG : Ui.SURFACE_SOFT,
                Ui.dpF(this, 10),
                shuffled ? Ui.WARNING_BORDER : Ui.BORDER,
                Ui.dpF(this, 1)
        ));
        return t;
    }
}
