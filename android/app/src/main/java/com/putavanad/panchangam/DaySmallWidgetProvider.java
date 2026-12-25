package com.putavanad.panchangam;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;

public class DaySmallWidgetProvider extends AppWidgetProvider {

    private static final String PREFS = "pp_widget_msg_prefs";
    private static final String KEY_MSG = "widget_msg";
    private static final String SHEET_URL =
        "https://script.google.com/macros/s/AKfycbwAGBWPIiW1-bjEXlO6zm4hHfC04oSjQ8bZMLxkVzRrRXcpbj1QIOFspulZG_jko4dM/exec";

    @Override
    public void onUpdate(final Context ctx, final AppWidgetManager mgr, final int[] appWidgetIds) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String cachedMsg = sp.getString(KEY_MSG, "");
        renderWidgets(ctx, mgr, appWidgetIds, cachedMsg);

        new Thread(new Runnable() {
            @Override
            public void run() {
                String fetched = fetchWidgetMessage();
                if (fetched != null) {
                    String clean = fetched.trim();
                    ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit().putString(KEY_MSG, clean).apply();
                    renderWidgets(ctx, mgr, appWidgetIds, clean);
                }
            }
        }).start();
    }

    private static void renderWidgets(Context ctx, AppWidgetManager mgr, int[] appWidgetIds, String msg) {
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
        String cleanMsg = msg == null ? "" : msg.trim();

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

            if (cleanMsg.isEmpty() || cleanMsg.equals("പുടവനാട് പഞ്ചാംഗം — ഇന്നത്തെ വിശേഷങ്ങൾ")) {
                rv.setTextViewText(R.id.ws_widget_msg, "");
                rv.setViewVisibility(R.id.ws_widget_msg, View.GONE);
                rv.setViewVisibility(R.id.ws_widget_default, View.VISIBLE);
            } else {
                rv.setTextViewText(R.id.ws_widget_msg, cleanMsg);
                rv.setViewVisibility(R.id.ws_widget_msg, View.VISIBLE);
                rv.setViewVisibility(R.id.ws_widget_default, View.GONE);
            }

            rv.setOnClickPendingIntent(R.id.ws_root, WidgetStyleHelper.openAppIntent(ctx, 100 + id));
            mgr.updateAppWidget(id, rv);
        }
    }

    private static String fetchWidgetMessage() {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(SHEET_URL + "?action=widget&t=" + System.currentTimeMillis());
            conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setUseCaches(false);
            conn.setRequestMethod("GET");
            if (conn.getResponseCode() != 200) return null;
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            String body = sb.toString().trim();
            if (body.startsWith("{")) {
                JSONObject jo = new JSONObject(body);
                return jo.optString("message", "");
            }
            return body;
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
