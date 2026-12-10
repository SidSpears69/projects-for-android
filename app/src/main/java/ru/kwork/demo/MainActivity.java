package ru.kwork.demo;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Objects;

public final class MainActivity extends Activity {
    private static final String ASSET_HOST = "appassets.androidplatform.net";
    private static final String ASSET_PREFIX = "/assets/";
    private static final String SHARED_THEME_PATH = "/main/assets/site/theme.css";
    private static final Uri DEMO_URL = Uri.parse(
            "https://" + ASSET_HOST + ASSET_PREFIX + "index.html");

    private WebView browser;
    private LinearLayout errorPanel;
    private Uri home;
    private Uri retryPage;
    private WebBackCallback webBackCallback;

    @Override
    protected void onCreate(@Nullable Bundle savedState) {
        super.onCreate(savedState);
        home = websiteUrl();

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(getColor(R.color.screen_background));

        browser = new WebView(this);
        browser.setBackgroundColor(getColor(R.color.screen_background));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            webBackCallback = new WebBackCallback(getOnBackInvokedDispatcher(), browser);
        }
        configureSiteBrowser();

        root.addView(browser, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        errorPanel = buildErrorPanel();
        root.addView(errorPanel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
        setupInsets(root);
        root.requestApplyInsets();

        if (savedState == null || browser.restoreState(savedState) == null) {
            browser.loadUrl(home.toString());
        }
        updateBackCallback();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureSiteBrowser() {
        browser.setWebViewClient(new SiteClient());
        WebSettings settings = browser.getSettings();
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        // The demos need JavaScript. SiteClient checks navigations and initial resource URLs.
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
    }

    private Uri websiteUrl() {
        Uri configured = Uri.parse(getString(R.string.site_url).trim());
        String host = configured.getHost();
        if ("https".equals(configured.getScheme()) && host != null && !host.isEmpty()
                && configured.getUserInfo() == null && !ASSET_HOST.equalsIgnoreCase(host)) {
            return configured;
        }
        return DEMO_URL;
    }

    private void setupInsets(FrameLayout root) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            return;
        }
        WindowInsetsController controls = getWindow().getInsetsController();
        if (controls != null) {
            int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            int barAppearance = getResources().getBoolean(R.bool.light_system_bars) ? lightBars : 0;
            controls.setSystemBarsAppearance(barAppearance, lightBars);
        }
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int handledTypes = WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout();
            Insets safe = insets.getInsets(handledTypes);
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return new WindowInsets.Builder(insets)
                    .setInsets(handledTypes, Insets.NONE)
                    .build();
        });
    }

    private LinearLayout buildErrorPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(24), dp(20), dp(24), dp(20));
        panel.setBackgroundColor(getColor(R.color.screen_background));
        panel.setVisibility(View.GONE);

        TextView title = new TextView(this);
        title.setText(R.string.load_error_title);
        title.setTextColor(getColor(R.color.screen_text));
        title.setTextSize(23);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);

        TextView details = new TextView(this);
        details.setText(R.string.load_error_details);
        details.setTextColor(getColor(R.color.screen_text));
        details.setGravity(Gravity.CENTER);
        details.setPadding(0, dp(9), 0, dp(16));
        panel.addView(details);

        Button retry = new Button(this);
        retry.setText(R.string.retry);
        retry.setOnClickListener(view -> browser.loadUrl(
                (retryPage == null ? home : retryPage).toString()));
        panel.addView(retry);
        return panel;
    }

    private int dp(int pixels) {
        return Math.round(pixels * getResources().getDisplayMetrics().density);
    }

    private boolean isAllowedOrigin(Uri uri) {
        return "https".equals(uri.getScheme()) && uri.getUserInfo() == null
                && Objects.requireNonNull(home.getHost()).equalsIgnoreCase(uri.getHost())
                && httpsPort(home) == httpsPort(uri);
    }

    private static int httpsPort(Uri uri) {
        int port = uri.getPort();
        return port == -1 ? 443 : port;
    }

    private void showLoadError(Uri uri) {
        retryPage = isAllowedOrigin(uri) ? uri : home;
        browser.setVisibility(View.INVISIBLE);
        errorPanel.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onSaveInstanceState(@NotNull Bundle state) {
        browser.saveState(state);
        super.onSaveInstanceState(state);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                && keyCode == KeyEvent.KEYCODE_BACK && event.isTracking() && !event.isCanceled()
                && browser.canGoBack()) {
            browser.goBack();
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (webBackCallback != null) {
            webBackCallback.setEnabled(false);
        }
        super.onDestroy();
    }

    private void updateBackCallback() {
        if (webBackCallback != null) {
            webBackCallback.setEnabled(browser.canGoBack());
        }
    }

    private final class SiteClient extends WebViewClient {
        @Override
        public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
            updateBackCallback();
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return !isAllowedOrigin(request.getUrl());
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri uri = request.getUrl();
            if (!isAllowedOrigin(uri)) {
                return notFound();
            }
            if (!ASSET_HOST.equalsIgnoreCase(uri.getHost())) {
                return null;
            }
            String path = uri.getPath();
            if (SHARED_THEME_PATH.equals(path)) {
                path = ASSET_PREFIX + "theme.css";
            }
            if (path == null || !path.startsWith(ASSET_PREFIX)) {
                return notFound();
            }
            String name = path.substring(ASSET_PREFIX.length());
            String mimeType;
            switch (name) {
                case "index.html":
                case "details.html":
                    mimeType = "text/html";
                    break;
                case "theme.css":
                    mimeType = "text/css";
                    break;
                case "app.js":
                    mimeType = "text/javascript";
                    break;
                case "mug.jpg":
                case "bowl.jpg":
                case "vase.jpg":
                case "hero.jpg":
                    mimeType = "image/jpeg";
                    break;
                default:
                    return notFound();
            }
            try {
                String encoding = "image/jpeg".equals(mimeType) ? null : "UTF-8";
                return new WebResourceResponse(mimeType, encoding, getAssets().open("site/" + name));
            } catch (IOException ignored) {
                return notFound();
            }
        }

        @Override
        public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
            Uri uri = Uri.parse(url);
            if (!isAllowedOrigin(uri)) {
                view.stopLoading();
                showLoadError(uri);
                return;
            }
            errorPanel.setVisibility(View.GONE);
            view.setVisibility(View.VISIBLE);
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (request.isForMainFrame()) {
                showLoadError(request.getUrl());
            }
        }

        @Override
        public void onReceivedHttpError(WebView view, WebResourceRequest request,
                WebResourceResponse response) {
            if (request.isForMainFrame()) {
                showLoadError(request.getUrl());
            }
        }
    }

    private static final class WebBackCallback {
        private final OnBackInvokedDispatcher dispatcher;
        private final OnBackInvokedCallback callback;
        private boolean enabled;

        private WebBackCallback(OnBackInvokedDispatcher dispatcher, WebView browser) {
            this.dispatcher = dispatcher;
            callback = browser::goBack;
        }

        private void setEnabled(boolean enabled) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || this.enabled == enabled) {
                return;
            }
            if (enabled) {
                dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            } else {
                dispatcher.unregisterOnBackInvokedCallback(callback);
            }
            this.enabled = enabled;
        }
    }

    private static WebResourceResponse notFound() {
        return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found",
                java.util.Collections.emptyMap(),
                new ByteArrayInputStream(new byte[0]));
    }
}
