package com.putavanad.panchangam;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.widget.RemoteViews;
import java.util.Calendar;

public class MonthGridWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_PREV = "com.putavanad.panchangam.WIDGET_PREV_MONTH";
    public static final String ACTION_NEXT = "com.putavanad.panchangam.WIDGET_NEXT_MONTH";
    public static final String ACTION_TODAY = "com.putavanad.panchangam.WIDGET_RESET_MONTH";

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String act = intent != null ? intent.getAction() : null;
        if (ACTION_PREV.equals(act) || ACTION_NEXT.equals(act) || ACTION_TODAY.equals(act)) {
            int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                SharedPreferences prefs = ctx.getSharedPreferences(PanchangamData.PREFS_NAME, Context.MODE_PRIVATE);
                Calendar today = PanchangamData.todayIst();
                int curY = prefs.getInt("wm_y_" + id, today.get(Calendar.YEAR));
                int curM = prefs.getInt("wm_m_" + id, today.get(Calendar.MONTH));
                if (ACTION_TODAY.equals(act)) {
                    curY = today.get(Calendar.YEAR);
                    curM = today.get(Calendar.MONTH);
                } else {
                    int delta = ACTION_NEXT.equals(act) ? 1 : -1;
                    curM += delta;
                    if (curM < 0) { curM = 11; curY--; }
                    else if (curM > 11) { curM = 0; curY++; }
                    // Keep browsable range tidy around 2026-2028
                    if (curY < 2026) { curY = 2026; curM = 0; }
                    if (curY > 2028) { curY = 2028; curM = 11; }
                }
                prefs.edit().putInt("wm_y_" + id, curY).putInt("wm_m_" + id, curM).apply();
                updateSingle(ctx, AppWidgetManager.getInstance(ctx), id);
            }
        }
    }

    @Override
    public void onDeleted(Context ctx, int[] appWidgetIds) {
        SharedPreferences.Editor ed = ctx.getSharedPreferences(PanchangamData.PREFS_NAME, Context.MODE_PRIVATE).edit();
        for (int id : appWidgetIds) {
            ed.remove("wm_y_" + id).remove("wm_m_" + id);
        }
        ed.apply();
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateSingle(ctx, mgr, id);
        }
    }

    private static PendingIntent navIntent(Context ctx, String action, int widgetId, int reqCode) {
        Intent i = new Intent(ctx, MonthGridWidgetProvider.class);
        i.setAction(action);
        i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        return PendingIntent.getBroadcast(ctx, reqCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void updateSingle(Context ctx, AppWidgetManager mgr, int widgetId) {
        PanchangamData data = PanchangamData.load(ctx);
        WidgetStyleHelper style = WidgetStyleHelper.fromPrefs(ctx);
        SharedPreferences prefs = ctx.getSharedPreferences(PanchangamData.PREFS_NAME, Context.MODE_PRIVATE);
        Calendar today = PanchangamData.todayIst();
        int ty = today.get(Calendar.YEAR);
        int tm = today.get(Calendar.MONTH);
        int td = today.get(Calendar.DAY_OF_MONTH);

        int y = prefs.getInt("wm_y_" + widgetId, ty);
        int m0 = prefs.getInt("wm_m_" + widgetId, tm);

        int days = PanchangamData.daysInMonth(y, m0);
        int firstW = PanchangamData.firstWeekday(y, m0);

        String[] malStart = data.getMalDate(y, m0, 1);
        String[] malEnd = data.getMalDate(y, m0, days);
        String kvLabel = malStart[2].equals(malEnd[2]) ? malStart[2] : (malStart[2] + "–" + malEnd[2]);
        String mmLabel = malStart[0].equals(malEnd[0]) ? malStart[0] : (malStart[0] + " – " + malEnd[0]);

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_month_grid);
        rv.setInt(R.id.wm_root, "setBackgroundResource", style.bgRes);
        rv.setTextViewText(R.id.wm_title, PanchangamData.MN[m0] + " " + y);
        rv.setTextViewText(R.id.wm_sub, kvLabel + " " + mmLabel);
        rv.setTextColor(R.id.wm_title, style.textPrimary);
        rv.setTextColor(R.id.wm_sub, style.textSecondary);
        rv.setTextColor(R.id.wm_prev, style.textPrimary);
        rv.setTextColor(R.id.wm_next, style.textPrimary);
        rv.setInt(R.id.wm_prev, "setBackgroundResource", style.navBtnBg);
        rv.setInt(R.id.wm_next, "setBackgroundResource", style.navBtnBg);

        for (int w = 0; w < 7; w++) {
            int whId = ctx.getResources().getIdentifier("wh_" + w, "id", ctx.getPackageName());
            if (whId != 0) rv.setTextColor(whId, w == 0 ? style.textHoliday : style.textSecondary);
        }

        rv.setOnClickPendingIntent(R.id.wm_prev, navIntent(ctx, ACTION_PREV, widgetId, 3000 + widgetId * 3));
        rv.setOnClickPendingIntent(R.id.wm_next, navIntent(ctx, ACTION_NEXT, widgetId, 3001 + widgetId * 3));
        rv.setOnClickPendingIntent(R.id.wm_title_wrap, WidgetStyleHelper.openAppIntent(ctx, 3002 + widgetId * 3));

        for (int i = 0; i < 42; i++) {
            int mcId = ctx.getResources().getIdentifier("mc_" + i, "id", ctx.getPackageName());
            int mgId = ctx.getResources().getIdentifier("mg_" + i, "id", ctx.getPackageName());
            int mmId = ctx.getResources().getIdentifier("mm_" + i, "id", ctx.getPackageName());
            int mdId = ctx.getResources().getIdentifier("md_" + i, "id", ctx.getPackageName());
            if (mcId == 0 || mgId == 0 || mmId == 0 || mdId == 0) continue;

            int day = i - firstW + 1;
            if (day < 1 || day > days) {
                rv.setViewVisibility(mgId, View.INVISIBLE);
                rv.setViewVisibility(mmId, View.INVISIBLE);
                rv.setViewVisibility(mdId, View.INVISIBLE);
                rv.setInt(mcId, "setBackgroundColor", Color.TRANSPARENT);
            } else {
                boolean isToday = (y == ty && m0 == tm && day == td);
                boolean isHol = data.isHoliday(y, m0, day);
                boolean hasDot = data.hasEventDot(y, m0, day);
                String[] md = data.getMalDate(y, m0, day);

                rv.setViewVisibility(mgId, View.VISIBLE);
                rv.setViewVisibility(mmId, View.VISIBLE);
                rv.setTextViewText(mgId, String.valueOf(day));
                rv.setTextViewText(mmId, md[1]);

                if (isToday) {
                    rv.setInt(mcId, "setBackgroundResource", R.drawable.widget_today_pill);
                    rv.setTextColor(mgId, Color.WHITE);
                    rv.setTextColor(mmId, Color.parseColor("#E6FFFFFF"));
                } else {
                    rv.setInt(mcId, "setBackgroundColor", Color.TRANSPARENT);
                    rv.setTextColor(mgId, isHol ? style.textHoliday : style.textPrimary);
                    rv.setTextColor(mmId, style.textSecondary);
                }

                if (hasDot) {
                    rv.setViewVisibility(mdId, View.VISIBLE);
                    rv.setTextViewText(mdId, "•");
                    rv.setTextColor(mdId, isToday ? Color.WHITE : style.textAccent);
                } else {
                    rv.setViewVisibility(mdId, View.INVISIBLE);
                }
            }
        }

        // Hide 6th row if completely empty to give more breathing room
        boolean needRow6 = (firstW + days) > 35;
        int mr5Id = ctx.getResources().getIdentifier("mr_5", "id", ctx.getPackageName());
        if (mr5Id != 0) rv.setViewVisibility(mr5Id, needRow6 ? View.VISIBLE : View.GONE);

        mgr.updateAppWidget(widgetId, rv);
    }
}
