package com.putavanad.panchangam;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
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
        String pt = data.getNakshatraThithi(y, m0, d, false);

        for (int id : appWidgetIds) {
            RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_day_small);
            rv.setInt(R.id.ws_root, "setBackgroundResource", style.bgRes);
            rv.setTextColor(R.id.ws_brand, style.textSecondary);
            rv.setTextColor(R.id.ws_weekday, isHol ? style.textHoliday : style.textAccent);
            rv.setTextColor(R.id.ws_day, isHol ? style.textHoliday : style.textPrimary);
            rv.setTextColor(R.id.ws_month_year, style.textPrimary);
            rv.setTextColor(R.id.ws_mal_date, style.textSecondary);
            rv.setTextColor(R.id.ws_panchang, style.textSecondary);

            rv.setTextViewText(R.id.ws_weekday, PanchangamData.WD[wd]);
            rv.setTextViewText(R.id.ws_day, String.valueOf(d));
            rv.setTextViewText(R.id.ws_month_year, PanchangamData.MN[m0] + " " + y);
            rv.setTextViewText(R.id.ws_mal_date, mal[1] + " " + mal[0] + " " + mal[2]);
            rv.setTextViewText(R.id.ws_panchang, pt);

            rv.setOnClickPendingIntent(R.id.ws_root, WidgetStyleHelper.openAppIntent(ctx, 100 + id));
            mgr.updateAppWidget(id, rv);
        }
    }
}
