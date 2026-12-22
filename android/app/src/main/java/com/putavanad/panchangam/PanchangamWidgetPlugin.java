package com.putavanad.panchangam;

import android.content.Context;
import android.content.SharedPreferences;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "PanchangamWidget")
public class PanchangamWidgetPlugin extends Plugin {

    @PluginMethod
    public void syncData(PluginCall call) {
        Context ctx = getContext();
        SharedPreferences.Editor ed = ctx.getSharedPreferences(PanchangamData.PREFS_NAME, Context.MODE_PRIVATE).edit();
        if (call.hasOption("pu")) ed.putString(PanchangamData.KEY_PU, call.getString("pu", "[]"));
        if (call.hasOption("xs")) ed.putString(PanchangamData.KEY_XS, call.getString("xs", "[]"));
        if (call.hasOption("my")) ed.putString(PanchangamData.KEY_MY, call.getString("my", "[]"));
        if (call.hasOption("ovr")) ed.putString(PanchangamData.KEY_OVR, call.getString("ovr", "{}"));
        ed.apply();
        WidgetStyleHelper.refreshAllWidgets(ctx);
        JSObject ret = new JSObject();
        ret.put("ok", true);
        call.resolve(ret);
    }

    @PluginMethod
    public void setWidgetStyle(PluginCall call) {
        Context ctx = getContext();
        SharedPreferences.Editor ed = ctx.getSharedPreferences(PanchangamData.PREFS_NAME, Context.MODE_PRIVATE).edit();
        if (call.hasOption("bg")) ed.putString(PanchangamData.KEY_BG, call.getString("bg", "dark25"));
        if (call.hasOption("tc")) ed.putString(PanchangamData.KEY_TC, call.getString("tc", "white"));
        ed.apply();
        WidgetStyleHelper.refreshAllWidgets(ctx);
        JSObject ret = new JSObject();
        ret.put("ok", true);
        call.resolve(ret);
    }

    @PluginMethod
    public void getWidgetStyle(PluginCall call) {
        Context ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences(PanchangamData.PREFS_NAME, Context.MODE_PRIVATE);
        JSObject ret = new JSObject();
        ret.put("bg", prefs.getString(PanchangamData.KEY_BG, "dark25"));
        ret.put("tc", prefs.getString(PanchangamData.KEY_TC, "white"));
        call.resolve(ret);
    }
}
