package app.practice;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Centralized settings storage for API gateway credentials and floating overlay preferences.
 * Preserves existing "endpoint" and "overlay" SharedPreferences names for compatibility.
 */
final class SettingsStore {
    static final String PREF_ENDPOINT = "endpoint";
    static final String PREF_OVERLAY  = "overlay";

    static final int DEFAULT_BUBBLE_DP = 48;
    static final int DEFAULT_DIM_ALPHA = 68; // percent (40..90)

    // In-memory key fallback when "save_key" is disabled
    static volatile String sessionKey = "";

    private SettingsStore() {}

    static SharedPreferences endpoint(Context c) {
        return c.getSharedPreferences(PREF_ENDPOINT, Context.MODE_PRIVATE);
    }

    static SharedPreferences overlay(Context c) {
        return c.getSharedPreferences(PREF_OVERLAY, Context.MODE_PRIVATE);
    }

    // --- API Gateway ---

    static String base(Context c) {
        return endpoint(c).getString("base", "").trim();
    }

    static String model(Context c) {
        return endpoint(c).getString("model", "").trim();
    }

    static boolean saveKeyEnabled(Context c) {
        return endpoint(c).getBoolean("save_key", false);
    }

    static String savedKey(Context c) {
        return saveKeyEnabled(c) ? endpoint(c).getString("api_key", "") : "";
    }

    static String effectiveKey(Context c) {
        if (saveKeyEnabled(c)) {
            String k = endpoint(c).getString("api_key", "");
            if (!k.isEmpty()) return k;
        }
        return sessionKey == null ? "" : sessionKey;
    }

    static boolean hasKey(Context c) {
        return !effectiveKey(c).trim().isEmpty();
    }

    static boolean httpConfirmed(Context c) {
        return endpoint(c).getBoolean("http_ok", false);
    }

    static boolean streamMode(Context c) {
        return endpoint(c).getBoolean("stream_mode", true);
    }

    static boolean conciseMode(Context c) {
        return endpoint(c).getBoolean("concise_mode", true);
    }

    static String ocrUrl(Context c) {
        return endpoint(c).getString("ocr_url", "").trim();
    }

    static boolean hasOcr(Context c) {
        return !ocrUrl(c).isEmpty();
    }

    static boolean isApiConfigured(Context c) {
        return !base(c).isEmpty() && !model(c).isEmpty();
    }

    static void saveApi(Context c, String baseUrl, String modelId, String apiKey, boolean persistKey, boolean httpOk) {
        saveApi(c, baseUrl, modelId, apiKey, persistKey, httpOk, streamMode(c), conciseMode(c), ocrUrl(c));
    }

    static void saveApi(Context c, String baseUrl, String modelId, String apiKey, boolean persistKey, boolean httpOk, boolean stream, boolean concise, String ocr) {
        String cleanKey = apiKey == null ? "" : apiKey.trim();
        sessionKey = cleanKey;
        SharedPreferences.Editor ed = endpoint(c).edit()
                .putString("base", baseUrl == null ? "" : baseUrl.trim())
                .putString("model", modelId == null ? "" : modelId.trim())
                .putBoolean("save_key", persistKey)
                .putBoolean("http_ok", httpOk)
                .putBoolean("stream_mode", stream)
                .putBoolean("concise_mode", concise)
                .putString("ocr_url", ocr == null ? "" : ocr.trim());
        if (persistKey) {
            ed.putString("api_key", cleanKey);
        } else {
            ed.remove("api_key");
        }
        ed.apply();
    }

    static void setConciseMode(Context c, boolean concise) {
        endpoint(c).edit().putBoolean("concise_mode", concise).apply();
    }

    static void clearApi(Context c) {
        sessionKey = "";
        endpoint(c).edit().clear().apply();
    }

    // --- Floating Overlay ---

    static boolean dockRight(Context c) {
        return overlay(c).getBoolean("right", true);
    }

    static int savedBubbleY(Context c, int fallback) {
        return overlay(c).getInt("y", fallback);
    }

    static void saveBubblePos(Context c, boolean right, int y) {
        overlay(c).edit().putBoolean("right", right).putInt("y", y).apply();
    }

    static void resetBubblePos(Context c) {
        overlay(c).edit().putBoolean("right", true).remove("y").apply();
    }

    static int bubbleDp(Context c) {
        int v = overlay(c).getInt("bubble_dp", DEFAULT_BUBBLE_DP);
        return Math.max(42, Math.min(54, v));
    }

    static boolean idleDim(Context c) {
        return overlay(c).getBoolean("idle_dim", true);
    }

    static int dimAlphaPercent(Context c) {
        int v = overlay(c).getInt("dim_alpha", DEFAULT_DIM_ALPHA);
        return Math.max(40, Math.min(90, v));
    }

    static boolean longPressScan(Context c) {
        return overlay(c).getBoolean("long_press_scan", true);
    }

    static boolean toastPillEnabled(Context c) {
        return overlay(c).getBoolean("toast_pill", true);
    }

    static int scrollStepPercent(Context c) {
        int v = overlay(c).getInt("scroll_step_pct", 34);
        return (v == 46) ? 46 : 34;
    }

    static int maxShots(Context c) {
        int v = overlay(c).getInt("max_shots", 10);
        if (v == 6 || v == 14) return v;
        return 10;
    }

    static void saveOverlayPrefs(Context c, boolean right, int bubbleDp, boolean idleDim, int dimPercent, boolean longPress, boolean toastPill) {
        saveOverlayPrefs(c, right, bubbleDp, idleDim, dimPercent, longPress, toastPill, scrollStepPercent(c), maxShots(c));
    }

    static void saveOverlayPrefs(Context c, boolean right, int bubbleDp, boolean idleDim, int dimPercent, boolean longPress, boolean toastPill, int stepPct, int maxShots) {
        overlay(c).edit()
                .putBoolean("right", right)
                .putInt("bubble_dp", Math.max(42, Math.min(54, bubbleDp)))
                .putBoolean("idle_dim", idleDim)
                .putInt("dim_alpha", Math.max(40, Math.min(90, dimPercent)))
                .putBoolean("long_press_scan", longPress)
                .putBoolean("toast_pill", toastPill)
                .putInt("scroll_step_pct", stepPct == 46 ? 46 : 34)
                .putInt("max_shots", (maxShots == 6 || maxShots == 14) ? maxShots : 10)
                .apply();
    }
}
