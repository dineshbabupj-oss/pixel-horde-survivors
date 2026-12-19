package com.pixelhorde.survivors;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

/**
 * Pixel Horde Survivors - Android WebView wrapper with AdMob rewarded ads.
 *
 * The game is plain HTML5 (assets/www). The JS layer (ads.js) calls
 * AndroidAds.showRewarded("revive" | "coins") and waits for
 * window.__onAdResult(placement, earned).
 *
 * IMPORTANT: the ad unit ID and the App ID in AndroidManifest.xml are
 * Google TEST ids. Replace them with your own AdMob ids before release.
 */
public class MainActivity extends Activity {

    // Google's official TEST rewarded ad unit. Replace with your own.
    private static final String REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917";

    private WebView webView;
    private RewardedAd rewardedAd;
    private boolean loading = false;
    private boolean rewardEarned = false;
    private String pendingPlacement = "";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MobileAds.initialize(this, status -> loadRewarded());

        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                    // localStorage: best time + coins
        s.setMediaPlaybackRequiresUserGesture(false);    // game sound blips
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        webView.setWebViewClient(new WebViewClient());
        webView.setBackgroundColor(0xFF0B0912);
        webView.addJavascriptInterface(new AdsBridge(), "AndroidAds");
        webView.loadUrl("file:///android_asset/www/index.html");
        setContentView(webView);
        hideSystemBars();

        loadRewarded();
    }

    private void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    private void loadRewarded() {
        if (loading || rewardedAd != null) return;
        loading = true;
        RewardedAd.load(this, REWARDED_AD_UNIT_ID, new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull RewardedAd ad) {
                rewardedAd = ad;
                loading = false;
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                rewardedAd = null;
                loading = false;
            }
        });
    }

    private void sendResult(String placement, boolean earned) {
        if (webView == null) return;
        String safe = placement == null ? "" : placement.replace("'", "");
        String js = "window.__onAdResult && window.__onAdResult('" + safe + "', " + earned + ");";
        webView.evaluateJavascript(js, null);
    }

    /** JS bridge: window.AndroidAds.showRewarded(placement) */
    private class AdsBridge {
        @JavascriptInterface
        public void showRewarded(final String placement) {
            runOnUiThread(() -> {
                pendingPlacement = placement == null ? "" : placement;
                if (rewardedAd == null) {
                    // No ad cached yet: try to load one and report "not earned" so no reward is given.
                    loadRewarded();
                    sendResult(pendingPlacement, false);
                    return;
                }
                final RewardedAd ad = rewardedAd;
                rewardEarned = false;
                ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        rewardedAd = null;
                        sendResult(pendingPlacement, rewardEarned);
                        loadRewarded();
                        hideSystemBars();
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                        rewardedAd = null;
                        sendResult(pendingPlacement, false);
                        loadRewarded();
                    }
                });
                ad.show(MainActivity.this, rewardItem -> rewardEarned = true);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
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
