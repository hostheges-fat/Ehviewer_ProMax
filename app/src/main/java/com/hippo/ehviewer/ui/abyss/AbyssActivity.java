package com.hippo.ehviewer.ui.abyss;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.hippo.ehviewer.EhApplication;
import com.hippo.ehviewer.R;
import com.hippo.ehviewer.client.EhUrl;
import com.hippo.ehviewer.Settings;
import com.hippo.ehviewer.ui.EhActivity;
import com.hippo.ehviewer.ui.MainActivity;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * EhviewerProMax main UI: the abyss design (assets/abyss.html) in a WebView,
 * bridged to the SXJ engine/database/download core via {@link AbyssBridge}.
 * Remote images are loaded through the native image OkHttp client so cookies,
 * referer and the app's network stack (domain fronting etc.) apply.
 */
public class AbyssActivity extends EhActivity {

    public static final String EXTRA_GALLERY_URL = "abyss_gallery_url";
    public static final String EXTRA_KEYWORD = "abyss_keyword";
    public static final String EXTRA_NAV = "abyss_nav";

    private WebView webView;
    private AbyssBridge bridge;
    private boolean pageReady;

    @Override
    protected int getThemeResId(int theme) {
        return R.style.AppTheme_Main;
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // EhviewerProMax entry rule: Abyss is the only user-facing home.
        // First-run (warning / analytics / site / sign-in) is rendered by
        // the abyss HTML itself; it must never divert to native pre-pages
        // (that was the 1.0.0 first-launch incident: native warning +
        // sign-in + home drawer). The sole native gate left is the
        // user-set pattern lock, and only after first-run is complete;
        // unlocking returns here via abyss_return.
        if (lockGatePending()) {
            startLockGate();
            finish();
            return;
        }
        applyEdgeToEdge();
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(3, 0, 2));
        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(3, 0, 2));
        webView.setOverScrollMode(android.view.View.OVER_SCROLL_NEVER);
        root.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            float density = getResources().getDisplayMetrics().density;
            injectInsets(bars.top / density, bars.bottom / density,
                    bars.left / density, bars.right / density);
            return windowInsets;
        });

        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setAllowContentAccess(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setBuiltInZoomControls(false);
        ws.setSupportZoom(false);
        ws.setLoadWithOverviewMode(false);
        ws.setUseWideViewPort(true);
        // The design is authored at CSS px; keep text zoom at 100% so the
        // layout matches the HTML exactly regardless of system font scale.
        ws.setTextZoom(100);

        bridge = new AbyssBridge(this, webView);
        webView.addJavascriptInterface(bridge, "Abyss");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("abyss-img".equals(uri.getScheme())) {
                    String target = uri.getQueryParameter("u");
                    if (target != null) {
                        return loadImage(target);
                    }
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pageReady = true;
                pushInsets();
                dispatchIntent(getIntent());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("file".equals(uri.getScheme()) || "abyss-img".equals(uri.getScheme())) {
                    return false;
                }
                // External links (forum, register, torrent magnet, ...) go out.
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) {
                }
                return true;
            }
        });
        webView.loadUrl("file:///android_asset/abyss.html");
    }

    /** Edge-to-edge: transparent status/navigation bars so the canvas
     *  background (eye / angel wheel) runs continuously underneath them. */
    private void applyEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode =
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }
        setLightBars(false);
    }

    /** Dark face: light status icons. Light (holy) face: dark icons.
     *  Called from JS at the start of the flip animation. */
    void setLightBars(boolean lightFace) {
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(lightFace);
        controller.setAppearanceLightNavigationBars(lightFace);
    }

    private float insetTop, insetBottom, insetLeft, insetRight;

    private void injectInsets(float top, float bottom, float left, float right) {
        insetTop = top; insetBottom = bottom; insetLeft = left; insetRight = right;
        if (pageReady) pushInsets();
    }

    private void pushInsets() {
        eval("document.documentElement.style.setProperty('--sat','" + insetTop + "px');"
                + "document.documentElement.style.setProperty('--sab','" + insetBottom + "px');"
                + "document.documentElement.style.setProperty('--sal','" + insetLeft + "px');"
                + "document.documentElement.style.setProperty('--sar','" + insetRight + "px');");
    }

    /**
     * Left-edge (24 CSS px) right-swipe summons the wheel in the design;
     * exclude that strip from the system back gesture while the list is
     * showing. JS turns this off in detail/reader/subpages so the system
     * back gesture works there. Trade-off: on the list, system back must
     * start outside the 24px strip (or use the back key / wheel).
     */
    void setLeftEdgeExclusion(boolean enabled) {
        runOnUiThread(() -> {
            if (webView == null) return;
            if (enabled && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                int strip = Math.round(24 * getResources().getDisplayMetrics().density);
                java.util.List<android.graphics.Rect> rects = new java.util.ArrayList<>();
                rects.add(new android.graphics.Rect(0, 0, strip, webView.getHeight()));
                webView.setSystemGestureExclusionRects(rects);
            } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                webView.setSystemGestureExclusionRects(new java.util.ArrayList<>());
            }
        });
    }

    private WebResourceResponse loadImage(String target) {
        try {
            OkHttpClient client = EhApplication.getImageOkHttpClient(this);
            Request.Builder builder = new Request.Builder().url(target)
                    .header("Referer", EhUrl.getReferer());
            try (Response response = client.newCall(builder.build()).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    return emptyImage();
                }
                String type = response.header("Content-Type", "image/jpeg");
                if (type != null && type.contains(";")) {
                    type = type.substring(0, type.indexOf(';')).trim();
                }
                byte[] bytes = response.body().bytes();
                Map<String, String> headers = new HashMap<>();
                headers.put("Cache-Control", "max-age=86400");
                headers.put("Access-Control-Allow-Origin", "*");
                return new WebResourceResponse(type, null, 200, "OK", headers,
                        new ByteArrayInputStream(bytes));
            }
        } catch (Exception e) {
            return emptyImage();
        }
    }

    private WebResourceResponse emptyImage() {
        InputStream in = new ByteArrayInputStream(new byte[0]);
        return new WebResourceResponse("image/png", null, 404, "Not Found", null, in);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (pageReady) {
            dispatchIntent(intent);
        }
    }

    /** Pattern lock applies only once first-run is fully done. */
    boolean lockGatePending() {
        String security = Settings.getSecurity();
        return security != null && !security.isEmpty()
                && !Settings.getShowWarning()
                && !Settings.getAskAnalytics()
                && !Settings.getSelectSite()
                && !com.hippo.ehviewer.client.EhUtils.needSignedIn(this);
    }

    void startLockGate() {
        Intent lock = new Intent(this, MainActivity.class);
        lock.putExtra("abyss_return", true);
        startActivity(lock);
    }

    /** EH event pane in design language (called by EhApplication). */
    public void showEventText(String text) {
        eval("window.__eventPane && __eventPane("
                + org.json.JSONObject.quote(text == null ? "" : text) + ")");
    }

    private void dispatchIntent(Intent intent) {
        if (intent == null || webView == null) return;
        String url = intent.getStringExtra(EXTRA_GALLERY_URL);
        String keyword = intent.getStringExtra(EXTRA_KEYWORD);
        // Deep links land in Abyss, never native MainActivity.
        if (url == null && Intent.ACTION_VIEW.equals(intent.getAction())
                && intent.getData() != null) {
            url = intent.getData().toString();
        }
        if (keyword == null && Intent.ACTION_SEND.equals(intent.getAction())
                && "text/plain".equals(intent.getType())) {
            keyword = intent.getStringExtra(Intent.EXTRA_TEXT);
        }
        if (intent.hasExtra(EXTRA_NAV)) {
            int nav = intent.getIntExtra(EXTRA_NAV, 0);
            intent.removeExtra(EXTRA_NAV);
            eval("window.__nav && __nav(" + nav + ")");
            return;
        }
        if (url != null) {
            eval("window.__openUrl && __openUrl(" + org.json.JSONObject.quote(url) + ")");
            intent.removeExtra(EXTRA_GALLERY_URL);
        } else if (keyword != null) {
            eval("window.__search && __search(" + org.json.JSONObject.quote(keyword) + ")");
            intent.removeExtra(EXTRA_KEYWORD);
        }
    }

    void eval(String js) {
        runOnUiThread(() -> {
            if (webView != null) webView.evaluateJavascript(js, null);
        });
    }

    @Override
    public void onBackPressed() {
        // Let the page decide: close reader/detail/wheel/subpage first.
        webView.evaluateJavascript(
                "(window.__back && __back()) ? '1' : '0'",
                value -> {
                    if (!"\"1\"".equals(value)) {
                        AbyssActivity.super.onBackPressed();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            if (pageReady) eval("window.__resume && __resume()");
        }
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (bridge != null) bridge.shutdown();
        if (webView != null) {
            webView.removeJavascriptInterface("Abyss");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
