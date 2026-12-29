package com.agroterraprime.atpmobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

public class MainActivity extends Activity {
    private static final String ATP_WEBSITE = "https://agro-terra-prime.pages.dev";
    private static final String ATP_EMAIL = "agroterraprimeltd@gmail.com";
    private WebView webView;
    private FrameLayout root;
    private View splash;
    private final Handler handler = new Handler();
    private boolean pageReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        root = new FrameLayout(this);
        webView = new WebView(this);
        root.addView(webView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        splash = createSplash();
        root.addView(splash, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (!pageReady && url != null && url.startsWith(ATP_WEBSITE)) {
                    pageReady = true;
                    handler.postDelayed(() -> hideSplash(), 450);
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url.startsWith("mailto:") || url.startsWith("tel:") ||
                    url.startsWith("https://wa.me/") || url.startsWith("https://api.whatsapp.com/")) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
                    catch (Exception ignored) { }
                    return true;
                }
                return false;
            }
        });
        webView.loadUrl(ATP_WEBSITE);
        // Keep the branded loading screen visible briefly even on very fast connections.
        handler.postDelayed(() -> { if (pageReady) hideSplash(); }, 1100);
        recordLaunch();
    }

    private View createSplash() {
        FrameLayout panel = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[] { Color.rgb(4, 39, 27), Color.rgb(7, 69, 46), Color.rgb(2, 25, 19) });
        panel.setBackground(bg);

        LinearLayout content = new LinearLayout(this);
        content.setGravity(Gravity.CENTER);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(30), dp(30), dp(30), dp(30));
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        panel.addView(content, cp);

        ImageView logo = new ImageView(this);
        int logoId = getResources().getIdentifier("atp_launcher_foreground", "drawable", getPackageName());
        if (logoId == 0) logoId = getResources().getIdentifier("ic_launcher", "mipmap", getPackageName());
        if (logoId != 0) logo.setImageResource(logoId);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        content.addView(logo, new LinearLayout.LayoutParams(dp(190), dp(190)));

        TextView brand = new TextView(this);
        brand.setText("AGRO TERRA PRIME");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(22);
        brand.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        brand.setGravity(Gravity.CENTER);
        brand.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.topMargin = dp(22);
        content.addView(brand, bp);

        TextView tagline = new TextView(this);
        tagline.setText("QUALITY • TRUST • EXCELLENCE");
        tagline.setTextColor(Color.rgb(218, 190, 112));
        tagline.setTextSize(11);
        tagline.setLetterSpacing(0.16f);
        tagline.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.topMargin = dp(9);
        content.addView(tagline, tp);

        ProgressBar progress = new ProgressBar(this);
        progress.setIndeterminate(true);
        progress.getIndeterminateDrawable().setTint(Color.rgb(218, 190, 112));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(dp(48), dp(48));
        pp.topMargin = dp(48);
        content.addView(progress, pp);

        TextView loading = new TextView(this);
        loading.setText("Preparing your ATP experience…");
        loading.setTextColor(Color.rgb(220, 230, 222));
        loading.setTextSize(12);
        loading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(13);
        content.addView(loading, lp);
        return panel;
    }

    private void hideSplash() {
        if (splash == null || splash.getParent() == null) return;
        AlphaAnimation fade = new AlphaAnimation(1f, 0f);
        fade.setDuration(350);
        fade.setFillAfter(true);
        splash.startAnimation(fade);
        handler.postDelayed(() -> {
            if (splash != null && splash.getParent() == root) root.removeView(splash);
            splash = null;
            maybeAskForRating();
        }, 360);
    }

    private void recordLaunch() {
        SharedPreferences prefs = getSharedPreferences("atp_mobile", MODE_PRIVATE);
        int count = prefs.getInt("launch_count", 0) + 1;
        prefs.edit().putInt("launch_count", count).apply();
    }

    private void maybeAskForRating() {
        SharedPreferences prefs = getSharedPreferences("atp_mobile", MODE_PRIVATE);
        int launches = prefs.getInt("launch_count", 0);
        int lastPrompt = prefs.getInt("last_rating_prompt", 0);
        if (launches >= 3 && !prefs.getBoolean("rating_done", false) &&
            launches - lastPrompt >= 3) {
            prefs.edit().putInt("last_rating_prompt", launches).apply();
            showRatingDialog();
        }
    }

    private void showRatingDialog() {
        final int[] selected = {0};
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(22), dp(10), dp(22), dp(4));

        TextView intro = new TextView(this);
        intro.setText("How is your ATP Mobile experience so far?");
        intro.setTextSize(15);
        intro.setTextColor(Color.rgb(35, 45, 38));
        layout.addView(intro);

        LinearLayout stars = new LinearLayout(this);
        stars.setGravity(Gravity.CENTER);
        stars.setPadding(0, dp(14), 0, dp(8));
        Button[] starButtons = new Button[5];
        for (int i = 0; i < 5; i++) {
            final int rating = i + 1;
            Button star = new Button(this);
            starButtons[i] = star;
            star.setText("☆");
            star.setTextSize(27);
            star.setTextColor(Color.rgb(174, 137, 45));
            star.setMinWidth(dp(43));
            star.setPadding(0, 0, 0, 0);
            star.setBackgroundColor(Color.TRANSPARENT);
            star.setOnClickListener(v -> {
                selected[0] = rating;
                for (int j = 0; j < 5; j++) {
                    starButtons[j].setText(j < rating ? "★" : "☆");
                }
            });
            stars.addView(star, new LinearLayout.LayoutParams(0, dp(54), 1f));
        }
        layout.addView(stars);

        TextView note = new TextView(this);
        note.setText("Your feedback helps us improve. You can share it with the ATP team by email.");
        note.setTextSize(12);
        note.setTextColor(Color.DKGRAY);
        layout.addView(note);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Rate ATP Mobile")
            .setView(layout)
            .setNegativeButton("Maybe later", (d, w) -> { })
            .setPositiveButton("Send feedback", null)
            .create();
        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                if (selected[0] == 0) {
                    intro.setText("Please choose a star rating first.");
                    return;
                }
                getSharedPreferences("atp_mobile", MODE_PRIVATE).edit()
                    .putBoolean("rating_done", true).apply();
                Intent email = new Intent(Intent.ACTION_SENDTO);
                email.setData(Uri.parse("mailto:" + ATP_EMAIL));
                email.putExtra(Intent.EXTRA_SUBJECT, "ATP Mobile app feedback");
                email.putExtra(Intent.EXTRA_TEXT, "My ATP Mobile rating: " + selected[0] + "/5 stars.\n\nFeedback: ");
                try { startActivity(email); }
                catch (Exception e) {
                    new AlertDialog.Builder(this).setMessage("Thank you for rating ATP Mobile! Email feedback is not available on this device.")
                        .setPositiveButton("OK", null).show();
                }
                dialog.dismiss();
            });
        });
        dialog.show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}
