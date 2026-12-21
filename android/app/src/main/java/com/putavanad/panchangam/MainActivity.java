package com.putavanad.panchangam;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(PanchangamWidgetPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
