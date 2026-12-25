package com.mytvviewing.app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @SuppressLint("JavascriptInterface")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getBridge() != null) {
            // Used by the Exit app button and the streaming-provider icons.
            // The app has no remote content or iframes of its own, so this
            // small bridge is contained.
            getBridge().getWebView().addJavascriptInterface(new AppBridge(), "AndroidApp");
        }

        // The TV flavor loads the same web app with ?tv=1, which switches on the
        // large-screen layout, D-pad focus rings and remote Back handling.
        if ("tv".equals(BuildConfig.FLAVOR) && getBridge() != null) {
            getBridge().getWebView().loadUrl(getBridge().getLocalUrl() + "/index.html?tv=1");
        }
    }

    @Override
    public void onBackPressed() {
        if (getBridge() == null) {
            exitApp();
            return;
        }
        // If a details/filters/settings panel is open, consume Back by closing it.
        // On the TV build closeDetails() also consumes the history entry it pushed,
        // so the remote's Back doesn't leave the app.
        getBridge().getWebView().evaluateJavascript(
            "(function(){var d=document.getElementById('details');" +
            "if(d&&d.open){closeDetails();return true;}" +
            "var s=document.getElementById('settings');" +
            "if(s&&s.open){closeSettings();return true;}" +
            "var tf=document.getElementById('tvFilters');" +
            "if(tf&&tf.open){closeTvFilters();return true;}" +
            "var f=document.getElementById('filtersWrap');" +
            "if(f&&f.classList.contains('open')){document.getElementById('filtersToggle').click();return true;}" +
            "return false;})()",
            value -> {
                if (value == null || !value.startsWith("true")) exitApp();
            });
    }

    private void exitApp() {
        super.onBackPressed();
    }

    private class AppBridge {
        @JavascriptInterface
        public void exitApp() {
            runOnUiThread(() -> finishAffinity());
        }

        @JavascriptInterface
        public void openProvider(String webUrl, String packageNames, String appUrl) {
            if (webUrl == null || webUrl.isEmpty()) return;
            String[] packages = packageNames == null || packageNames.isEmpty()
                ? new String[]{""}
                : packageNames.split("\\|");

            runOnUiThread(() -> {
                // Try the provider's own app scheme first (Netflix), then the
                // provider's web URL scoped to each known app package. If none
                // can handle it, open the normal browser page.
                if (appUrl != null && !appUrl.isEmpty()) {
                    for (String packageName : packages) {
                        if (tryOpen(appUrl, packageName)) return;
                    }
                }
                for (String packageName : packages) {
                    if (tryOpen(webUrl, packageName)) return;
                }
                tryOpen(webUrl, "");
            });
        }
    }

    private boolean tryOpen(String url, String packageName) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            if (packageName != null && !packageName.isEmpty()) intent.setPackage(packageName);
            startActivity(intent);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
}
