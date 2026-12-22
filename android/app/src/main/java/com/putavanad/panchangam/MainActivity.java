package com.putavanad.panchangam;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import androidx.activity.OnBackPressedCallback;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(PanchangamWidgetPlugin.class);
        registerPlugin(TrainWebViewPlugin.class);
        registerPlugin(BusWebViewPlugin.class);
        registerPlugin(NewsPlugin.class);
        super.onCreate(savedInstanceState);
        if (getBridge() != null && getBridge().getWebView() != null) {
            WebView wv = getBridge().getWebView();
            WebSettings ws = wv.getSettings();
            // Prevent Android WebView's default 8px minimumFontSize and system textZoom
            // from blowing up compact Malayalam captions inside calendar cells.
            ws.setMinimumFontSize(1);
            ws.setMinimumLogicalFontSize(1);
            ws.setTextZoom(100);
        }
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (TrainWebViewPlugin.handleBackPress() || BusWebViewPlugin.handleBackPress()) {
                    return;
                }
                if (BusWebViewPlugin.isVisible() && getBridge() != null && getBridge().getWebView() != null) {
                    getBridge().getWebView().evaluateJavascript("if(typeof nv==='function')nv(1);", null);
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        });
    }
}
