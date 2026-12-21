package com.putavanad.panchangam;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;

public class WidgetStyleHelper {
    public final int bgRes;
    public final int textPrimary;
    public final int textSecondary;
    public final int textAccent;
    public final int textHoliday;
    public final int dividerColor;
    public final int navBtnBg;
    public final boolean isDarkText;

    private WidgetStyleHelper(int bgRes, boolean isDarkText) {
        this.bgRes = bgRes;
        this.isDarkText = isDarkText;
        if (isDarkText) {
            this.textPrimary = Color.parseColor("#FF1A1A1A");
            this.textSecondary = Color.parseColor("#C4222222");
            this.textAccent = Color.parseColor("#FF8F1D1D");
            this.textHoliday = Color.parseColor("#FFC62828");
            this.dividerColor = Color.parseColor("#44000000");
            this.navBtnBg = R.drawable.widget_bg_light30;
        } else {
            this.textPrimary = Color.parseColor("#FFFFFFFF");
            this.textSecondary = Color.parseColor("#D9FFFFFF");
            this.textAccent = Color.parseColor("#FFFFD54F");
            this.textHoliday = Color.parseColor("#FFFF7A6E");
            this.dividerColor = Color.parseColor("#44FFFFFF");
            this.navBtnBg = R.drawable.widget_nav_btn;
        }
    }

    public static WidgetStyleHelper fromPrefs(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PanchangamData.PREFS_NAME, Context.MODE_PRIVATE);
        String bg = prefs.getString(PanchangamData.KEY_BG, "clear");
        String tc = prefs.getString(PanchangamData.KEY_TC, "white");
        int res;
        switch (bg) {
            case "dark25": res = R.drawable.widget_bg_dark25; break;
            case "dark45": res = R.drawable.widget_bg_dark45; break;
            case "maroon35": res = R.drawable.widget_bg_maroon35; break;
            case "light30": res = R.drawable.widget_bg_light30; break;
            default: res = R.drawable.widget_bg_clear; break;
        }
        return new WidgetStyleHelper(res, "black".equals(tc));
    }

    public static PendingIntent openAppIntent(Context ctx, int reqCode) {
        Intent i = new Intent(ctx, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(ctx, reqCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static void refreshAllWidgets(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        Class<?>[] providers = {
            DaySmallWidgetProvider.class,
            DayWideWidgetProvider.class,
            MonthGridWidgetProvider.class
        };
        for (Class<?> cls : providers) {
            int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, cls));
            if (ids != null && ids.length > 0) {
                Intent i = new Intent(ctx, cls);
                i.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
                i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
                ctx.sendBroadcast(i);
            }
        }
    }
}
