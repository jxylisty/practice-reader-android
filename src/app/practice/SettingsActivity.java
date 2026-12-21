package app.practice;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import java.io.IOException;
import java.net.URL;

public class SettingsActivity extends Activity {
    static final String EXTRA_TAB = "tab";
    static final String TAB_API = "api";
    static final String TAB_OVERLAY = "overlay";

    private final Handler ui = new Handler(Looper.getMainLooper());
    private String activeTab = TAB_API;
    private LinearLayout topBadgeSlot;
    private LinearLayout tabApiBtn, tabOverlayBtn;
    private TextView tabApiText, tabOverlayText;
    private ImageView tabApiIcon, tabOverlayIcon;
    private LinearLayout apiPane, overlayPane;

    // API tab state
    private EditText baseInput, modelInput, keyInput, ocrInput;
    private Switch saveKeySwitch, httpOkSwitch, streamSwitch, conciseSwitch;
    private LinearLayout apiStatusCard;
    private ImageView apiStatusIcon;
    private TextView apiStatusTitle, apiStatusSub;
    private LinearLayout probeCard;
    private ProgressBar probeSpinner;
    private TextView probeTitle, probeBody;
    private boolean keyVisible;
    private boolean testing;
    private int probeGen;

    // Overlay tab state
    private boolean ovRight;
    private int ovBubbleDp;
    private boolean ovIdleDim;
    private int ovDimPercent;
    private boolean ovLongPress;
    private boolean ovToastPill;
    private int ovStepPct;
    private int ovMaxShots;
    private LinearLayout stepSafeBtn, stepBalBtn;
    private LinearLayout max6Btn, max10Btn, max14Btn;
    private FrameLayout previewBubbleBox;
    private View previewBubbleBody;
    private TextView previewCaption;
    private TextView dimValuePill;
    private SeekBar dimSeek;
    private LinearLayout sideLeftBtn, sideRightBtn;
    private LinearLayout sizeSmallBtn, sizeStdBtn, sizeLargeBtn;
    private TextView ovFeedback;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String req = getIntent() == null ? null : getIntent().getStringExtra(EXTRA_TAB);
        if (TAB_OVERLAY.equals(req)) {
            activeTab = TAB_OVERLAY;
        }
        loadOverlayDraft();
        buildUi();
        switchTab(activeTab);
    }

    private void loadOverlayDraft() {
        ovRight = SettingsStore.dockRight(this);
        ovBubbleDp = SettingsStore.bubbleDp(this);
        ovIdleDim = SettingsStore.idleDim(this);
        ovDimPercent = SettingsStore.dimAlphaPercent(this);
        ovLongPress = SettingsStore.longPressScan(this);
        ovToastPill = SettingsStore.toastPillEnabled(this);
        ovStepPct = SettingsStore.scrollStepPercent(this);
        ovMaxShots = SettingsStore.maxShots(this);
    }

    private void buildUi() {
        LinearLayout root = Ui.col(this);
        root.setBackgroundColor(Ui.BG);

        // Seamless white sticky top bar
        LinearLayout headerWrap = Ui.col(this);
        headerWrap.setBackgroundColor(Ui.SURFACE);
        headerWrap.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 12));
        Ui.applySystemBarsSplit(this, headerWrap, root);

        LinearLayout nav = Ui.row(this);
        nav.addView(Ui.iconButton(this, Ui.IC_BACK, Ui.INK, Ui.SURFACE_SOFT, Ui.BORDER, Ui.RIPPLE_DARK, 36, 18, "返回", new Runnable() {
            @Override public void run() { finish(); }
        }));
        nav.addView(Ui.text(this, "设置", 18f, Ui.INK, true), Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 10, 0, 8, 0));
        topBadgeSlot = Ui.row(this);
        nav.addView(topBadgeSlot);
        headerWrap.addView(nav);

        // Segmented tab bar
        LinearLayout segBar = Ui.row(this);
        segBar.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
        segBar.setBackground(Ui.roundRect(Ui.SURFACE_MUTED, Ui.dpF(this, 12), Ui.BORDER, Ui.dpF(this, 1)));

        tabApiBtn = buildSegTab(Ui.IC_KEY, "API 与模型", new Runnable() {
            @Override public void run() { switchTab(TAB_API); }
        });
        tabApiIcon = (ImageView) tabApiBtn.getChildAt(0);
        tabApiText = (TextView) tabApiBtn.getChildAt(1);
        segBar.addView(tabApiBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 2, 0));

        tabOverlayBtn = buildSegTab(Ui.IC_SETTINGS, "悬浮窗设置", new Runnable() {
            @Override public void run() { switchTab(TAB_OVERLAY); }
        });
        tabOverlayIcon = (ImageView) tabOverlayBtn.getChildAt(0);
        tabOverlayText = (TextView) tabOverlayBtn.getChildAt(1);
        segBar.addView(tabOverlayBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 2, 0, 0, 0));

        headerWrap.addView(segBar, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 12, 0, 0));
        root.addView(headerWrap, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(Ui.divider(this, Ui.BORDER));

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout content = Ui.col(this);
        content.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 28));

        apiPane = buildApiPane();
        overlayPane = buildOverlayPane();
        content.addView(apiPane);
        content.addView(overlayPane);

        sc.addView(content, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sc, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        refreshTopAndApiSummary();
    }

    private LinearLayout buildSegTab(int icon, String label, final Runnable onClick) {
        LinearLayout t = Ui.row(this);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 10), Ui.dp(this, 9), Ui.dp(this, 10), Ui.dp(this, 9));
        t.setClickable(true);
        t.setFocusable(true);
        t.addView(Ui.iconView(this, icon, Ui.INK_SECONDARY, 15), Ui.lpM(this, Ui.dp(this, 15), Ui.dp(this, 15), 0, 0, 6, 0));
        t.addView(Ui.text(this, label, 13f, Ui.INK_SECONDARY, true));
        t.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Ui.tapHaptic(v);
                onClick.run();
            }
        });
        return t;
    }

    private void switchTab(String tab) {
        activeTab = tab;
        boolean api = TAB_API.equals(tab);
        apiPane.setVisibility(api ? View.VISIBLE : View.GONE);
        overlayPane.setVisibility(api ? View.GONE : View.VISIBLE);

        tabApiBtn.setBackground(api ? Ui.roundRect(Ui.SURFACE, Ui.dpF(this, 9), Ui.BORDER, Ui.dpF(this, 0.75f)) : null);
        Ui.shadow(tabApiBtn, api ? 1f : 0f, 0x1418181B);
        tabApiIcon.setImageDrawable(new Ui.IconDrawable(Ui.IC_KEY, api ? Ui.PRIMARY : Ui.INK_MUTED, Ui.dpF(this, 1.9f)));
        tabApiText.setTextColor(api ? Ui.INK : Ui.INK_MUTED);

        tabOverlayBtn.setBackground(!api ? Ui.roundRect(Ui.SURFACE, Ui.dpF(this, 9), Ui.BORDER, Ui.dpF(this, 0.75f)) : null);
        Ui.shadow(tabOverlayBtn, !api ? 1f : 0f, 0x1418181B);
        tabOverlayIcon.setImageDrawable(new Ui.IconDrawable(Ui.IC_SETTINGS, !api ? Ui.PRIMARY : Ui.INK_MUTED, Ui.dpF(this, 1.9f)));
        tabOverlayText.setTextColor(!api ? Ui.INK : Ui.INK_MUTED);

        if (!api) {
            refreshOverlayPreview();
        }
    }

    private void refreshTopAndApiSummary() {
        boolean apiOk = SettingsStore.isApiConfigured(this);
        boolean hasKey = SettingsStore.hasKey(this);

        topBadgeSlot.removeAllViews();
        if (apiOk) {
            topBadgeSlot.addView(Ui.pill(this, "API 已配置", Ui.SUCCESS_BG, Ui.SUCCESS, Ui.SUCCESS_BORDER, true, Ui.SUCCESS));
        } else {
            topBadgeSlot.addView(Ui.pill(this, "待配置", Ui.WARNING_BG, Ui.WARNING, Ui.WARNING_BORDER, true, Ui.WARNING_ICON));
        }

        if (apiStatusCard == null) return;
        apiStatusCard.setBackground(Ui.roundRect(
                apiOk ? Ui.SUCCESS_BG : Ui.PRIMARY_SOFT,
                Ui.dpF(this, 14),
                apiOk ? Ui.SUCCESS_BORDER : Ui.PRIMARY_BORDER,
                Ui.dpF(this, 1)
        ));
        apiStatusIcon.setImageDrawable(new Ui.IconDrawable(
                apiOk ? Ui.IC_CHECK : Ui.IC_KEY,
                apiOk ? Ui.SUCCESS : Ui.PRIMARY,
                Ui.dpF(this, 1.9f)
        ));
        if (apiOk) {
            apiStatusTitle.setText("已保存网关设置");
            apiStatusTitle.setTextColor(Ui.SUCCESS);
            String host = SettingsStore.base(this).replaceFirst("^https?://", "");
            apiStatusSub.setText(host + " · " + SettingsStore.model(this) + (hasKey ? " · 已填密钥" : " · 无密钥"));
        } else {
            apiStatusTitle.setText("尚未配置 API 网关");
            apiStatusTitle.setTextColor(Ui.PRIMARY);
            apiStatusSub.setText("填地址后可直接获取模型。读题与本机识别无需网关。");
        }
    }

    private LinearLayout buildApiPane() {
        LinearLayout pane = Ui.col(this);

        // Live API status summary banner
        apiStatusCard = Ui.row(this);
        apiStatusCard.setPadding(Ui.dp(this, 13), Ui.dp(this, 12), Ui.dp(this, 13), Ui.dp(this, 12));
        apiStatusIcon = Ui.iconView(this, Ui.IC_KEY, Ui.PRIMARY, 18);
        apiStatusCard.addView(apiStatusIcon, Ui.lpM(this, Ui.dp(this, 18), Ui.dp(this, 18), 0, 0, 10, 0));
        LinearLayout stMeta = Ui.col(this);
        apiStatusTitle = Ui.text(this, "", 13.5f, Ui.PRIMARY, true);
        apiStatusSub = Ui.text(this, "", 11.8f, Ui.INK_SECONDARY, false);
        apiStatusSub.setLineSpacing(0f, 1.25f);
        stMeta.addView(apiStatusTitle);
        stMeta.addView(apiStatusSub, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 2, 0, 0));
        apiStatusCard.addView(stMeta, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        pane.addView(apiStatusCard, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        // Form Card
        LinearLayout form = Ui.card(this, Ui.SURFACE, 16, Ui.BORDER, 15, 14);
        Ui.shadow(form, 1f, 0x0F18181B);

        form.addView(Ui.text(this, "网关地址（Base URL）", 12.5f, Ui.INK, true), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 2, 0, 0, 5));
        baseInput = Ui.inputField(this, "https://你的网关地址/v1", SettingsStore.base(this), 1, 1, false);
        form.addView(baseInput, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 4));
        form.addView(Ui.text(this, "带密钥的连接请使用 HTTPS。只有点发送才会上传题目。", 11f, Ui.INK_FAINT, false), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 2, 0, 0, 12));

        form.addView(Ui.text(this, "模型 ID", 12.5f, Ui.INK, true), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 2, 0, 0, 5));
        modelInput = Ui.inputField(this, "手填，或从网关获取", SettingsStore.model(this), 1, 1, false);
        form.addView(modelInput, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 6));
        final LinearLayout[] listRef = {null};
        listRef[0] = Ui.tonalButton(this,"从网关取模型",Ui.IC_ZAP,Ui.SURFACE,Ui.PRIMARY,Ui.PRIMARY_BORDER,
                () -> loadGatewayModels(listRef[0]));
        form.addView(listRef[0],Ui.lpM(this,ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,12));

        // API Key row with Eye toggle + Clear pill
        LinearLayout keyHead = Ui.row(this);
        keyHead.addView(Ui.text(this, "API 密钥（可选）", 12.5f, Ui.INK, true), Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout clearKeyBtn = Ui.row(this);
        clearKeyBtn.setPadding(Ui.dp(this, 8), Ui.dp(this, 4), Ui.dp(this, 8), Ui.dp(this, 4));
        clearKeyBtn.setBackground(Ui.rippleRound(Ui.SURFACE_MUTED, Ui.RIPPLE_DARK, Ui.dpF(this, 8), Ui.BORDER, Ui.dpF(this, 0.75f)));
        clearKeyBtn.setClickable(true);
        clearKeyBtn.addView(Ui.iconView(this, Ui.IC_TRASH, Ui.INK_MUTED, 12), Ui.lpM(this, Ui.dp(this, 12), Ui.dp(this, 12), 0, 0, 3, 0));
        clearKeyBtn.addView(Ui.text(this, "清空", 11f, Ui.INK_SECONDARY, true));
        clearKeyBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Ui.tapHaptic(v);
                keyInput.setText("");
            }
        });
        keyHead.addView(clearKeyBtn);
        form.addView(keyHead, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 2, 0, 0, 5));

        LinearLayout keyRow = Ui.row(this);
        keyInput = Ui.inputField(this, "留空则匿名请求（如 sk-...）", SettingsStore.effectiveKey(this), 1, 1, true);
        keyRow.addView(keyInput, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 8, 0));

        final LinearLayout eyeBtn = Ui.iconButton(this, Ui.IC_EYE, Ui.INK_SECONDARY, Ui.SURFACE_SOFT, Ui.BORDER, Ui.RIPPLE_DARK, 40, 18, "显示或隐藏密钥", null);
        eyeBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Ui.tapHaptic(v);
                keyVisible = !keyVisible;
                int sel = keyInput.getSelectionEnd();
                keyInput.setInputType(keyVisible
                        ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
                        : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD));
                keyInput.setSelection(Math.max(0, Math.min(sel, keyInput.getText().length())));
                ImageView iv = (ImageView) eyeBtn.getChildAt(0);
                iv.setImageDrawable(new Ui.IconDrawable(keyVisible ? Ui.IC_EYE_OFF : Ui.IC_EYE, keyVisible ? Ui.PRIMARY : Ui.INK_SECONDARY, Ui.dpF(SettingsActivity.this, 1.9f)));
            }
        });
        keyRow.addView(eyeBtn);
        form.addView(keyRow, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        form.addView(Ui.divider(this, Ui.SURFACE_MUTED), Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.75f)), 0, 0, 0, 10));

        LinearLayout advancedPanel=Ui.col(this);
        advancedPanel.setVisibility(View.GONE);
        form.addView(Ui.tonalButton(this,"高级连接选项",Ui.IC_SETTINGS,Ui.SURFACE_SOFT,Ui.INK_SECONDARY,Ui.BORDER,
                () -> advancedPanel.setVisibility(advancedPanel.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE)),
                Ui.lpM(this,ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,7));
        saveKeySwitch = Ui.styledSwitch(this, SettingsStore.saveKeyEnabled(this));
        advancedPanel.addView(switchRow("记住密钥到本机", "存在应用私有存储（已禁备份）；关闭时仅本次会话有效", saveKeySwitch),
                Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        httpOkSwitch = Ui.styledSwitch(this, SettingsStore.httpConfirmed(this));
        advancedPanel.addView(switchRow("允许局域网 HTTP 明文发送", "仅限 10.x / 192.168.x / 172.16–31.x 私有网段（明文请求不带密钥）", httpOkSwitch),
                Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        advancedPanel.addView(Ui.divider(this, Ui.SURFACE_MUTED), Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.75f)), 0, 0, 0, 10));

        streamSwitch = Ui.styledSwitch(this, SettingsStore.streamMode(this));
        advancedPanel.addView(switchRow("流式输出（SSE）", "边生成边显示，显著缩短首字等待时间", streamSwitch),
                Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        conciseSwitch = Ui.styledSwitch(this, SettingsStore.conciseMode(this));
        advancedPanel.addView(switchRow("极简解析模式", "精简输出长度并适度压缩截图尺寸，速度更快", conciseSwitch),
                Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        advancedPanel.addView(Ui.divider(this, Ui.SURFACE_MUTED), Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.75f)), 0, 0, 0, 10));

        LinearLayout ocrHead = Ui.row(this);
        ocrHead.addView(Ui.text(this, "独立 OCR 接口（可选）", 12.5f, Ui.INK, true), Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ocrHead.addView(Ui.pill(this, "RapidOCR 兼容", Ui.PRIMARY_SOFT, Ui.PRIMARY, Ui.PRIMARY_BORDER, false, 0));
        advancedPanel.addView(ocrHead, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 2, 0, 0, 5));

        ocrInput = Ui.inputField(this, "选填 · 优先用设备端 OCR", SettingsStore.ocrUrl(this), 1, 1, false);
        advancedPanel.addView(ocrInput, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 4));
        advancedPanel.addView(Ui.text(this, "配置后可在截屏预览点「OCR 转文字」，先提纯文字再发文本模型；可运行仓库内 tools/ocr_server.py。", 11f, Ui.INK_FAINT, false));

        form.addView(advancedPanel);
        pane.addView(form, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        // Action Buttons Row
        LinearLayout actions = Ui.row(this);
        final LinearLayout[] testRef = {null};
        testRef[0] = Ui.tonalButton(this, "测试连接", Ui.IC_ZAP, Ui.SURFACE, Ui.PRIMARY, Ui.PRIMARY_BORDER, new Runnable() {
            @Override public void run() { runConnectionTest(testRef[0]); }
        });
        actions.addView(testRef[0], Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 5, 0));

        LinearLayout saveBtn = Ui.primaryButton(this, "保存网关", Ui.IC_CHECK, new Runnable() {
            @Override public void run() { saveApiSettings(); }
        });
        actions.addView(saveBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f, 5, 0, 0, 0));
        pane.addView(actions, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        // Test / Save Feedback Banner
        probeCard = Ui.card(this, Ui.SURFACE_SOFT, 14, Ui.BORDER, 13, 11);
        probeCard.setVisibility(View.GONE);
        LinearLayout pHead = Ui.row(this);
        probeSpinner = new ProgressBar(this, null, android.R.attr.progressBarStyleSmall);
        probeSpinner.setIndeterminate(true);
        probeSpinner.setVisibility(View.GONE);
        pHead.addView(probeSpinner, Ui.lpM(this, Ui.dp(this, 15), Ui.dp(this, 15), 0, 0, 7, 0));
        probeTitle = Ui.text(this, "", 12.8f, Ui.INK, true);
        pHead.addView(probeTitle);
        probeCard.addView(pHead, Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 4));
        probeBody = Ui.text(this, "", 12.2f, Ui.INK_SECONDARY, false);
        probeBody.setLineSpacing(0f, 1.32f);
        probeBody.setTextIsSelectable(true);
        probeCard.addView(probeBody);
        pane.addView(probeCard, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        // Reset Credentials Action
        LinearLayout resetCard = Ui.actionButton(this, "重置网关地址与密钥", Ui.IC_TRASH, Ui.DANGER_BG, Ui.DANGER, Ui.DANGER_BORDER, Ui.RIPPLE_DARK, 42, new Runnable() {
            @Override public void run() {
                new AlertDialog.Builder(SettingsActivity.this)
                        .setTitle("重置 API 配置")
                        .setMessage("将清空已保存的网关地址、模型 ID、密钥及 HTTP 明文确认状态。")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("确认重置", new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                SettingsStore.clearApi(SettingsActivity.this);
                                baseInput.setText("");
                                modelInput.setText("");
                                keyInput.setText("");
                                ocrInput.setText("");
                                saveKeySwitch.setChecked(false);
                                httpOkSwitch.setChecked(false);
                                streamSwitch.setChecked(true);
                                conciseSwitch.setChecked(true);
                                refreshTopAndApiSummary();
                                showProbe(Ui.SURFACE_SOFT, Ui.BORDER, Ui.INK_SECONDARY, "已重置", "已清除所有保存的网关地址与密钥。", false);
                            }
                        })
                        .show();
            }
        });
        pane.addView(resetCard, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return pane;
    }

    private URL validateInputs(String address, String model, String secret, boolean httpOk) {
        if (model.isEmpty()) {
            showProbe(Ui.WARNING_BG, Ui.WARNING_BORDER, Ui.WARNING, "需要补充模型 ID", "请输入模型 ID（如 workbuddy/deepseek-v4.1-flash）。", false);
            return null;
        }
        try {
            URL u = Core.url(address, secret);
            if ("http".equals(u.getProtocol()) && !httpOk) {
                showProbe(Ui.WARNING_BG, Ui.WARNING_BORDER, Ui.WARNING, "需确认局域网 HTTP", "使用 http:// 私有网段地址时，请先开启「允许局域网 HTTP 明文发送」。", false);
                return null;
            }
            return u;
        } catch (Exception e) {
            showProbe(Ui.WARNING_BG, Ui.WARNING_BORDER, Ui.WARNING, "地址校验未通过", "仅支持有效 HTTPS 地址，或私有局域网 IP（10.x / 192.168.x / 172.16–31.x）的 HTTP 地址；不支持 127.0.0.1。", false);
            return null;
        }
    }

    private void saveApiSettings() {
        String address = baseInput.getText().toString().trim();
        String model = modelInput.getText().toString().trim();
        String secret = keyInput.getText().toString().trim();
        String ocr = ocrInput.getText().toString().trim();
        boolean persist = saveKeySwitch.isChecked();
        boolean httpOk = httpOkSwitch.isChecked();
        boolean stream = streamSwitch.isChecked();
        boolean concise = conciseSwitch.isChecked();
        URL u = validateInputs(address, model, secret, httpOk);
        if (u == null) return;
        if (!ocr.isEmpty()) {
            try {
                URL ou = Core.ocrUrl(ocr);
                if ("http".equals(ou.getProtocol()) && !httpOk) {
                    showProbe(Ui.WARNING_BG, Ui.WARNING_BORDER, Ui.WARNING, "需确认局域网 HTTP", "OCR 接口使用 http:// 时，请先开启「允许局域网 HTTP 明文发送」。", false);
                    return;
                }
            } catch (Exception e) {
                showProbe(Ui.WARNING_BG, Ui.WARNING_BORDER, Ui.WARNING, "OCR 地址无效", "OCR 地址仅支持 HTTPS 或私有局域网 IP（10.x / 192.168.x / 172.16–31.x）的 HTTP。", false);
                return;
            }
        }

        SettingsStore.saveApi(this, address, model, secret, persist, httpOk, stream, concise, ocr);
        refreshTopAndApiSummary();
        String note = "已保存 " + u.getHost() + (u.getPort() > 0 ? ":" + u.getPort() : "") + " · " + model
                + (secret.isEmpty() ? "（无密钥）" : (persist ? "（密钥已存本机私有存储）" : "（密钥仅本次会话有效）"))
                + (stream ? " · 流式" : "") + (ocr.isEmpty() ? "" : " · 已启用 OCR");
        showProbe(Ui.SUCCESS_BG, Ui.SUCCESS_BORDER, Ui.SUCCESS, "保存成功", note, false);
    }

    private void loadGatewayModels(LinearLayout button) {
        if (testing) return;
        final String address=baseInput.getText().toString().trim();
        final String key=keyInput.getText().toString().trim();
        final java.net.URL request;
        try{
            request=Core.modelsUrl(address,key);
            if("http".equals(request.getProtocol())&&!httpOkSwitch.isChecked()){
                showProbe(Ui.WARNING_BG,Ui.WARNING_BORDER,Ui.WARNING,"需要确认 HTTP",
                        "在高级连接选项中确认局域网 HTTP，或改用 HTTPS。",false);
                return;
            }
        }catch(Exception e){
            showProbe(Ui.WARNING_BG,Ui.WARNING_BORDER,Ui.WARNING,"请检查网关地址",
                    "填入 HTTPS 网关地址；带密钥的连接不要使用局域网 HTTP。",false);
            return;
        }
        final int token=++probeGen;
        testing=true;
        Ui.setEnabledVisual(button,false);
        showProbe(Ui.PRIMARY_SOFT,Ui.PRIMARY_BORDER,Ui.PRIMARY,"正在读取模型列表","这一步不发送题目。",true);
        new Thread(() -> {
            final java.util.ArrayList<String> ids=new java.util.ArrayList<>();
            java.net.HttpURLConnection conn=null;
            int response=-1;
            try{
                conn=(java.net.HttpURLConnection)request.openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(6000);
                conn.setRequestMethod("GET");
                if(!key.isEmpty())conn.setRequestProperty("Authorization","Bearer "+key);
                response=conn.getResponseCode();
                if(response==200){
                    try(java.io.InputStream in=conn.getInputStream();java.io.ByteArrayOutputStream body=new java.io.ByteArrayOutputStream()){
                        byte[] b=new byte[8192];
                        int n;
                        while((n=in.read(b))!=-1){
                            if(body.size()+n>524288)throw new java.io.IOException("response limit");
                            body.write(b,0,n);
                        }
                        org.json.JSONArray data=new org.json.JSONObject(body.toString("UTF-8")).getJSONArray("data");
                        java.util.LinkedHashSet<String> seen=new java.util.LinkedHashSet<>();
                        for(int i=0;i<data.length()&&seen.size()<200;i++){
                            org.json.JSONObject item=data.optJSONObject(i);
                            if(item==null)continue;
                            String id=item.optString("id","").trim();
                            if(!id.isEmpty()&&id.length()<=120&&!id.matches(".*[\\p{Cntrl}].*"))seen.add(id);
                        }
                        ids.addAll(seen);java.util.Collections.sort(ids,String.CASE_INSENSITIVE_ORDER);
                    }
                }
            }catch(Exception ignored){ids.clear();}
            finally{if(conn!=null)conn.disconnect();}
            final int code=response;
            ui.post(() -> {
                if(token!=probeGen||isFinishing()||isDestroyed())return;
                testing=false; Ui.setEnabledVisual(button,true);
                if(!address.equals(baseInput.getText().toString().trim())||!key.equals(keyInput.getText().toString().trim())){
                    showProbe(Ui.SURFACE_SOFT,Ui.BORDER,Ui.INK_SECONDARY,"网关设置已变化","请用当前设置重新获取。",false);return;
                }
                if(ids.isEmpty()){
                    String detail=(code==401||code==403)?"网关拒绝授权，请检查密钥。":
                        code==404?"网关没有模型列表接口，可直接填写模型 ID。":
                        code==200?"当前网关未返回可用模型。":"请检查地址、网关是否运行、手机是否能访问。";
                    showProbe(Ui.WARNING_BG,Ui.WARNING_BORDER,Ui.WARNING,"模型列表未取得",detail,false);return;
                }
                showProbe(Ui.SUCCESS_BG,Ui.SUCCESS_BORDER,Ui.SUCCESS,"已取得模型列表","选一个模型，然后保存网关。",false);
                new AlertDialog.Builder(this).setTitle("选择模型").setItems(ids.toArray(new String[0]),
                        (dialog,index)->modelInput.setText(ids.get(index))).setNegativeButton("取消",null).show();
            });
        },"gateway-model-list").start();
    }

    private void runConnectionTest(final LinearLayout testBtn) {
        if (testing) return;
        String address = baseInput.getText().toString().trim();
        String model = modelInput.getText().toString().trim();
        String secret = keyInput.getText().toString().trim();
        boolean httpOk = httpOkSwitch.isChecked();
        final URL u = validateInputs(address, model, secret, httpOk);
        if (u == null) return;

        testing = true;
        final int token = ++probeGen;
        Ui.setEnabledVisual(testBtn, false);
        showProbe(Ui.PRIMARY_SOFT, Ui.PRIMARY_BORDER, Ui.PRIMARY, "正在测试连接…", "向 " + u.toString() + " 发送最小探测请求…", true);

        final String reqSecret = secret;
        final String reqModel = model;
        final long t0 = System.currentTimeMillis();
        new Thread(new Runnable() {
            @Override public void run() {
                boolean ok = false;
                String detail;
                try {
                    String reply = Reader.request(u, reqSecret, reqModel, "连接测试：请仅回复 OK");
                    long ms = System.currentTimeMillis() - t0;
                    String snippet = reply == null ? "" : reply.trim();
                    if (snippet.length() > 120) snippet = snippet.substring(0, 120) + "…";
                    detail = "耗时 " + ms + " ms\n模型返回：" + (snippet.isEmpty() ? "（空响应）" : snippet);
                    ok = true;
                } catch (IOException e) {
                    long ms = System.currentTimeMillis() - t0;
                    String em = e.getMessage();
                    detail = (em != null && em.matches("HTTP [0-9]{3}"))
                            ? ("网关返回 " + em + "（耗时 " + ms + " ms），请检查密钥与模型 ID。")
                            : ("连接失败（耗时 " + ms + " ms）：请确认手机与网关同网段、防火墙放行端口。");
                } catch (Exception e) {
                    detail = "网关返回格式异常，请确认接口兼容 OpenAI Chat Completions。";
                }
                final boolean success = ok;
                final String finalDetail = detail;
                ui.post(new Runnable() {
                    @Override public void run() {
                        if (token != probeGen) return;
                        testing = false;
                        Ui.setEnabledVisual(testBtn, true);
                        if (success) {
                            showProbe(Ui.SUCCESS_BG, Ui.SUCCESS_BORDER, Ui.SUCCESS, "连接成功", finalDetail, false);
                        } else {
                            showProbe(Ui.DANGER_BG, Ui.DANGER_BORDER, Ui.DANGER, "连接失败", finalDetail, false);
                        }
                    }
                });
            }
        }).start();
    }

    private void showProbe(int bg, int border, int titleColor, String title, String body, boolean spin) {
        probeCard.setVisibility(View.VISIBLE);
        probeCard.setBackground(Ui.roundRect(bg, Ui.dpF(this, 14), border, Ui.dpF(this, 1)));
        probeSpinner.setVisibility(spin ? View.VISIBLE : View.GONE);
        probeTitle.setText(title);
        probeTitle.setTextColor(titleColor);
        probeBody.setText(body);
    }

    private LinearLayout buildOverlayPane() {
        LinearLayout pane = Ui.col(this);

        // Live Mini Bubble Preview Stage
        LinearLayout stage = Ui.card(this, Ui.PRIMARY_SOFT, 16, Ui.PRIMARY_BORDER, 14, 13);
        LinearLayout stageHead = Ui.row(this);
        stageHead.addView(Ui.text(this, "实时预览", 12.5f, Ui.PRIMARY, true), Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        previewCaption = Ui.text(this, "", 11f, Ui.INK_SECONDARY, true);
        stageHead.addView(previewCaption);
        stage.addView(stageHead, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        FrameLayout track = new FrameLayout(this);
        track.setBackground(Ui.roundRect(Ui.SURFACE, Ui.dpF(this, 14), Ui.BORDER, Ui.dpF(this, 1)));
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 86));
        track.setPadding(Ui.dp(this, 14), Ui.dp(this, 8), Ui.dp(this, 14), Ui.dp(this, 8));

        // Decorative mock lines representing reading content
        LinearLayout mockLines = Ui.col(this);
        mockLines.setGravity(Gravity.CENTER_VERTICAL);
        View l1 = new View(this);
        l1.setBackground(Ui.roundRect(Ui.SURFACE_MUTED, Ui.dpF(this, 4), 0, 0));
        mockLines.addView(l1, Ui.lpM(this, Ui.dp(this, 140), Ui.dp(this, 8), 0, 0, 0, 8));
        View l2 = new View(this);
        l2.setBackground(Ui.roundRect(Ui.SURFACE_MUTED, Ui.dpF(this, 4), 0, 0));
        mockLines.addView(l2, Ui.lpM(this, Ui.dp(this, 185), Ui.dp(this, 8), 0, 0, 0, 8));
        View l3 = new View(this);
        l3.setBackground(Ui.roundRect(Ui.SURFACE_MUTED, Ui.dpF(this, 4), 0, 0));
        mockLines.addView(l3, Ui.lp(Ui.dp(this, 110), Ui.dp(this, 8)));
        track.addView(mockLines, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        // Mini obsidian bubble replica
        previewBubbleBox = new FrameLayout(this);
        FrameLayout bBody = new FrameLayout(this);
        bBody.setBackground(Ui.circle(Ui.FLOAT_BG, Ui.FLOAT_BORDER, Ui.dpF(this, 1)));
        Ui.shadow(bBody, 5f, 0x55000000);
        bBody.addView(Ui.iconView(this, Ui.IC_BRAND, Ui.FLOAT_INK, 20), new FrameLayout.LayoutParams(Ui.dp(this, 20), Ui.dp(this, 20), Gravity.CENTER));
        previewBubbleBody = bBody;
        previewBubbleBox.addView(bBody, new FrameLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48), Gravity.CENTER));
        View dot = new View(this);
        dot.setBackground(Ui.circle(Ui.PRIMARY_LIGHT, Ui.INK, Ui.dpF(this, 1.5f)));
        FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(Ui.dp(this, 10), Ui.dp(this, 10), Gravity.TOP | Gravity.END);
        dLp.setMargins(0, Ui.dp(this, 2), Ui.dp(this, 2), 0);
        previewBubbleBox.addView(dot, dLp);
        track.addView(previewBubbleBox, new FrameLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 56), Gravity.CENTER_VERTICAL | Gravity.END));

        stage.addView(track, trackLp);
        pane.addView(stage, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        // Appearance & Position Card
        LinearLayout lookCard = Ui.card(this, Ui.SURFACE, 16, Ui.BORDER, 15, 14);
        Ui.shadow(lookCard, 1f, 0x0F18181B);
        lookCard.addView(Ui.text(this, "外观与停靠", 13.5f, Ui.INK, true), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        lookCard.addView(Ui.text(this, "默认停靠边", 12f, Ui.INK_MUTED, true), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 6));
        LinearLayout sideRow = Ui.row(this);
        sideLeftBtn = choiceChip("左侧", new Runnable() {
            @Override public void run() { ovRight = false; refreshOverlayPreview(); }
        });
        sideRightBtn = choiceChip("右侧", new Runnable() {
            @Override public void run() { ovRight = true; refreshOverlayPreview(); }
        });
        sideRow.addView(sideLeftBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 4, 0));
        sideRow.addView(sideRightBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 4, 0, 0, 0));
        lookCard.addView(sideRow, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        lookCard.addView(Ui.text(this, "悬浮球尺寸", 12f, Ui.INK_MUTED, true), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 6));
        LinearLayout sizeRow = Ui.row(this);
        sizeSmallBtn = choiceChip("小 42dp", new Runnable() {
            @Override public void run() { ovBubbleDp = 42; refreshOverlayPreview(); }
        });
        sizeStdBtn = choiceChip("标准 48dp", new Runnable() {
            @Override public void run() { ovBubbleDp = 48; refreshOverlayPreview(); }
        });
        sizeLargeBtn = choiceChip("大 54dp", new Runnable() {
            @Override public void run() { ovBubbleDp = 54; refreshOverlayPreview(); }
        });
        sizeRow.addView(sizeSmallBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 3, 0));
        sizeRow.addView(sizeStdBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 3, 0, 3, 0));
        sizeRow.addView(sizeLargeBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 3, 0, 0, 0));
        lookCard.addView(sizeRow, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 14));

        lookCard.addView(Ui.divider(this, Ui.SURFACE_MUTED), Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.75f)), 0, 0, 0, 10));

        final Switch dimSwitch = Ui.styledSwitch(this, ovIdleDim);
        lookCard.addView(switchRow("闲置自动变淡", "无操作 3.5 秒后降低悬浮球不透明度，减少遮挡", dimSwitch),
                Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        LinearLayout dimHead = Ui.row(this);
        dimHead.addView(Ui.text(this, "闲置透明度", 12f, Ui.INK_MUTED, true), Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        dimValuePill = Ui.text(this, ovDimPercent + "%", 11.5f, Ui.PRIMARY, true);
        dimHead.addView(dimValuePill);
        lookCard.addView(dimHead, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 4));

        dimSeek = new SeekBar(this);
        dimSeek.setMax(50); // maps 40..90
        dimSeek.setProgress(ovDimPercent - 40);
        dimSeek.setProgressTintList(ColorStateList.valueOf(Ui.PRIMARY));
        dimSeek.setThumbTintList(ColorStateList.valueOf(Ui.PRIMARY));
        dimSeek.setEnabled(ovIdleDim);
        dimSeek.setAlpha(ovIdleDim ? 1f : 0.4f);
        dimSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                ovDimPercent = 40 + progress;
                refreshOverlayPreview();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        lookCard.addView(dimSeek, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dimSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                ovIdleDim = checked;
                dimSeek.setEnabled(checked);
                dimSeek.setAlpha(checked ? 1f : 0.4f);
                refreshOverlayPreview();
            }
        });
        pane.addView(lookCard, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        // Interaction Card
        LinearLayout interCard = Ui.card(this, Ui.SURFACE, 16, Ui.BORDER, 15, 14);
        Ui.shadow(interCard, 1f, 0x0F18181B);
        interCard.addView(Ui.text(this, "交互与提示", 13.5f, Ui.INK, true), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        Switch lpSwitch = Ui.styledSwitch(this, ovLongPress);
        lpSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean checked) { ovLongPress = checked; }
        });
        interCard.addView(switchRow("长按悬浮球快速读屏", "长按直接触发单页读屏，无需展开操作坞", lpSwitch),
                Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        Switch toastSwitch = Ui.styledSwitch(this, ovToastPill);
        toastSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean checked) { ovToastPill = checked; }
        });
        interCard.addView(switchRow("悬浮胶囊提示", "用深色圆角胶囊替代系统默认灰底 Toast", toastSwitch),
                Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        interCard.addView(Ui.divider(this, Ui.SURFACE_MUTED), Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.75f)), 0, 0, 0, 10));

        interCard.addView(Ui.text(this, "多页截屏翻页步长（含终点停顿消惯性）", 12f, Ui.INK_MUTED, true), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 6));
        LinearLayout stepRow = Ui.row(this);
        stepSafeBtn = choiceChip("稳妥防漏 34%", new Runnable() {
            @Override public void run() { ovStepPct = 34; refreshOverlayPreview(); }
        });
        stepBalBtn = choiceChip("均衡 46%", new Runnable() {
            @Override public void run() { ovStepPct = 46; refreshOverlayPreview(); }
        });
        stepRow.addView(stepSafeBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 4, 0));
        stepRow.addView(stepBalBtn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 4, 0, 0, 0));
        interCard.addView(stepRow, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        interCard.addView(Ui.text(this, "多页截屏上限", 12f, Ui.INK_MUTED, true), Ui.lpM(this, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 6));
        LinearLayout maxRow = Ui.row(this);
        max6Btn = choiceChip("6 页", new Runnable() {
            @Override public void run() { ovMaxShots = 6; refreshOverlayPreview(); }
        });
        max10Btn = choiceChip("10 页", new Runnable() {
            @Override public void run() { ovMaxShots = 10; refreshOverlayPreview(); }
        });
        max14Btn = choiceChip("14 页", new Runnable() {
            @Override public void run() { ovMaxShots = 14; refreshOverlayPreview(); }
        });
        maxRow.addView(max6Btn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 3, 0));
        maxRow.addView(max10Btn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 3, 0, 3, 0));
        maxRow.addView(max14Btn, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 3, 0, 0, 0));
        interCard.addView(maxRow);
        pane.addView(interCard, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        // Save + Reset Row
        LinearLayout ovBtns = Ui.row(this);
        ovBtns.addView(Ui.tonalButton(this, "重置位置", Ui.IC_REFRESH, Ui.SURFACE, Ui.INK_SECONDARY, Ui.BORDER, new Runnable() {
            @Override public void run() {
                ovRight = true;
                SettingsStore.resetBubblePos(SettingsActivity.this);
                if (Reader.instance != null) Reader.instance.applyOverlaySettings(true);
                refreshOverlayPreview();
                ovFeedback.setVisibility(View.VISIBLE);
                ovFeedback.setText("已重置为右侧默认高度");
            }
        }), Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f, 0, 0, 5, 0));

        ovBtns.addView(Ui.primaryButton(this, "应用悬浮窗设置", Ui.IC_CHECK, new Runnable() {
            @Override public void run() {
                SettingsStore.saveOverlayPrefs(SettingsActivity.this, ovRight, ovBubbleDp, ovIdleDim, ovDimPercent, ovLongPress, ovToastPill, ovStepPct, ovMaxShots);
                boolean live = Reader.instance != null;
                if (live) Reader.instance.applyOverlaySettings(false);
                ovFeedback.setVisibility(View.VISIBLE);
                ovFeedback.setText(live ? "已保存并实时应用到当前悬浮窗" : "已保存，开启无障碍悬浮窗后自动生效");
            }
        }), Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f, 5, 0, 0, 0));
        pane.addView(ovBtns, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 8));

        ovFeedback = Ui.text(this, "", 12f, Ui.SUCCESS, true);
        ovFeedback.setGravity(Gravity.CENTER);
        ovFeedback.setVisibility(View.GONE);
        pane.addView(ovFeedback, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return pane;
    }

    private LinearLayout choiceChip(String label, final Runnable onClick) {
        LinearLayout c = Ui.row(this);
        c.setGravity(Gravity.CENTER);
        c.setPadding(Ui.dp(this, 10), Ui.dp(this, 9), Ui.dp(this, 10), Ui.dp(this, 9));
        c.setClickable(true);
        c.setFocusable(true);
        c.addView(Ui.text(this, label, 12.5f, Ui.INK_SECONDARY, true));
        c.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Ui.tapHaptic(v);
                onClick.run();
            }
        });
        return c;
    }

    private void styleChip(LinearLayout chip, boolean active) {
        chip.setBackground(Ui.roundRect(
                active ? Ui.PRIMARY_SOFT : Ui.SURFACE_SOFT,
                Ui.dpF(this, 10),
                active ? Ui.PRIMARY_BORDER : Ui.BORDER,
                Ui.dpF(this, active ? 1.25f : 1f)
        ));
        TextView tv = (TextView) chip.getChildAt(0);
        tv.setTextColor(active ? Ui.PRIMARY : Ui.INK_SECONDARY);
    }

    private void refreshOverlayPreview() {
        styleChip(sideLeftBtn, !ovRight);
        styleChip(sideRightBtn, ovRight);
        styleChip(sizeSmallBtn, ovBubbleDp == 42);
        styleChip(sizeStdBtn, ovBubbleDp == 48);
        styleChip(sizeLargeBtn, ovBubbleDp == 54);
        if (stepSafeBtn != null) {
            styleChip(stepSafeBtn, ovStepPct == 34);
            styleChip(stepBalBtn, ovStepPct == 46);
            styleChip(max6Btn, ovMaxShots == 6);
            styleChip(max10Btn, ovMaxShots == 10);
            styleChip(max14Btn, ovMaxShots == 14);
        }
        dimValuePill.setText(ovIdleDim ? (ovDimPercent + "%") : "常亮 100%");
        previewCaption.setText((ovRight ? "右侧" : "左侧") + " · " + ovBubbleDp + "dp");

        FrameLayout.LayoutParams wrapLp = (FrameLayout.LayoutParams) previewBubbleBox.getLayoutParams();
        wrapLp.width = Ui.dp(this, ovBubbleDp + 8);
        wrapLp.height = Ui.dp(this, ovBubbleDp + 8);
        wrapLp.gravity = Gravity.CENTER_VERTICAL | (ovRight ? Gravity.END : Gravity.START);
        previewBubbleBox.setLayoutParams(wrapLp);

        FrameLayout.LayoutParams bLp = (FrameLayout.LayoutParams) previewBubbleBody.getLayoutParams();
        bLp.width = Ui.dp(this, ovBubbleDp);
        bLp.height = Ui.dp(this, ovBubbleDp);
        previewBubbleBody.setLayoutParams(bLp);

        previewBubbleBox.setAlpha(ovIdleDim ? (ovDimPercent / 100f) : 1f);
    }

    private LinearLayout switchRow(String title, String desc, Switch sw) {
        LinearLayout row = Ui.row(this);
        LinearLayout meta = Ui.col(this);
        meta.addView(Ui.text(this, title, 13.2f, Ui.INK, true));
        TextView sub = Ui.text(this, desc, 11.2f, Ui.INK_MUTED, false);
        sub.setLineSpacing(0f, 1.24f);
        meta.addView(sub, Ui.lpM(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 2, 0, 0));
        row.addView(meta, Ui.lpWM(this, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 12, 0));
        row.addView(sw);
        return row;
    }

    @Override
    protected void onDestroy() {
        probeGen++;
        ui.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
