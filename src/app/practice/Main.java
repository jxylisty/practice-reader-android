package app.practice;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class Main extends Activity {
    private boolean inDemo;
    private boolean currentShuffle;
    private LinearLayout statusPillSlot;
    private LinearLayout heroCardSlot;
    private TextView apiEntrySub;
    private TextView overlayEntrySub;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        show(false, false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!inDemo) {
            refreshServiceStatus();
        }
    }

    @Override
    public void onBackPressed() {
        if (inDemo) {
            show(false, false);
            return;
        }
        super.onBackPressed();
    }

    void show(boolean demo, final boolean shuffle) {
        inDemo = demo;
        currentShuffle = shuffle;
        if (!demo) {
            renderHome();
        } else {
            renderDemo(shuffle);
        }
    }

    private void renderHome() {
        LinearLayout root = Ui.col(this);
        root.setBackgroundColor(Ui.BG);
        Ui.applySystemBars(this, root, 0, 0, 0, 0);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout content = Ui.col(this);
        content.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 28));
        sc.addView(content, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sc, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Top Brand Header
        LinearLayout header = Ui.row(this);
        LinearLayout brandIcon = Ui.iconBadge(this, Ui.IC_BRAND, 0xFFFFFFFF, Ui.PRIMARY, 0, 42, 22, 13);
        Ui.shadow(brandIcon, 3f, 0x554F46E5);
        header.addView(brandIcon);

        LinearLayout titleCol = Ui.col(this);
        LinearLayout titleLine = Ui.row(this);
        titleLine.addView(Ui.text(this, "题目速读", 21f, Ui.INK, true));
        LinearLayout ver = Ui.pill(this, "0.9", Ui.PRIMARY_SOFT, Ui.PRIMARY, Ui.PRIMARY_BORDER, false, 0);
        titleLine.addView(ver, Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 8, 0, 0, 0));
        titleCol.addView(titleLine);
        TextView sub = Ui.text(this, "本地无障碍读屏与预览工作台", 12.5f, Ui.INK_MUTED, false);
        titleCol.addView(sub, Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 3, 0, 0));
        header.addView(titleCol, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 12, 0, 8, 0));

        statusPillSlot = Ui.row(this);
        header.addView(statusPillSlot);
        content.addView(header, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 2, 0, 18));

        // Hero Service Status Card
        heroCardSlot = Ui.col(this);
        content.addView(heroCardSlot, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 18));

        // Section: Dedicated Settings
        TextView secCfg = Ui.text(this, "设置与配置", 12.5f, Ui.INK_MUTED, true);
        content.addView(secCfg, Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 4, 0, 0, 10));

        LinearLayout apiCard = entryCard(
                Ui.IC_KEY, Ui.PRIMARY, Ui.PRIMARY_SOFT, Ui.PRIMARY_BORDER,
                "API 与模型设置",
                "配置网关地址、模型 ID 与密钥，支持连接测试",
                new Runnable() {
                    @Override public void run() {
                        Intent i = new Intent(Main.this, SettingsActivity.class);
                        i.putExtra(SettingsActivity.EXTRA_TAB, SettingsActivity.TAB_API);
                        startActivity(i);
                    }
                }
        );
        apiEntrySub = extractEntrySubtitle(apiCard);
        content.addView(apiCard, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        LinearLayout ovCard = entryCard(
                Ui.IC_SETTINGS, Ui.INK, Ui.SURFACE_MUTED, Ui.BORDER_STRONG,
                "悬浮窗设置",
                "调整悬浮球大小、停靠边、透明度与交互提示",
                new Runnable() {
                    @Override public void run() {
                        Intent i = new Intent(Main.this, SettingsActivity.class);
                        i.putExtra(SettingsActivity.EXTRA_TAB, SettingsActivity.TAB_OVERLAY);
                        startActivity(i);
                    }
                }
        );
        overlayEntrySub = extractEntrySubtitle(ovCard);
        content.addView(ovCard, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 18));

        content.addView(entryCard(Ui.IC_IMAGES, Ui.PRIMARY, Ui.PRIMARY_SOFT, Ui.PRIMARY_BORDER, "本地截图识别", "系统选择一张截图；离线识别、校对并复制", () -> startActivity(new Intent(Main.this, Ocr.class))));
        content.addView(entryCard(Ui.IC_TARGET, Ui.PRIMARY, Ui.PRIMARY_SOFT, Ui.PRIMARY_BORDER,
                "本机选填验收", "打开自有单选页后，点悬浮窗「开始读题」",
                () -> startActivity(new Intent(Main.this, NativePractice.class).putExtra(NativePractice.RADIO_MODE,true))));
        content.addView(entryCard(Ui.IC_BOOK, Ui.PRIMARY, Ui.PRIMARY_SOFT, Ui.PRIMARY_BORDER,
                "本机填空验收", "打开自有填空页后，点悬浮窗「开始读题」",
                () -> startActivity(new Intent(Main.this, NativePractice.class))));
        // Section: Practice Sandbox
        TextView sec1 = Ui.text(this, "验证与练习", 12.5f, Ui.INK_MUTED, true);
        content.addView(sec1, Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 4, 0, 0, 10));

        LinearLayout navCard1 = entryCard(
                Ui.IC_BOOK, Ui.PRIMARY, Ui.PRIMARY_SOFT, Ui.PRIMARY_BORDER,
                "打开样例练习",
                "24 道可互换 A/B 顺序的模拟题，验证读屏与样例核对",
                new Runnable() {
                    @Override public void run() { show(true, false); }
                }
        );
        content.addView(navCard1, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        LinearLayout navCard2 = entryCard(
                Ui.IC_GLOBE, Ui.SUCCESS, Ui.SUCCESS_BG, Ui.SUCCESS_BORDER,
                "打开 WebView 样例",
                "离线内置 HTML 单选页，验证无障碍 ACTION_CLICK 与复核",
                new Runnable() {
                    @Override public void run() { startActivity(new Intent(Main.this, Fixture.class)); }
                }
        );
        content.addView(navCard2, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 18));

        // Section: Quick Steps
        TextView sec2 = Ui.text(this, "使用流程", 12.5f, Ui.INK_MUTED, true);
        content.addView(sec2, Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 4, 0, 0, 10));

        LinearLayout stepsCard = Ui.card(this, Ui.SURFACE, 16, Ui.BORDER, 16, 14);
        Ui.shadow(stepsCard, 1f, 0x1018181B);
        stepsCard.addView(stepRow("1", "开启无障碍悬浮窗", "点击上方按钮进入系统无障碍设置并启用服务"));
        stepsCard.addView(Ui.divider(this, Ui.SURFACE_MUTED), Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.75f)), 34, 10, 0, 10));
        stepsCard.addView(stepRow("2", "轻点悬浮球展开操作", "可单页/多页截屏识题（小程序可用）或无障碍读文字"));
        stepsCard.addView(Ui.divider(this, Ui.SURFACE_MUTED), Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.75f)), 34, 10, 0, 10));
        stepsCard.addView(stepRow("3", "编辑预览后按需发送", "删除无关信息再发送给 ZeroGate，密钥不落盘"));
        content.addView(stepsCard, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 16));

        // Section: Privacy Guarantees
        LinearLayout guardCard = Ui.card(this, Ui.SURFACE_SOFT, 16, Ui.BORDER, 14, 13);
        LinearLayout guardHead = Ui.row(this);
        guardHead.addView(Ui.iconView(this, Ui.IC_SHIELD, Ui.SUCCESS, 16), Ui.lpM(this, Ui.dp(this, 16), Ui.dp(this, 16), 0, 0, 6, 0));
        guardHead.addView(Ui.text(this, "隐私与操作边界", 13f, Ui.INK, true));
        guardCard.addView(guardHead, Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        LinearLayout chipRow1 = Ui.row(this);
        chipRow1.addView(Ui.pill(this, "仅点击时截屏", Ui.SURFACE, Ui.INK_SECONDARY, Ui.BORDER, false, 0));
        chipRow1.addView(Ui.pill(this, "支持离线 OCR", Ui.SURFACE, Ui.INK_SECONDARY, Ui.BORDER, false, 0), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 6, 0, 0, 0));
        chipRow1.addView(Ui.pill(this, "不读剪贴板", Ui.SURFACE, Ui.INK_SECONDARY, Ui.BORDER, false, 0), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 6, 0, 0, 0));
        guardCard.addView(chipRow1, Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 6));

        LinearLayout chipRow2 = Ui.row(this);
        chipRow2.addView(Ui.pill(this, "不自动选择/签到/提交", Ui.SURFACE, Ui.INK_SECONDARY, Ui.BORDER, false, 0));
        chipRow2.addView(Ui.pill(this, "密钥可选保存", Ui.SURFACE, Ui.INK_SECONDARY, Ui.BORDER, false, 0), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 6, 0, 0, 0));
        guardCard.addView(chipRow2);
        content.addView(guardCard, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 18));

        TextView foot = Ui.text(this, "仅在你点击悬浮窗时读取 · 仅供调试与练习辅助 · Android 8+", 11.5f, Ui.INK_FAINT, false);
        foot.setGravity(Gravity.CENTER);
        content.addView(foot, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
        refreshServiceStatus();
    }

    private void refreshServiceStatus() {
        if (statusPillSlot == null || heroCardSlot == null) return;
        boolean running = Reader.instance != null;

        statusPillSlot.removeAllViews();
        if (running) {
            statusPillSlot.addView(Ui.pill(this, "已开启", Ui.SUCCESS_BG, Ui.SUCCESS, Ui.SUCCESS_BORDER, true, Ui.SUCCESS));
        } else {
            statusPillSlot.addView(Ui.pill(this, "未开启", Ui.WARNING_BG, Ui.WARNING, Ui.WARNING_BORDER, true, Ui.WARNING_ICON));
        }

        heroCardSlot.removeAllViews();
        LinearLayout hero = Ui.card(this, running ? Ui.SURFACE : Ui.PRIMARY_SOFT, 18, running ? Ui.SUCCESS_BORDER : Ui.PRIMARY_BORDER, 16, 16);
        Ui.shadow(hero, 1.5f, running ? 0x1A059669 : 0x1F4F46E5);

        LinearLayout top = Ui.row(this);
        top.addView(Ui.iconBadge(
                this,
                running ? Ui.IC_CHECK : Ui.IC_SETTINGS,
                running ? Ui.SUCCESS : Ui.PRIMARY,
                running ? Ui.SUCCESS_BG : Ui.SURFACE,
                running ? Ui.SUCCESS_BORDER : Ui.PRIMARY_BORDER,
                40, 20, 12
        ));
        LinearLayout meta = Ui.col(this);
        meta.addView(Ui.text(this, running ? "无障碍悬浮窗已就绪" : "先开启无障碍悬浮窗", 16f, Ui.INK, true));
        TextView desc = Ui.text(
                this,
                running ? "悬浮球已挂载，可直接进入下方样例体验读屏与核对。" : "只在你点击悬浮窗时读取；编辑预览后才发送，不替你提交。",
                12.5f, Ui.INK_SECONDARY, false
        );
        desc.setLineSpacing(0f, 1.28f);
        meta.addView(desc, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 4, 0, 0));
        top.addView(meta, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 12, 0, 0, 0));
        hero.addView(top);

        Runnable openSettings = new Runnable() {
            @Override public void run() { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }
        };
        LinearLayout cta;
        if (running) {
            cta = Ui.tonalButton(this, "管理无障碍设置", Ui.IC_SETTINGS, Ui.SURFACE_SOFT, Ui.INK, Ui.BORDER, openSettings);
        } else {
            cta = Ui.primaryButton(this, "打开无障碍设置", Ui.IC_SETTINGS, openSettings);
        }
        hero.addView(cta, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 14, 0, 0));
        heroCardSlot.addView(hero);

        if (apiEntrySub != null) {
            if (SettingsStore.isApiConfigured(this)) {
                apiEntrySub.setText(SettingsStore.model(this) + (SettingsStore.hasKey(this) ? " · 已填密钥" : " · 无密钥"));
            } else {
                apiEntrySub.setText("配置网关地址、模型 ID 与密钥，支持连接测试");
            }
        }
        if (overlayEntrySub != null) {
            String side = SettingsStore.dockRight(this) ? "右侧" : "左侧";
            String dim = SettingsStore.idleDim(this) ? ("闲置 " + SettingsStore.dimAlphaPercent(this) + "%") : "常亮";
            overlayEntrySub.setText(side + "停靠 · " + SettingsStore.bubbleDp(this) + "dp · " + dim);
        }
    }

    private TextView extractEntrySubtitle(LinearLayout card) {
        LinearLayout texts = (LinearLayout) card.getChildAt(1);
        return (TextView) texts.getChildAt(1);
    }

    private LinearLayout entryCard(int icon, int iconColor, int iconBg, int iconBorder, String title, String subtitle, final Runnable onClick) {
        LinearLayout card = Ui.row(this);
        card.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        card.setBackground(Ui.rippleRound(Ui.SURFACE, Ui.RIPPLE_DARK, Ui.dpF(this, 16), Ui.BORDER, Ui.dpF(this, 1)));
        Ui.shadow(card, 1f, 0x1018181B);
        card.setClickable(true);
        card.setFocusable(true);
        card.addView(Ui.iconBadge(this, icon, iconColor, iconBg, iconBorder, 42, 20, 12));

        LinearLayout texts = Ui.col(this);
        texts.addView(Ui.text(this, title, 15f, Ui.INK, true));
        TextView sub = Ui.text(this, subtitle, 12.2f, Ui.INK_MUTED, false);
        sub.setLineSpacing(0f, 1.25f);
        texts.addView(sub, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 3, 0, 0));
        card.addView(texts, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 12, 0, 8, 0));

        ImageView chev = Ui.iconView(this, Ui.IC_CHEV_RIGHT, Ui.INK_FAINT, 18);
        card.addView(chev);

        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Ui.tapHaptic(v);
                onClick.run();
            }
        });
        return card;
    }

    private LinearLayout stepRow(String num, String title, String desc) {
        LinearLayout r = Ui.row(this);
        r.setGravity(Gravity.TOP);
        LinearLayout badge = Ui.row(this);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(Ui.circle(Ui.PRIMARY_SOFT, Ui.PRIMARY_BORDER, Ui.dpF(this, 1)));
        badge.addView(Ui.text(this, num, 11.5f, Ui.PRIMARY, true));
        r.addView(badge, Ui.lpM(this, Ui.dp(this, 24), Ui.dp(this, 24), 0, 1, 10, 0));

        LinearLayout col = Ui.col(this);
        col.addView(Ui.text(this, title, 13.5f, Ui.INK, true));
        TextView sub = Ui.text(this, desc, 12f, Ui.INK_MUTED, false);
        sub.setLineSpacing(0f, 1.22f);
        col.addView(sub, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 2, 0, 0));
        r.addView(col, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return r;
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
        LinearLayout back = Ui.iconButton(this, Ui.IC_BACK, Ui.INK, Ui.SURFACE_SOFT, Ui.BORDER, Ui.RIPPLE_DARK, 36, 18, "返回主页", new Runnable() {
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

        TextView tip = Ui.text(this, "先点悬浮球「读屏」保存首题首选项，再切换顺序点「样例核对」。", 11.8f, Ui.INK_MUTED, false);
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
