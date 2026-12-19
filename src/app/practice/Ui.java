package app.practice;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Design tokens, native drawable builders, and Lucide-inspired vector icons.
 * Palette follows open-source shadcn/ui Zinc + Indigo (MIT) & Material 3 tonal roles.
 * Zero external dependencies and zero R.* coupling so build.sh works unchanged.
 */
final class Ui {
    // Light surface & neutral scale (Zinc)
    static final int BG             = 0xFFF4F5F8;
    static final int SURFACE        = 0xFFFFFFFF;
    static final int SURFACE_SOFT   = 0xFFF8F9FC;
    static final int SURFACE_MUTED  = 0xFFF1F2F6;
    static final int BORDER         = 0xFFE4E4E7;
    static final int BORDER_STRONG  = 0xFFD4D4D8;
    static final int BORDER_FOCUS   = 0xFF6366F1;
    static final int INK            = 0xFF18181B;
    static final int INK_SECONDARY  = 0xFF52525B;
    static final int INK_MUTED      = 0xFF71717A;
    static final int INK_FAINT      = 0xFFA1A1AA;

    // Brand accent (Indigo)
    static final int PRIMARY        = 0xFF4F46E5;
    static final int PRIMARY_DARK   = 0xFF4338CA;
    static final int PRIMARY_SOFT   = 0xFFEEF2FF;
    static final int PRIMARY_BORDER = 0xFFC7D2FE;
    static final int PRIMARY_LIGHT  = 0xFF818CF8;

    // Semantic feedback
    static final int SUCCESS        = 0xFF059669;
    static final int SUCCESS_BG     = 0xFFECFDF5;
    static final int SUCCESS_BORDER = 0xFFA7F3D0;
    static final int SUCCESS_LIGHT  = 0xFF34D399;

    static final int WARNING        = 0xFFB45309;
    static final int WARNING_ICON   = 0xFFD97706;
    static final int WARNING_BG     = 0xFFFFFBEB;
    static final int WARNING_BORDER = 0xFFFDE68A;
    static final int WARNING_LIGHT  = 0xFFFBBF24;

    static final int DANGER         = 0xFFDC2626;
    static final int DANGER_BG      = 0xFFFEF2F2;
    static final int DANGER_BORDER  = 0xFFFECACA;
    static final int DANGER_LIGHT   = 0xFFF87171;

    // Floating overlay dark frosted glass scale (Obsidian Zinc)
    static final int FLOAT_BG       = 0xEC18181B;
    static final int FLOAT_PANEL    = 0xF218181B;
    static final int FLOAT_TILE     = 0xFF27272A;
    static final int FLOAT_TILE_ALT = 0xFF323236;
    static final int FLOAT_BORDER   = 0x38FFFFFF;
    static final int FLOAT_DIVIDER  = 0x1FFFFFFF;
    static final int FLOAT_INK      = 0xFFFAFAFA;
    static final int FLOAT_MUTED    = 0xFFA1A1AA;
    static final int FLOAT_RIPPLE   = 0x2EFFFFFF;

    // Ripple masks
    static final int RIPPLE_DARK    = 0x1818181B;
    static final int RIPPLE_PRIMARY = 0x264F46E5;
    static final int RIPPLE_WHITE   = 0x33FFFFFF;

    // Icon identifiers
    static final int IC_BRAND       = 1;
    static final int IC_SCAN        = 2;
    static final int IC_LAYERS      = 3;
    static final int IC_TARGET      = 4;
    static final int IC_PASTE       = 5;
    static final int IC_CLOSE       = 6;
    static final int IC_SETTINGS    = 7;
    static final int IC_BOOK        = 8;
    static final int IC_GLOBE       = 9;
    static final int IC_SHUFFLE     = 10;
    static final int IC_SEND        = 11;
    static final int IC_COPY        = 12;
    static final int IC_BACK        = 13;
    static final int IC_CHECK       = 14;
    static final int IC_SHIELD      = 15;
    static final int IC_HOME        = 16;
    static final int IC_POWER       = 17;
    static final int IC_TRASH       = 18;
    static final int IC_INFO        = 19;
    static final int IC_ALERT       = 20;
    static final int IC_CHEV_RIGHT  = 21;
    static final int IC_CHEV_DOWN   = 22;
    static final int IC_CHEV_UP     = 23;
    static final int IC_MINUS       = 24;
    static final int IC_KEY         = 25;
    static final int IC_EYE         = 26;
    static final int IC_EYE_OFF     = 27;
    static final int IC_ZAP         = 28;
    static final int IC_REFRESH     = 29;
    static final int IC_CAMERA      = 30;
    static final int IC_IMAGES      = 31;

    private static final Typeface TF_MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private static final Typeface TF_REGULAR = Typeface.create("sans-serif", Typeface.NORMAL);

    private Ui() {}

    static float dpF(Context c, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    static int dp(Context c, float v) {
        return Math.round(dpF(c, v));
    }

    static void applySystemBars(Activity a, final View root, final int baseLeftDp, final int baseTopDp, final int baseRightDp, final int baseBottomDp) {
        Window w = a.getWindow();
        if (w != null) {
            w.setStatusBarColor(BG);
            w.setNavigationBarColor(BG);
            View decor = w.getDecorView();
            int flags = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
        final int bl = dp(a, baseLeftDp);
        final int bt = dp(a, baseTopDp);
        final int br = dp(a, baseRightDp);
        final int bb = dp(a, baseBottomDp);
        root.setPadding(bl, bt, br, bb);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int l = 0, t = 0, r = 0, b = 0;
                if (Build.VERSION.SDK_INT >= 30) {
                    int[] ins = InsetsApi30.get(insets);
                    l = ins[0];
                    t = ins[1];
                    r = ins[2];
                    b = ins[3];
                } else {
                    l = insets.getSystemWindowInsetLeft();
                    t = insets.getSystemWindowInsetTop();
                    r = insets.getSystemWindowInsetRight();
                    b = insets.getSystemWindowInsetBottom();
                }
                v.setPadding(bl + l, bt + t, br + r, bb + b);
                return insets;
            }
        });
        root.requestApplyInsets();
    }

    static void applySystemBarsSplit(Activity a, final View topSurface, final View bottomRoot) {
        Window w = a.getWindow();
        if (w != null) {
            w.setStatusBarColor(SURFACE);
            w.setNavigationBarColor(BG);
            View decor = w.getDecorView();
            int flags = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
        final int tl = topSurface.getPaddingLeft();
        final int tt = topSurface.getPaddingTop();
        final int tr = topSurface.getPaddingRight();
        final int tb = topSurface.getPaddingBottom();
        final int bl = bottomRoot.getPaddingLeft();
        final int bt = bottomRoot.getPaddingTop();
        final int br = bottomRoot.getPaddingRight();
        final int bb = bottomRoot.getPaddingBottom();
        bottomRoot.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int l = 0, t = 0, r = 0, b = 0;
                if (Build.VERSION.SDK_INT >= 30) {
                    int[] ins = InsetsApi30.get(insets);
                    l = ins[0];
                    t = ins[1];
                    r = ins[2];
                    b = ins[3];
                } else {
                    l = insets.getSystemWindowInsetLeft();
                    t = insets.getSystemWindowInsetTop();
                    r = insets.getSystemWindowInsetRight();
                    b = insets.getSystemWindowInsetBottom();
                }
                topSurface.setPadding(tl + l, tt + t, tr + r, tb);
                v.setPadding(bl, bt, br, bb + b);
                return insets;
            }
        });
        bottomRoot.requestApplyInsets();
    }

    private static final class InsetsApi30 {
        static int[] get(WindowInsets insets) {
            android.graphics.Insets sys = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return new int[]{sys.left, sys.top, sys.right, sys.bottom};
        }
    }

    static GradientDrawable roundRect(int fill, float radiusPx, int strokeColor, float strokePx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        if (strokePx > 0 && strokeColor != 0) {
            d.setStroke(Math.max(1, Math.round(strokePx)), strokeColor);
        }
        return d;
    }

    static GradientDrawable circle(int fill, int strokeColor, float strokePx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(fill);
        if (strokePx > 0 && strokeColor != 0) {
            d.setStroke(Math.max(1, Math.round(strokePx)), strokeColor);
        }
        return d;
    }

    static Drawable rippleRound(int fill, int rippleColor, float radiusPx, int strokeColor, float strokePx) {
        GradientDrawable content = roundRect(fill, radiusPx, strokeColor, strokePx);
        GradientDrawable mask = roundRect(0xFFFFFFFF, radiusPx, 0, 0);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    static Drawable rippleCircle(int fill, int rippleColor, int strokeColor, float strokePx) {
        GradientDrawable content = circle(fill, strokeColor, strokePx);
        GradientDrawable mask = circle(0xFFFFFFFF, 0, 0);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    static Drawable focusInputBg(Context c, float radiusDp) {
        float r = dpF(c, radiusDp);
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_focused}, roundRect(SURFACE, r, BORDER_FOCUS, dpF(c, 1.5f)));
        s.addState(new int[]{}, roundRect(SURFACE_SOFT, r, BORDER, dpF(c, 1f)));
        return s;
    }

    static void shadow(View v, float elevationDp, int spotColor) {
        v.setElevation(dpF(v.getContext(), elevationDp));
        if (Build.VERSION.SDK_INT >= 28 && spotColor != 0) {
            v.setOutlineSpotShadowColor(spotColor);
            v.setOutlineAmbientShadowColor(spotColor);
        }
    }

    static void haptic(View v, int code) {
        try {
            v.performHapticFeedback(code);
        } catch (Throwable ignored) {}
    }

    static void tick(View v) {
        haptic(v, HapticFeedbackConstants.CLOCK_TICK);
    }

    static void tapHaptic(View v) {
        haptic(v, HapticFeedbackConstants.VIRTUAL_KEY);
    }

    static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    static LinearLayout.LayoutParams lpM(Context c, int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(c, l), dp(c, t), dp(c, r), dp(c, b));
        return p;
    }

    static LinearLayout.LayoutParams lpWM(Context c, int w, int h, float weight, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, weight);
        p.setMargins(dp(c, l), dp(c, t), dp(c, r), dp(c, b));
        return p;
    }

    static TextView text(Context c, String s, float sizeSp, int color, boolean medium) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        t.setTextColor(color);
        t.setTypeface(medium ? TF_MEDIUM : TF_REGULAR);
        t.setIncludeFontPadding(false);
        return t;
    }

    static CharSequence styledPrefix(String full, String prefix, int prefixColor) {
        SpannableString sp = new SpannableString(full);
        if (prefix != null && full.startsWith(prefix)) {
            sp.setSpan(new ForegroundColorSpan(prefixColor), 0, prefix.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sp.setSpan(new StyleSpan(Typeface.BOLD), 0, prefix.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return sp;
    }

    static LinearLayout pill(Context c, String label, int bg, int fg, int border, boolean showDot, int dotColor) {
        LinearLayout p = row(c);
        p.setPadding(dp(c, 9), dp(c, 4), dp(c, 9), dp(c, 4));
        p.setBackground(roundRect(bg, dpF(c, 999), border, border == 0 ? 0 : dpF(c, 1)));
        if (showDot) {
            View dot = new View(c);
            dot.setBackground(circle(dotColor, 0, 0));
            p.addView(dot, lpM(c, dp(c, 6), dp(c, 6), 0, 0, 6, 0));
        }
        TextView t = text(c, label, 11.5f, fg, true);
        p.addView(t);
        return p;
    }

    static ImageView iconView(Context c, int icon, int color, int sizeDp) {
        ImageView iv = new ImageView(c);
        iv.setImageDrawable(new IconDrawable(icon, color, dpF(c, 1.9f)));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp));
        iv.setLayoutParams(params);
        return iv;
    }

    static LinearLayout iconBadge(Context c, int icon, int iconColor, int bg, int border, int boxDp, int iconDp, float radiusDp) {
        LinearLayout box = row(c);
        box.setGravity(Gravity.CENTER);
        box.setBackground(roundRect(bg, dpF(c, radiusDp), border, border == 0 ? 0 : dpF(c, 1)));
        ImageView iv = iconView(c, icon, iconColor, iconDp);
        box.addView(iv);
        box.setLayoutParams(new LinearLayout.LayoutParams(dp(c, boxDp), dp(c, boxDp)));
        return box;
    }

    static LinearLayout actionButton(Context c, String label, int icon, int bg, int fg, int border, int ripple, int heightDp, final Runnable onClick) {
        LinearLayout btn = row(c);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(dp(c, heightDp));
        btn.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
        btn.setBackground(rippleRound(bg, ripple, dpF(c, 12), border, border == 0 ? 0 : dpF(c, 1)));
        btn.setClickable(true);
        btn.setFocusable(true);
        if (icon != 0) {
            ImageView iv = iconView(c, icon, fg, 17);
            btn.addView(iv, lpM(c, dp(c, 17), dp(c, 17), 0, 0, 7, 0));
        }
        TextView tv = text(c, label, 14f, fg, true);
        tv.setSingleLine(true);
        btn.addView(tv);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tapHaptic(v);
                if (onClick != null) onClick.run();
            }
        });
        return btn;
    }

    static LinearLayout primaryButton(Context c, String label, int icon, Runnable onClick) {
        LinearLayout b = actionButton(c, label, icon, PRIMARY, 0xFFFFFFFF, 0, RIPPLE_WHITE, 46, onClick);
        shadow(b, 2.5f, 0x444F46E5);
        return b;
    }

    static LinearLayout tonalButton(Context c, String label, int icon, int bg, int fg, int border, Runnable onClick) {
        return actionButton(c, label, icon, bg, fg, border, RIPPLE_PRIMARY, 42, onClick);
    }

    static LinearLayout iconButton(Context c, int icon, int iconColor, int bg, int border, int ripple, int sizeDp, int iconDp, String contentDesc, final Runnable onClick) {
        LinearLayout btn = row(c);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(rippleCircle(bg, ripple, border, border == 0 ? 0 : dpF(c, 1)));
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setContentDescription(contentDesc);
        btn.setTooltipText(contentDesc);
        ImageView iv = iconView(c, icon, iconColor, iconDp);
        btn.addView(iv);
        btn.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tapHaptic(v);
                if (onClick != null) onClick.run();
            }
        });
        return btn;
    }

    static LinearLayout card(Context c, int bg, float radiusDp, int border, int padHDp, int padVDp) {
        LinearLayout l = col(c);
        l.setPadding(dp(c, padHDp), dp(c, padVDp), dp(c, padHDp), dp(c, padVDp));
        l.setBackground(roundRect(bg, dpF(c, radiusDp), border, border == 0 ? 0 : dpF(c, 1)));
        return l;
    }

    static View divider(Context c, int color) {
        View v = new View(c);
        v.setBackgroundColor(color);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.75f))));
        return v;
    }

    static EditText inputField(Context c, String hint, String value, int minLines, int maxLines, boolean password) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setHintTextColor(INK_FAINT);
        e.setTextColor(INK);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        e.setTypeface(TF_REGULAR);
        e.setLineSpacing(0f, 1.32f);
        e.setBackground(focusInputBg(c, 11));
        e.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
        e.setGravity(minLines > 1 ? (Gravity.TOP | Gravity.START) : (Gravity.CENTER_VERTICAL | Gravity.START));
        if (password) {
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            e.setSingleLine(true);
        } else if (minLines == 1 && maxLines == 1) {
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            e.setSingleLine(true);
        } else {
            e.setMinLines(minLines);
            e.setMaxLines(maxLines);
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        }
        e.setText(value);
        return e;
    }

    static Switch styledSwitch(Context c, boolean checked) {
        Switch sw = new Switch(c);
        sw.setChecked(checked);
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };
        sw.setThumbTintList(new ColorStateList(states, new int[]{0xFFFFFFFF, 0xFFFFFFFF}));
        sw.setTrackTintList(new ColorStateList(states, new int[]{PRIMARY, BORDER_STRONG}));
        return sw;
    }

    static void setEnabledVisual(View v, boolean enabled) {
        v.setEnabled(enabled);
        v.setAlpha(enabled ? 1f : 0.52f);
    }

    /**
     * Crisp 24x24 viewport vector icon renderer modeled after Lucide Icons (ISC).
     */
    static final class IconDrawable extends Drawable {
        private final int type;
        private final int color;
        private final float baseStrokePx;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rf = new RectF();

        IconDrawable(int type, int color, float strokePx) {
            this.type = type;
            this.color = color;
            this.baseStrokePx = strokePx;
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            fill.setColor(color);
            fill.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            float w = b.width();
            float h = b.height();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(w, h) / 24f;
            float ox = b.left + (w - 24f * s) * 0.5f;
            float oy = b.top + (h - 24f * s) * 0.5f;
            c.save();
            c.translate(ox, oy);
            c.scale(s, s);
            p.setStrokeWidth(Math.max(1.5f, Math.min(2.45f, baseStrokePx / s * 0.88f)));
            path.reset();

            switch (type) {
                case IC_BRAND:
                    // Scan corners
                    p.setStrokeWidth(2.1f);
                    path.moveTo(3, 8); path.lineTo(3, 5); path.quadTo(3, 3, 5, 3); path.lineTo(8, 3);
                    path.moveTo(16, 3); path.lineTo(19, 3); path.quadTo(21, 3, 21, 5); path.lineTo(21, 8);
                    path.moveTo(21, 16); path.lineTo(21, 19); path.quadTo(21, 21, 19, 21); path.lineTo(16, 21);
                    path.moveTo(8, 21); path.lineTo(5, 21); path.quadTo(3, 21, 3, 19); path.lineTo(3, 16);
                    // Reading lines
                    path.moveTo(7.5f, 8.5f); path.lineTo(16.5f, 8.5f);
                    path.moveTo(7.5f, 12.2f); path.lineTo(14.2f, 12.2f);
                    path.moveTo(7.5f, 15.8f); path.lineTo(11.6f, 15.8f);
                    c.drawPath(path, p);
                    c.drawCircle(15.8f, 15.8f, 1.55f, fill);
                    break;
                case IC_SCAN:
                    path.moveTo(3, 7); path.lineTo(3, 5); path.quadTo(3, 3, 5, 3); path.lineTo(7, 3);
                    path.moveTo(17, 3); path.lineTo(19, 3); path.quadTo(21, 3, 21, 5); path.lineTo(21, 7);
                    path.moveTo(21, 17); path.lineTo(21, 19); path.quadTo(21, 21, 19, 21); path.lineTo(17, 21);
                    path.moveTo(7, 21); path.lineTo(5, 21); path.quadTo(3, 21, 3, 19); path.lineTo(3, 17);
                    path.moveTo(6.5f, 12); path.lineTo(17.5f, 12);
                    c.drawPath(path, p);
                    break;
                case IC_LAYERS:
                    path.moveTo(12, 3); path.lineTo(21, 7.5f); path.lineTo(12, 12); path.lineTo(3, 7.5f); path.close();
                    path.moveTo(3, 12.5f); path.lineTo(12, 17); path.lineTo(21, 12.5f);
                    path.moveTo(3, 16.8f); path.lineTo(12, 21.2f); path.lineTo(21, 16.8f);
                    c.drawPath(path, p);
                    break;
                case IC_TARGET:
                    c.drawCircle(12, 12, 9f, p);
                    c.drawCircle(12, 12, 4.8f, p);
                    c.drawCircle(12, 12, 1.6f, fill);
                    break;
                case IC_PASTE:
                    rf.set(5, 4.5f, 19, 21);
                    c.drawRoundRect(rf, 2, 2, p);
                    rf.set(8.8f, 2.5f, 15.2f, 6.2f);
                    c.drawRoundRect(rf, 1.2f, 1.2f, p);
                    c.drawLine(8.5f, 11, 15.5f, 11, p);
                    c.drawLine(8.5f, 14.5f, 15.5f, 14.5f, p);
                    c.drawLine(8.5f, 18, 12.5f, 18, p);
                    break;
                case IC_CLOSE:
                    c.drawLine(6.5f, 6.5f, 17.5f, 17.5f, p);
                    c.drawLine(17.5f, 6.5f, 6.5f, 17.5f, p);
                    break;
                case IC_SETTINGS:
                    c.drawLine(4, 7, 20, 7, p);
                    c.drawLine(4, 12, 20, 12, p);
                    c.drawLine(4, 17, 20, 17, p);
                    fill.setColor(color);
                    c.drawCircle(9, 7, 2.2f, fill);
                    c.drawCircle(15.5f, 12, 2.2f, fill);
                    c.drawCircle(10.5f, 17, 2.2f, fill);
                    break;
                case IC_BOOK:
                    path.moveTo(2, 5.5f); path.lineTo(8.5f, 5.5f); path.quadTo(12, 5.5f, 12, 8.8f);
                    path.lineTo(12, 19.5f); path.quadTo(12, 17, 8.8f, 17); path.lineTo(2, 17); path.close();
                    path.moveTo(22, 5.5f); path.lineTo(15.5f, 5.5f); path.quadTo(12, 5.5f, 12, 8.8f);
                    path.lineTo(12, 19.5f); path.quadTo(12, 17, 15.2f, 17); path.lineTo(22, 17); path.close();
                    c.drawPath(path, p);
                    break;
                case IC_GLOBE:
                    c.drawCircle(12, 12, 9f, p);
                    c.drawLine(3.2f, 12, 20.8f, 12, p);
                    rf.set(8.2f, 3f, 15.8f, 21f);
                    c.drawOval(rf, p);
                    break;
                case IC_SHUFFLE:
                    path.moveTo(16.5f, 4); path.lineTo(20.5f, 4); path.lineTo(20.5f, 8);
                    path.moveTo(4, 19.5f); path.lineTo(20.2f, 4.3f);
                    path.moveTo(20.5f, 16); path.lineTo(20.5f, 20); path.lineTo(16.5f, 20);
                    path.moveTo(14.5f, 14.5f); path.lineTo(20.2f, 19.7f);
                    path.moveTo(4, 4.5f); path.lineTo(9.5f, 9.5f);
                    c.drawPath(path, p);
                    break;
                case IC_SEND:
                    path.moveTo(20.5f, 3.5f); path.lineTo(10.5f, 13.5f);
                    path.moveTo(20.5f, 3.5f); path.lineTo(14.2f, 20.5f); path.lineTo(10.5f, 13.5f);
                    path.lineTo(3.5f, 9.8f); path.close();
                    c.drawPath(path, p);
                    break;
                case IC_COPY:
                    rf.set(9, 9, 20, 20);
                    c.drawRoundRect(rf, 2, 2, p);
                    path.moveTo(15, 9); path.lineTo(15, 6); path.quadTo(15, 4, 13, 4);
                    path.lineTo(6, 4); path.quadTo(4, 4, 4, 6);
                    path.lineTo(4, 13); path.quadTo(4, 15, 6, 15); path.lineTo(9, 15);
                    c.drawPath(path, p);
                    break;
                case IC_BACK:
                    path.moveTo(19, 12); path.lineTo(5, 12);
                    path.moveTo(11.5f, 5.5f); path.lineTo(5, 12); path.lineTo(11.5f, 18.5f);
                    c.drawPath(path, p);
                    break;
                case IC_CHECK:
                    path.moveTo(4.5f, 12.5f); path.lineTo(9.5f, 17.5f); path.lineTo(19.5f, 6.5f);
                    c.drawPath(path, p);
                    break;
                case IC_SHIELD:
                    path.moveTo(12, 2.8f); path.lineTo(19.5f, 6); path.lineTo(19.5f, 11.8f);
                    path.quadTo(19.5f, 17.5f, 12, 21.2f);
                    path.quadTo(4.5f, 17.5f, 4.5f, 11.8f);
                    path.lineTo(4.5f, 6); path.close();
                    c.drawPath(path, p);
                    path.reset();
                    path.moveTo(9, 12.2f); path.lineTo(11.1f, 14.3f); path.lineTo(15.2f, 9.8f);
                    c.drawPath(path, p);
                    break;
                case IC_HOME:
                    path.moveTo(3.5f, 10.5f); path.lineTo(12, 3.5f); path.lineTo(20.5f, 10.5f);
                    path.moveTo(5.5f, 9.2f); path.lineTo(5.5f, 19); path.quadTo(5.5f, 20.5f, 7, 20.5f);
                    path.lineTo(17, 20.5f); path.quadTo(18.5f, 20.5f, 18.5f, 19); path.lineTo(18.5f, 9.2f);
                    c.drawPath(path, p);
                    break;
                case IC_POWER:
                    c.drawLine(12, 3, 12, 11.5f, p);
                    rf.set(4.5f, 5f, 19.5f, 20f);
                    c.drawArc(rf, -52f, 284f, false, p);
                    break;
                case IC_TRASH:
                    c.drawLine(4, 6.5f, 20, 6.5f, p);
                    path.moveTo(9, 6.5f); path.lineTo(9, 4.5f); path.quadTo(9, 3.5f, 10, 3.5f);
                    path.lineTo(14, 3.5f); path.quadTo(15, 3.5f, 15, 4.5f); path.lineTo(15, 6.5f);
                    path.moveTo(6.5f, 6.5f); path.lineTo(7.5f, 19.2f); path.quadTo(7.7f, 20.5f, 9, 20.5f);
                    path.lineTo(15, 20.5f); path.quadTo(16.3f, 20.5f, 16.5f, 19.2f); path.lineTo(17.5f, 6.5f);
                    c.drawPath(path, p);
                    break;
                case IC_INFO:
                    c.drawCircle(12, 12, 9f, p);
                    c.drawLine(12, 11.2f, 12, 16.5f, p);
                    c.drawCircle(12, 7.6f, 1.1f, fill);
                    break;
                case IC_ALERT:
                    path.moveTo(12, 3.5f); path.lineTo(21, 19.5f); path.lineTo(3, 19.5f); path.close();
                    c.drawPath(path, p);
                    c.drawLine(12, 9.5f, 12, 14f, p);
                    c.drawCircle(12, 16.8f, 1.05f, fill);
                    break;
                case IC_CHEV_RIGHT:
                    path.moveTo(9.5f, 6); path.lineTo(15.5f, 12); path.lineTo(9.5f, 18);
                    c.drawPath(path, p);
                    break;
                case IC_CHEV_DOWN:
                    path.moveTo(6, 9.5f); path.lineTo(12, 15.5f); path.lineTo(18, 9.5f);
                    c.drawPath(path, p);
                    break;
                case IC_CHEV_UP:
                    path.moveTo(6, 14.5f); path.lineTo(12, 8.5f); path.lineTo(18, 14.5f);
                    c.drawPath(path, p);
                    break;
                case IC_MINUS:
                    c.drawLine(6, 12, 18, 12, p);
                    break;
                case IC_KEY:
                    c.drawCircle(8, 15.2f, 4.2f, p);
                    path.moveTo(11.1f, 12.1f); path.lineTo(20, 3.2f);
                    path.moveTo(16.2f, 7); path.lineTo(19.2f, 10);
                    path.moveTo(13.8f, 9.4f); path.lineTo(16.2f, 11.8f);
                    c.drawPath(path, p);
                    break;
                case IC_EYE:
                    path.moveTo(2.5f, 12); path.quadTo(12, 4.5f, 21.5f, 12);
                    path.quadTo(12, 19.5f, 2.5f, 12); path.close();
                    c.drawPath(path, p);
                    c.drawCircle(12, 12, 3f, p);
                    break;
                case IC_EYE_OFF:
                    path.moveTo(2.5f, 12); path.quadTo(12, 4.5f, 21.5f, 12);
                    path.quadTo(12, 19.5f, 2.5f, 12); path.close();
                    c.drawPath(path, p);
                    c.drawCircle(12, 12, 3f, p);
                    c.drawLine(4, 4, 20, 20, p);
                    break;
                case IC_ZAP:
                    path.moveTo(13.2f, 2.5f); path.lineTo(4.5f, 13.5f); path.lineTo(11.6f, 13.5f);
                    path.lineTo(10.8f, 21.5f); path.lineTo(19.5f, 10.5f); path.lineTo(12.4f, 10.5f); path.close();
                    c.drawPath(path, p);
                    break;
                case IC_REFRESH:
                    rf.set(4.5f, 4.5f, 19.5f, 19.5f);
                    c.drawArc(rf, 25f, 295f, false, p);
                    path.moveTo(19.5f, 4.5f); path.lineTo(19.5f, 9.5f); path.lineTo(14.5f, 9.5f);
                    c.drawPath(path, p);
                    break;
                case IC_CAMERA:
                    path.moveTo(4, 8); path.lineTo(7.2f, 8); path.lineTo(9, 5); path.lineTo(15, 5); path.lineTo(16.8f, 8);
                    path.lineTo(20, 8); path.quadTo(21.5f, 8, 21.5f, 9.5f); path.lineTo(21.5f, 18);
                    path.quadTo(21.5f, 19.5f, 20, 19.5f); path.lineTo(4, 19.5f);
                    path.quadTo(2.5f, 19.5f, 2.5f, 18); path.lineTo(2.5f, 9.5f);
                    path.quadTo(2.5f, 8, 4, 8); path.close();
                    c.drawPath(path, p);
                    c.drawCircle(12, 13.4f, 3.4f, p);
                    break;
                case IC_IMAGES:
                    rf.set(6, 4, 21, 16);
                    c.drawRoundRect(rf, 2, 2, p);
                    path.moveTo(18, 16); path.lineTo(18, 18.5f); path.quadTo(18, 20, 16.5f, 20);
                    path.lineTo(4.5f, 20); path.quadTo(3, 20, 3, 18.5f); path.lineTo(3, 8.5f);
                    path.quadTo(3, 7, 4.5f, 7); path.lineTo(6, 7);
                    path.moveTo(6.5f, 13.8f); path.lineTo(10.8f, 9.8f); path.lineTo(14, 12.8f);
                    path.lineTo(16.2f, 11); path.lineTo(20.5f, 14.5f);
                    c.drawPath(path, p);
                    c.drawCircle(16.5f, 7.6f, 1.2f, fill);
                    break;
                default:
                    c.drawCircle(12, 12, 4f, fill);
                    break;
            }
            c.restore();
        }

        @Override public void setAlpha(int alpha) { p.setAlpha(alpha); fill.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); fill.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
