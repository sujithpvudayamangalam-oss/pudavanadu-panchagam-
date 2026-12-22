package com.putavanad.panchangam;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "TrainWebView")
public class TrainWebViewPlugin extends Plugin {
    public static final String URL_LIVE = "https://etrain.info/station/Kotikulam-KQK/live";
    public static final String URL_SCHED = "https://www.confirmtkt.com/railway-stations/kqk";

    private static volatile TrainWebViewPlugin instance;

    private FrameLayout overlay;
    private ProgressBar progressBar;
    private WebView liveView;
    private WebView schedView;
    private String activeView = "live";
    private boolean liveLoaded = false;
    private boolean schedLoaded = false;
    private boolean overlayVisible = false;
    private boolean lastDark = false;

    @Override
    public void load() {
        super.load();
        instance = this;
    }

    @Override
    protected void handleOnDestroy() {
        if (instance == this) instance = null;
        if (getActivity() != null) {
            getActivity().runOnUiThread(this::destroyViews);
        }
        super.handleOnDestroy();
    }

    public static boolean handleBackPress() {
        TrainWebViewPlugin p = instance;
        if (p == null || !p.overlayVisible) return false;
        WebView wv = p.getActiveWebView();
        if (wv != null && wv.canGoBack()) {
            wv.goBack();
            return true;
        }
        return false;
    }

    private WebView getActiveWebView() {
        return "sched".equals(activeView) ? schedView : liveView;
    }

    private WebView getWebView(String key) {
        return "sched".equals(key) ? schedView : liveView;
    }

    private String getHomeUrl(String key) {
        return "sched".equals(key) ? URL_SCHED : URL_LIVE;
    }

    private void ensureOverlay() {
        if (overlay != null || getBridge() == null || getBridge().getWebView() == null) return;
        View capWv = getBridge().getWebView();
        if (!(capWv.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) capWv.getParent();

        overlay = new FrameLayout(getContext());
        overlay.setVisibility(View.GONE);
        overlay.setBackgroundColor(lastDark ? Color.parseColor("#15110f") : Color.WHITE);

        liveView = createWebView("live");
        schedView = createWebView("sched");

        FrameLayout.LayoutParams full = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        overlay.addView(liveView, full);
        overlay.addView(schedView, full);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        progressBar.setVisibility(View.GONE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#d4af37")));
            progressBar.setProgressBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4a090c")));
        }
        float d = getContext().getResources().getDisplayMetrics().density;
        FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(4, Math.round(3.5f * d))
        );
        pLp.gravity = Gravity.TOP;
        overlay.addView(progressBar, pLp);

        ViewGroup.LayoutParams oLp;
        if (parent instanceof CoordinatorLayout) {
            oLp = new CoordinatorLayout.LayoutParams(1, 1);
        } else {
            oLp = new FrameLayout.LayoutParams(1, 1);
        }
        parent.addView(overlay, oLp);
    }

    private WebView createWebView(final String key) {
        WebView wv = new WebView(getContext());
        wv.setVisibility(View.GONE);
        wv.setBackgroundColor(lastDark ? Color.parseColor("#15110f") : Color.WHITE);

        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setUseWideViewPort(true);
        ws.setLoadWithOverviewMode(true);
        ws.setSupportZoom(true);
        ws.setBuiltInZoomControls(true);
        ws.setDisplayZoomControls(false);
        ws.setCacheMode(WebSettings.LOAD_DEFAULT);
        ws.setTextZoom(100);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (!key.equals(activeView) || progressBar == null) return;
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(Math.max(8, newProgress));
                } else {
                    progressBar.setProgress(100);
                    progressBar.postDelayed(() -> {
                        if (progressBar != null && key.equals(activeView)) {
                            progressBar.setVisibility(View.GONE);
                        }
                    }, 180);
                }
                emitState(key, newProgress < 100, view.canGoBack(), view.getUrl());
            }
        });

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri == null) return false;
                String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
                if (scheme.equals("http") || scheme.equals("https")) {
                    return false;
                }
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    getContext().startActivity(intent);
                } catch (Exception ignored) {
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (key.equals(activeView) && progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }
                emitState(key, false, view.canGoBack(), url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame()) {
                    String home = getHomeUrl(key);
                    String bg = lastDark ? "#15110f" : "#ffffff";
                    String card = lastDark ? "#1f1a17" : "#fff8f6";
                    String ink = lastDark ? "#f1e9e2" : "#1c1c1c";
                    String muted = lastDark ? "#a99d93" : "#666666";
                    String errHtml = "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
                            + "<style>body{margin:0;padding:24px;font-family:system-ui,sans-serif;background:" + bg + ";color:" + ink
                            + ";display:flex;align-items:center;justify-content:center;min-height:80vh;box-sizing:border-box}"
                            + ".b{max-width:300px;width:100%;text-align:center;background:" + card + ";border:1px solid #d4af37;"
                            + "border-radius:16px;padding:20px}h3{margin:0 0 8px;color:#b71c1c}p{margin:0 0 16px;font-size:13px;color:"
                            + muted + ";line-height:1.5}a{display:inline-block;background:#6f0e14;color:#f3dc9a;text-decoration:none;"
                            + "font-weight:700;padding:10px 20px;border-radius:10px;font-size:14px}</style></head><body>"
                            + "<div class='b'><div style='font-size:38px;margin-bottom:8px'>🚆</div>"
                            + "<h3>Connection Unavailable</h3>"
                            + "<p>Could not load Kotikulam (KQK) live train data. Please check your internet connection and try again.</p>"
                            + "<a href='" + home + "'>↻ Retry</a></div></body></html>";
                    view.loadDataWithBaseURL(home, errHtml, "text/html", "UTF-8", home);
                    emitState(key, false, false, home);
                }
            }
        });
        return wv;
    }

    private void emitState(String key, boolean loading, boolean canBack, String url) {
        JSObject ret = new JSObject();
        ret.put("view", key);
        ret.put("loading", loading);
        ret.put("canBack", canBack);
        ret.put("url", url == null ? getHomeUrl(key) : url);
        notifyListeners("state", ret);
    }

    private void destroyViews() {
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
        if (liveView != null) {
            liveView.stopLoading();
            liveView.destroy();
            liveView = null;
        }
        if (schedView != null) {
            schedView.stopLoading();
            schedView.destroy();
            schedView = null;
        }
        overlay = null;
        progressBar = null;
        liveLoaded = false;
        schedLoaded = false;
        overlayVisible = false;
    }

    @PluginMethod
    public void sync(PluginCall call) {
        if (getActivity() == null) {
            call.resolve();
            return;
        }
        final boolean visible = call.getBoolean("visible", false);
        final String view = "sched".equals(call.getString("view", "live")) ? "sched" : "live";
        final float top = call.getDouble("top", 0.0).floatValue();
        final float left = call.getDouble("left", 0.0).floatValue();
        final float width = call.getDouble("width", 0.0).floatValue();
        final float height = call.getDouble("height", 0.0).floatValue();
        final boolean dark = call.getBoolean("dark", false);

        getActivity().runOnUiThread(() -> {
            lastDark = dark;
            if (!visible || width < 20 || height < 20) {
                overlayVisible = false;
                if (overlay != null) overlay.setVisibility(View.GONE);
                call.resolve();
                return;
            }
            ensureOverlay();
            if (overlay == null || getBridge() == null || getBridge().getWebView() == null) {
                call.resolve();
                return;
            }
            activeView = view;
            int bg = dark ? Color.parseColor("#15110f") : Color.WHITE;
            overlay.setBackgroundColor(bg);
            if (liveView != null) liveView.setBackgroundColor(bg);
            if (schedView != null) schedView.setBackgroundColor(bg);

            View capWv = getBridge().getWebView();
            ViewGroup parent = (ViewGroup) overlay.getParent();
            int[] wvLoc = new int[2];
            int[] pLoc = new int[2];
            capWv.getLocationOnScreen(wvLoc);
            parent.getLocationOnScreen(pLoc);
            float d = getContext().getResources().getDisplayMetrics().density;
            int x = (wvLoc[0] - pLoc[0]) + Math.round(left * d);
            int y = (wvLoc[1] - pLoc[1]) + Math.round(top * d);
            int w = Math.max(1, Math.round(width * d));
            int h = Math.max(1, Math.round(height * d));

            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) overlay.getLayoutParams();
            lp.width = w;
            lp.height = h;
            lp.leftMargin = Math.max(0, x);
            lp.topMargin = Math.max(0, y);
            overlay.setLayoutParams(lp);
            overlay.setVisibility(View.VISIBLE);
            overlay.bringToFront();
            overlayVisible = true;

            if (liveView != null) liveView.setVisibility("live".equals(view) ? View.VISIBLE : View.GONE);
            if (schedView != null) schedView.setVisibility("sched".equals(view) ? View.VISIBLE : View.GONE);

            if ("live".equals(view) && !liveLoaded && liveView != null) {
                liveLoaded = true;
                liveView.loadUrl(URL_LIVE);
            } else if ("sched".equals(view) && !schedLoaded && schedView != null) {
                schedLoaded = true;
                schedView.loadUrl(URL_SCHED);
            } else {
                WebView active = getActiveWebView();
                if (active != null) {
                    emitState(view, false, active.canGoBack(), active.getUrl());
                }
            }
            call.resolve();
        });
    }

    @PluginMethod
    public void hide(PluginCall call) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                overlayVisible = false;
                if (overlay != null) overlay.setVisibility(View.GONE);
                call.resolve();
            });
        } else {
            call.resolve();
        }
    }

    @PluginMethod
    public void reload(PluginCall call) {
        final String key = "sched".equals(call.getString("view", activeView)) ? "sched" : "live";
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                WebView wv = getWebView(key);
                if (wv != null) {
                    if (wv.getUrl() == null || wv.getUrl().isEmpty() || wv.getUrl().startsWith("data:")) {
                        wv.loadUrl(getHomeUrl(key));
                    } else {
                        wv.reload();
                    }
                }
                call.resolve();
            });
        } else {
            call.resolve();
        }
    }

    @PluginMethod
    public void goBack(PluginCall call) {
        final String key = "sched".equals(call.getString("view", activeView)) ? "sched" : "live";
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                WebView wv = getWebView(key);
                JSObject ret = new JSObject();
                boolean did = false;
                if (wv != null && wv.canGoBack()) {
                    wv.goBack();
                    did = true;
                }
                ret.put("ok", did);
                call.resolve(ret);
            });
        } else {
            JSObject ret = new JSObject();
            ret.put("ok", false);
            call.resolve(ret);
        }
    }

    @PluginMethod
    public void goHome(PluginCall call) {
        final String key = "sched".equals(call.getString("view", activeView)) ? "sched" : "live";
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                WebView wv = getWebView(key);
                if (wv != null) {
                    wv.loadUrl(getHomeUrl(key));
                }
                call.resolve();
            });
        } else {
            call.resolve();
        }
    }
}
