package com.putavanad.panchangam;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

/**
 * Fetches the live Google News Malayalam RSS feed natively (avoiding WebView CORS restrictions),
 * prioritizes Udma Assembly Constituency headlines first, and opens articles inside a full-screen
 * in-app WebView dialog with loading progress, Back navigation, external-browser button, and Close.
 */
@CapacitorPlugin(name = "News")
public class NewsPlugin extends Plugin {
    private static final String[] UDMA_KEYWORDS = new String[] {
        "ഉദുമ", "പാലക്കുന്ന്", "കോട്ടിക്കുളം", "പള്ളിക്കര", "ബേക്കൽ",
        "പെരിയ", "ചെമ്മനാട്", "മേൽപ്പറമ്പ്", "മുളിയാർ", "ബോവിക്കാനം",
        "ബേഡഡുക്ക", "കുറ്റിക്കോൽ", "ദേലംപാടി"
    };
    private static final String RSS_QUERY =
        "ഉദുമ OR പാലക്കുന്ന് OR കോട്ടിക്കുളം OR പള്ളിക്കര OR ബേക്കൽ OR പെരിയ OR " +
        "ചെമ്മനാട് OR മേൽപ്പറമ്പ് OR മുളിയാർ OR ബോവിക്കാനം OR ബേഡഡുക്ക OR " +
        "കുറ്റിക്കോൽ OR ദേലംപാടി OR കാസർഗോഡ് OR കാഞ്ഞങ്ങാട്";
    private static final int MAX_ITEMS = 20;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static Dialog activeDialog = null;
    private static WebView activeWebView = null;

    @PluginMethod
    public void fetchNews(PluginCall call) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                String encoded = URLEncoder.encode(RSS_QUERY, "UTF-8");
                String feedUrl = "https://news.google.com/rss/search?q=" + encoded + "&hl=ml&gl=IN&ceid=IN:ml";
                conn = (HttpURLConnection) new URL(feedUrl).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(15000);
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36");
                conn.setRequestProperty("Accept", "application/rss+xml, application/xml, text/xml;q=0.9, */*;q=0.8");

                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    call.reject("HTTP " + code);
                    return;
                }

                List<JSObject> priority = new ArrayList<>();
                List<JSObject> general = new ArrayList<>();
                try (InputStream is = conn.getInputStream()) {
                    parseRss(is, priority, general);
                }

                JSArray items = new JSArray();
                int count = 0;
                for (JSObject o : priority) {
                    if (count >= MAX_ITEMS) break;
                    items.put(o);
                    count++;
                }
                for (JSObject o : general) {
                    if (count >= MAX_ITEMS) break;
                    items.put(o);
                    count++;
                }

                JSObject ret = new JSObject();
                ret.put("items", items);
                ret.put("fetchedAt", System.currentTimeMillis());
                ret.put("priorityCount", Math.min(priority.size(), MAX_ITEMS));
                call.resolve(ret);
            } catch (Exception e) {
                call.reject(e.getMessage() != null ? e.getMessage() : "RSS fetch failed", e);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private void parseRss(InputStream is, List<JSObject> priority, List<JSObject> general) throws Exception {
        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(false);
        XmlPullParser xpp = factory.newPullParser();
        xpp.setInput(is, "UTF-8");

        boolean inItem = false;
        String title = "";
        String link = "";
        String pubDate = "";
        String source = "";

        int ev = xpp.getEventType();
        while (ev != XmlPullParser.END_DOCUMENT) {
            String tag = xpp.getName();
            if (ev == XmlPullParser.START_TAG) {
                if ("item".equalsIgnoreCase(tag)) {
                    inItem = true;
                    title = "";
                    link = "";
                    pubDate = "";
                    source = "";
                } else if (inItem) {
                    if ("title".equalsIgnoreCase(tag)) {
                        title = safeTrim(xpp.nextText());
                    } else if ("link".equalsIgnoreCase(tag)) {
                        link = safeTrim(xpp.nextText());
                    } else if ("pubDate".equalsIgnoreCase(tag)) {
                        pubDate = safeTrim(xpp.nextText());
                    } else if ("source".equalsIgnoreCase(tag)) {
                        source = safeTrim(xpp.nextText());
                    }
                }
            } else if (ev == XmlPullParser.END_TAG && "item".equalsIgnoreCase(tag) && inItem) {
                inItem = false;
                if (!title.isEmpty() && isSafeHttpUrl(link)) {
                    String cleanTitle = title;
                    if (!source.isEmpty() && cleanTitle.endsWith(" - " + source)) {
                        cleanTitle = cleanTitle.substring(0, cleanTitle.length() - source.length() - 3).trim();
                    }
                    boolean isPriority = isUdmaHeadline(title);
                    JSObject obj = new JSObject();
                    obj.put("title", cleanTitle);
                    obj.put("link", link);
                    obj.put("source", source);
                    obj.put("pubDate", pubDate);
                    obj.put("priority", isPriority);
                    if (isPriority) {
                        priority.add(obj);
                    } else {
                        general.add(obj);
                    }
                }
            }
            ev = xpp.next();
        }
    }

    private static boolean isUdmaHeadline(String text) {
        if (text == null || text.isEmpty()) return false;
        for (String kw : UDMA_KEYWORDS) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    private static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private static boolean isSafeHttpUrl(String u) {
        if (u == null) return false;
        String lo = u.trim().toLowerCase();
        return lo.startsWith("https://") || lo.startsWith("http://");
    }

    private int dp(Activity act, int v) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, v, act.getResources().getDisplayMetrics()
        ));
    }

    @PluginMethod
    public void openArticle(PluginCall call) {
        String rawUrl = safeTrim(call.getString("url", ""));
        String rawTitle = safeTrim(call.getString("title", "Flash News"));
        if (!isSafeHttpUrl(rawUrl)) {
            call.reject("Invalid URL");
            return;
        }

        Activity act = getActivity();
        if (act == null || act.isFinishing()) {
            call.reject("Activity unavailable");
            return;
        }

        mainHandler.post(() -> {
            closeActiveDialog();

            Dialog dialog = new Dialog(act, android.R.style.Theme_NoTitleBar);
            Window win = dialog.getWindow();
            if (win != null) {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                win.setBackgroundDrawable(new ColorDrawable(Color.WHITE));
                win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                win.setStatusBarColor(Color.parseColor("#4A090C"));
            }

            LinearLayout root = new LinearLayout(act);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));
            root.setBackgroundColor(Color.WHITE);

            // Top bar matching app maroon header
            LinearLayout bar = new LinearLayout(act);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setBackgroundColor(Color.parseColor("#4A090C"));
            int padH = dp(act, 8);
            int padV = dp(act, 8);
            bar.setPadding(padH, padV, padH, padV);

            // Handle edge-to-edge system bar insets cleanly on Android 15/16
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                bar.setPadding(padH, padV + sb.top, padH, padV);
                v.setPadding(0, 0, 0, sb.bottom);
                return insets;
            });

            TextView closeBtn = makeBarButton(act, "✕", 18);
            closeBtn.setContentDescription("Close article");
            closeBtn.setOnClickListener(v -> dialog.dismiss());
            bar.addView(closeBtn);

            LinearLayout titleWrap = new LinearLayout(act);
            titleWrap.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tlp.setMargins(dp(act, 6), 0, dp(act, 6), 0);
            titleWrap.setLayoutParams(tlp);

            TextView titleTv = new TextView(act);
            titleTv.setText(rawTitle.isEmpty() ? "FLASH NEWS" : rawTitle);
            titleTv.setTextColor(Color.parseColor("#F3DC9A"));
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            titleTv.setTypeface(titleTv.getTypeface(), Typeface.BOLD);
            titleTv.setSingleLine(true);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            titleWrap.addView(titleTv);

            TextView subTv = new TextView(act);
            subTv.setText("Loading...");
            subTv.setTextColor(Color.parseColor("#E8CFCF"));
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            subTv.setSingleLine(true);
            subTv.setEllipsize(TextUtils.TruncateAt.END);
            titleWrap.addView(subTv);
            bar.addView(titleWrap);

            TextView refreshBtn = makeBarButton(act, "↻", 19);
            refreshBtn.setContentDescription("Reload article");
            bar.addView(refreshBtn);

            TextView extBtn = makeBarButton(act, "↗", 17);
            extBtn.setContentDescription("Open in browser");
            bar.addView(extBtn);

            root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            ProgressBar pb = new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal);
            pb.setMax(100);
            pb.setProgress(8);
            pb.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 3)));
            root.addView(pb);

            WebView wv = new WebView(act);
            wv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            WebSettings ws = wv.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(true);
            ws.setLoadWithOverviewMode(true);
            ws.setUseWideViewPort(true);
            ws.setBuiltInZoomControls(true);
            ws.setDisplayZoomControls(false);
            ws.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            ws.setSupportMultipleWindows(false);
            CookieManager.getInstance().setAcceptCookie(true);
            CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true);

            wv.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    if (newProgress >= 100) {
                        pb.setVisibility(View.GONE);
                    } else {
                        pb.setVisibility(View.VISIBLE);
                        pb.setProgress(Math.max(5, newProgress));
                    }
                }

                @Override
                public void onReceivedTitle(WebView view, String pageTitle) {
                    if (pageTitle != null && !pageTitle.trim().isEmpty() && !"Google News".equalsIgnoreCase(pageTitle.trim())) {
                        titleTv.setText(pageTitle.trim());
                    }
                }
            });

            wv.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    Uri uri = request.getUrl();
                    String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase() : "";
                    if ("http".equals(scheme) || "https".equals(scheme)) {
                        return false;
                    }
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                        act.startActivity(intent);
                    } catch (Exception ignored) {}
                    return true;
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    pb.setVisibility(View.GONE);
                    try {
                        String host = Uri.parse(url).getHost();
                        subTv.setText(host != null ? host.replaceFirst("^www\\.", "") : "");
                    } catch (Exception e) {
                        subTv.setText("");
                    }
                }
            });

            refreshBtn.setOnClickListener(v -> wv.reload());
            extBtn.setOnClickListener(v -> {
                String cur = wv.getUrl();
                String target = isSafeHttpUrl(cur) ? cur : rawUrl;
                try {
                    act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(target)));
                } catch (Exception ignored) {}
            });

            dialog.setOnKeyListener((d, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                    if (wv.canGoBack()) {
                        wv.goBack();
                        return true;
                    }
                    dialog.dismiss();
                    return true;
                }
                return false;
            });

            dialog.setOnDismissListener(d -> {
                try {
                    wv.stopLoading();
                    wv.loadUrl("about:blank");
                    wv.destroy();
                } catch (Exception ignored) {}
                if (activeDialog == dialog) activeDialog = null;
                if (activeWebView == wv) activeWebView = null;
            });

            root.addView(wv);
            dialog.setContentView(root);
            activeDialog = dialog;
            activeWebView = wv;
            dialog.show();
            wv.loadUrl(rawUrl);
            call.resolve();
        });
    }

    private TextView makeBarButton(Activity act, String label, float sp) {
        TextView tv = new TextView(act);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setGravity(Gravity.CENTER);
        tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        int sz = dp(act, 38);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(sz, sz);
        tv.setLayoutParams(lp);
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private static void closeActiveDialog() {
        if (activeDialog != null) {
            try {
                activeDialog.dismiss();
            } catch (Exception ignored) {}
            activeDialog = null;
            activeWebView = null;
        }
    }

    @Override
    protected void handleOnDestroy() {
        closeActiveDialog();
        executor.shutdownNow();
        super.handleOnDestroy();
    }
}
