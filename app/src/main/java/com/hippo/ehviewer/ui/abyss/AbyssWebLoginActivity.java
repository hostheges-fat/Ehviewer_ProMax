package com.hippo.ehviewer.ui.abyss;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.hippo.ehviewer.EhApplication;
import com.hippo.ehviewer.R;
import com.hippo.ehviewer.Settings;
import com.hippo.ehviewer.client.EhCookieStore;
import com.hippo.ehviewer.client.EhUrl;
import com.hippo.ehviewer.ui.EhActivity;

import okhttp3.Cookie;
import okhttp3.HttpUrl;

/**
 * Web login in a design-language shell: abyss background (dark face) or
 * holy paper (light face, its own world — not an inversion), transparent
 * status bar, round close button. Only the forums WebView body itself is
 * the site's page. Cookies are harvested into EhCookieStore for the E, Ex
 * and forums domains, mirroring the old native WebViewSignInScene logic,
 * which is no longer reachable from the user path.
 */
public class AbyssWebLoginActivity extends EhActivity {

    public static final String EXTRA_HOLY = "abyss_holy";

    private WebView webView;

    @Override
    protected int getThemeResId(int theme) {
        return R.style.AppTheme_Main;
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean holy = getIntent() != null
                && getIntent().getBooleanExtra(EXTRA_HOLY, false);
        int bg = holy ? Color.rgb(255, 250, 239) : Color.rgb(3, 0, 2);
        int ink = holy ? Color.rgb(42, 32, 6) : Color.rgb(234, 219, 210);
        int accent = holy ? Color.rgb(168, 121, 5) : Color.rgb(224, 32, 47);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(holy);
        controller.setAppearanceLightNavigationBars(holy);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        float density = getResources().getDisplayMetrics().density;
        int pad = Math.round(14 * density);
        // Status-bar inset padding is applied once insets arrive.
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            int top = insets.getInsets(
                    androidx.core.view.WindowInsetsCompat.Type.systemBars()).top;
            v.setPadding(0, top, 0, 0);
            return insets;
        });

        FrameLayout bar = new FrameLayout(this);
        TextView title = new TextView(this);
        title.setText("网页登录");
        title.setTextColor(accent);
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(0.4f);
        bar.addView(title, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.round(56 * density)));

        TextView close = new TextView(this);
        close.setText("返回");
        close.setTextColor(ink);
        close.setTextSize(13);
        close.setGravity(Gravity.CENTER);
        int btn = Math.round(62 * density);
        android.graphics.drawable.GradientDrawable ring =
                new android.graphics.drawable.GradientDrawable();
        ring.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        ring.setColor(bg);
        ring.setStroke(Math.max(1, Math.round(density)), accent);
        close.setBackground(ring);
        FrameLayout.LayoutParams closeLp =
                new FrameLayout.LayoutParams(btn, btn);
        closeLp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        closeLp.leftMargin = pad;
        close.setOnClickListener(v -> finish());
        bar.addView(close, closeLp);
        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        webView = new WebView(this);
        webView.setBackgroundColor(bg);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (harvestCookies(url)) {
                    Settings.putNeedSignIn(false);
                    finish();
                }
            }
        });
        root.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        webView.loadUrl(EhUrl.URL_SIGN_IN);
    }

    /** Copy login cookies into the native store; true once id+hash seen. */
    private boolean harvestCookies(String url) {
        try {
            HttpUrl httpUrl = HttpUrl.parse(url);
            if (httpUrl == null) return false;
            String cookieString = CookieManager.getInstance().getCookie(EhUrl.HOST_E);
            if (cookieString == null) {
                cookieString = CookieManager.getInstance()
                        .getCookie("https://" + EhUrl.DOMAIN_FORUMS + "/");
            }
            if (cookieString == null) return false;
            boolean getId = false;
            boolean getHash = false;
            EhCookieStore store = EhApplication.getEhCookieStore(this);
            for (String piece : cookieString.split(";")) {
                Cookie cookie = Cookie.parse(httpUrl, piece.trim());
                if (cookie == null) continue;
                if (EhCookieStore.KEY_IPD_MEMBER_ID.equals(cookie.name())) getId = true;
                if (EhCookieStore.KEY_IPD_PASS_HASH.equals(cookie.name())) getHash = true;
                for (String domain : new String[]{EhUrl.DOMAIN_E, EhUrl.DOMAIN_EX,
                        EhUrl.DOMAIN_FORUMS}) {
                    store.addCookie(EhCookieStore.newCookie(cookie, domain,
                            true, true, true));
                }
            }
            return getId && getHash;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
