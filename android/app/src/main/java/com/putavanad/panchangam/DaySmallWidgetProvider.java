package com.putavanad.panchangam;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.graphics.Color;
import android.widget.RemoteViews;
import java.util.Calendar;

public class DaySmallWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] appWidgetIds) {
        PanchangamData data = PanchangamData.load(ctx);
        WidgetStyleHelper style = WidgetStyleHelper.fromPrefs(ctx);
        Calendar cal = PanchangamData.todayIst();
        int y = cal.get(Calendar.YEAR);
        int m0 = cal.get(Calendar.MONTH);
        int d = cal.get(Calendar.DAY_OF_MONTH);
        int wd = cal.get(Calendar.DAY_OF_WEEK) - 1;
        String[] mal = data.getMalDate(y, m0, d);
        boolean isHol = data.isHoliday(y, m0, d);
        String pt = data.getNakshatraThithi(y, m0, d, true);
        String nkLine = pt;
        String thLine = "";
        int sep = pt.indexOf(" · ");
        if (sep >= 0) {
            nkLine = pt.substring(0, sep).trim();
            thLine = pt.substring(sep + 3).trim();
        }

        for (int id : appWidgetIds) {
            RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_day_small);

            // Top & bottom pieces share the user's selected transparent style; middle piece is dark-orange ribbon.
            rv.setInt(R.id.ws_top_card, "setBackgroundResource", style.bgRes);
            rv.setInt(R.id.ws_bot_card, "setBackgroundResource", style.bgRes);
            rv.setInt(R.id.ws_mid_card, "setBackgroundResource", R.drawable.widget_bg_orange_band);

            rv.setTextColor(R.id.ws_month_year, style.textPrimary);
            rv.setTextColor(R.id.ws_mal_date, style.textSecondary);
            rv.setTextColor(R.id.ws_weekday, Color.WHITE);
            rv.setTextColor(R.id.ws_mal_num, Color.parseColor("#FFFFE082"));
            rv.setTextColor(R.id.ws_day, isHol ? style.textHoliday : style.textPrimary);
            rv.setTextColor(R.id.ws_panchang_nk, style.textPrimary);
            rv.setTextColor(R.id.ws_panchang_th, style.textSecondary);

            rv.setTextViewText(R.id.ws_month_year, PanchangamData.MN[m0] + " " + y);
            rv.setTextViewText(R.id.ws_mal_date, mal[2] + " " + mal[0]);
            rv.setTextViewText(R.id.ws_weekday, PanchangamData.WD[wd]);
            rv.setTextViewText(R.id.ws_mal_num, mal[0] + " " + mal[1]);
            rv.setTextViewText(R.id.ws_day, String.valueOf(d));
            rv.setTextViewText(R.id.ws_panchang_nk, nkLine);
            rv.setTextViewText(R.id.ws_panchang_th, thLine);

            rv.setOnClickPendingIntent(R.id.ws_root, WidgetStyleHelper.openAppIntent(ctx, 100 + id));
            mgr.updateAppWidget(id, rv);
        }
    }
}
