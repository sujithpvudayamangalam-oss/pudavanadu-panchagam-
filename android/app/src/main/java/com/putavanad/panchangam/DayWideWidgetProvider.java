package com.putavanad.panchangam;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.view.View;
import android.widget.RemoteViews;
import java.util.Calendar;

public class DayWideWidgetProvider extends AppWidgetProvider {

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
        String saka = data.getSakaDate(y, m0, d);
        int[] sun = data.getSunTimes(y, m0, d);
        String[] gu = PanchangamData.GU[wd].split("\\|");
        String ev = data.getEventSummary(y, m0, d);

        for (int id : appWidgetIds) {
            RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_day_wide);
            rv.setInt(R.id.ww_root, "setBackgroundResource", style.bgRes);
            rv.setInt(R.id.ww_divider, "setBackgroundColor", style.dividerColor);

            rv.setTextColor(R.id.ww_brand, style.textSecondary);
            rv.setTextColor(R.id.ww_day, isHol ? style.textHoliday : style.textPrimary);
            rv.setTextColor(R.id.ww_weekday, isHol ? style.textHoliday : style.textAccent);
            rv.setTextColor(R.id.ww_month_year, style.textPrimary);
            rv.setTextColor(R.id.ww_mal_date, style.textSecondary);
            rv.setTextColor(R.id.ww_panchang, style.textPrimary);
            rv.setTextColor(R.id.ww_saka, style.textSecondary);
            rv.setTextColor(R.id.ww_sun, style.textSecondary);
            rv.setTextColor(R.id.ww_rahu, style.textSecondary);
            rv.setTextColor(R.id.ww_events, style.textAccent);

            rv.setTextViewText(R.id.ww_day, String.valueOf(d));
            rv.setTextViewText(R.id.ww_weekday, PanchangamData.WD[wd]);
            rv.setTextViewText(R.id.ww_month_year, PanchangamData.MN[m0] + " " + y);
            rv.setTextViewText(R.id.ww_mal_date, mal[1] + " " + mal[0] + " " + mal[2]);
            rv.setTextViewText(R.id.ww_panchang, "★ " + pt);
            rv.setTextViewText(R.id.ww_saka, "ശകം: " + saka);
            rv.setTextViewText(R.id.ww_sun, "☀ " + PanchangamData.fmtTime(sun[0]) + "   ☾ " + PanchangamData.fmtTime(sun[1]));
            rv.setTextViewText(R.id.ww_rahu, "ഗു: " + gu[0] + "  രാ: " + gu[1]);

            if (ev.isEmpty()) {
                rv.setViewVisibility(R.id.ww_events, View.GONE);
            } else {
                rv.setViewVisibility(R.id.ww_events, View.VISIBLE);
                rv.setTextViewText(R.id.ww_events, ev);
            }

            rv.setOnClickPendingIntent(R.id.ww_root, WidgetStyleHelper.openAppIntent(ctx, 200 + id));
            mgr.updateAppWidget(id, rv);
        }
    }
}
