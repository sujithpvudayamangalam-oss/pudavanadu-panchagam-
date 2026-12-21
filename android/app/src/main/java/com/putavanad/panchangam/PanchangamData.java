package com.putavanad.panchangam;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

public class PanchangamData {
    public static final String PREFS_NAME = "pp_widget";
    public static final String KEY_PU = "pu";
    public static final String KEY_XS = "xs";
    public static final String KEY_MY = "my";
    public static final String KEY_OVR = "ovr";
    public static final String KEY_BG = "bg_style";
    public static final String KEY_TC = "text_color";

    public static final String[] MN = {
        "ജനുവരി", "ഫെബ്രുവരി", "മാർച്ച്", "ഏപ്രിൽ", "മെയ്", "ജൂൺ",
        "ജൂലായ്", "ഓഗസ്റ്റ്", "സെപ്തംബർ", "ഒക്ടോബർ", "നവംബർ", "ഡിസംബർ"
    };
    public static final String[] WD = {
        "ഞായർ", "തിങ്കൾ", "ചൊവ്വ", "ബുധൻ", "വ്യാഴം", "വെള്ളി", "ശനി"
    };
    public static final String[] GU = {
        "3–4.30 pm|4.30–6 pm",
        "1.30–3 pm|7.30–9 am",
        "12–1.30 pm|3–4.30 pm",
        "10.30–12|12–1.30 pm",
        "9–10.30 am|1.30–3 pm",
        "7.30–9 am|10.30–12",
        "6–7.30 am|9–10.30 am"
    };
    public static final String[] NK = {
        "അശ്വതി", "ഭരണി", "കാർത്തിക", "രോഹിണി", "മകയിരം", "തിരുവാതിര",
        "പുണർതം", "പൂയം", "ആയില്യം", "മകം", "പൂരം", "ഉത്രം", "അത്തം",
        "ചിത്ര", "ചോതി", "വിശാഖം", "അനിഴം", "തൃക്കേട്ട", "മൂലം", "പൂരാടം",
        "ഉത്രാടം", "തിരുവോണം", "അവിട്ടം", "ചതയം", "പൂരുരുട്ടാതി", "ഉത്രട്ടാതി", "രേവതി"
    };
    public static final String[] TN = {
        "പ്രതിപദം", "ദ്വിതീയ", "തൃതീയ", "ചതുർത്ഥി", "പഞ്ചമി", "ഷഷ്ഠി", "സപ്തമി",
        "അഷ്ടമി", "നവമി", "ദശമി", "ഏകാദശി", "ദ്വാദശി", "ത്രയോദശി", "ചതുർദശി"
    };
    // 2027 Malayalam month transitions: {name, monthIdx0, gregDay, malStartDay}
    private static final Object[][] MM = {
        {"ധനു", 0, 1, 16}, {"മകരം", 0, 15, 1}, {"കുംഭം", 1, 14, 1}, {"മീനം", 2, 16, 1},
        {"മേടം", 3, 15, 1}, {"ഇടവം", 4, 16, 1}, {"മിഥുനം", 5, 16, 1}, {"കർക്കടകം", 6, 17, 1},
        {"ചിങ്ങം", 7, 18, 1}, {"കന്നി", 8, 18, 1}, {"തുലാം", 9, 18, 1}, {"വൃശ്ചികം", 10, 17, 1},
        {"ധനു", 11, 17, 1}
    };
    private static final String[] HL = {
        "0-2", "0-26", "2-10", "3-1", "3-14", "3-15", "4-1", "4-17",
        "7-2", "7-15", "7-24", "8-12", "8-13", "8-14", "8-15", "8-22",
        "9-2", "9-10", "9-28", "10-1", "11-25"
    };
    // Saka month starts around 2026-2027
    private static final Object[][] SS = {
        {2026, 11, 22, "പൗഷം"}, {2027, 0, 21, "മാഘം"}, {2027, 1, 20, "ഫാൽഗുനം"},
        {2027, 2, 22, "ചൈത്രം"}, {2027, 3, 21, "വൈശാഖം"}, {2027, 4, 22, "ജ്യേഷ്ഠം"},
        {2027, 5, 22, "ആഷാഢം"}, {2027, 6, 23, "ശ്രാവണം"}, {2027, 7, 23, "ഭാദ്രം"},
        {2027, 8, 23, "ആശ്വിനം"}, {2027, 9, 23, "കാർത്തിക"}, {2027, 10, 22, "ആഗ്രഹായണം"},
        {2027, 11, 22, "പൗഷം"}
    };
    private static final int[][] SUNP = {
        {0,1,414,1091},{0,15,417,1098},{0,31,418,1107},{1,1,418,1107},{1,15,414,1112},{1,28,408,1114},
        {2,1,408,1114},{2,15,401,1117},{2,31,389,1117},{3,1,389,1117},{3,15,381,1118},{3,30,373,1119},
        {4,1,372,1118},{4,15,368,1121},{4,31,366,1125},{5,1,367,1127},{5,15,367,1130},{5,30,371,1134},
        {6,1,371,1134},{6,15,375,1135},{6,31,379,1132},{7,1,379,1132},{7,15,381,1125},{7,31,382,1118},
        {8,1,382,1117},{8,15,382,1107},{8,30,382,1097},{9,1,382,1097},{9,15,383,1088},{9,31,385,1080},
        {10,1,385,1080},{10,15,391,1078},{10,30,397,1077},{11,1,397,1077},{11,15,406,1083},{11,31,413,1090}
    };

    private static volatile JSONObject cachedData;
    private JSONObject data;
    private JSONArray puArr;
    private JSONArray xsArr;
    private JSONArray myArr;

    public static PanchangamData load(Context ctx) {
        if (cachedData == null) {
            synchronized (PanchangamData.class) {
                if (cachedData == null) {
                    try (InputStream is = ctx.getAssets().open("cal_data.json");
                         ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
                        cachedData = new JSONObject(bos.toString(StandardCharsets.UTF_8.name()));
                    } catch (Exception e) {
                        cachedData = new JSONObject();
                    }
                }
            }
        }
        PanchangamData pd = new PanchangamData();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        JSONObject working = cachedData;
        String ovrRaw = prefs.getString(KEY_OVR, null);
        if (ovrRaw != null && ovrRaw.length() > 2) {
            try {
                JSONObject ovr = new JSONObject(ovrRaw);
                JSONObject copy = new JSONObject(cachedData.toString());
                String[] secs = {"HS", "SP", "VS", "TE", "HO", "NK", "TH", "NZ", "SU"};
                for (String sec : secs) {
                    if (ovr.has(sec) && !ovr.isNull(sec)) {
                        copy.put(sec, ovr.getJSONObject(sec));
                    }
                }
                working = copy;
            } catch (Exception ignored) {}
        }
        pd.data = working;
        pd.puArr = parseArray(prefs.getString(KEY_PU, null), pd.data.optJSONArray("PU"));
        pd.xsArr = parseArray(prefs.getString(KEY_XS, null), pd.data.optJSONArray("XS"));
        pd.myArr = parseArray(prefs.getString(KEY_MY, null), new JSONArray());
        return pd;
    }

    private static JSONArray parseArray(String raw, JSONArray fallback) {
        if (raw != null) {
            try {
                return new JSONArray(raw);
            } catch (Exception ignored) {}
        }
        return fallback != null ? fallback : new JSONArray();
    }

    public static Calendar todayIst() {
        return Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
    }

    private static long utcDays(int y, int m0, int d) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.clear();
        c.set(y, m0, d, 0, 0, 0);
        return Math.round(c.getTimeInMillis() / 86400000.0);
    }

    private static double sn(double deg) {
        return Math.sin(deg * Math.PI / 180.0);
    }

    private static double[] moonSun(int y, int m0, int d) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.clear();
        c.set(y, m0, d, 0, 48, 0); // ~06:18 IST
        double j = c.getTimeInMillis() / 86400000.0 + 2440587.5;
        double T = (j - 2451545.0) / 36525.0;
        double L = 218.3164477 + 481267.88123421 * T;
        double D = 297.8501921 + 445267.1114034 * T;
        double M = 357.5291092 + 35999.0502909 * T;
        double P = 134.9633964 + 477198.8675055 * T;
        double F = 93.272095 + 483202.0175233 * T;
        double ln = L + 6.288774 * sn(P) + 1.274027 * sn(2 * D - P) + 0.658314 * sn(2 * D)
                + 0.213618 * sn(2 * P) - 0.185116 * sn(M) - 0.114332 * sn(2 * F)
                + 0.058793 * sn(2 * D - 2 * P) + 0.057066 * sn(2 * D - M - P)
                + 0.053322 * sn(2 * D + P) + 0.045758 * sn(2 * D - M)
                - 0.040923 * sn(M - P) - 0.03472 * sn(D) - 0.030383 * sn(M + P);
        double su = 280.46646 + 36000.76983 * T + (1.914602 - 0.004817 * T) * sn(M) + 0.019993 * sn(2 * M);
        return new double[]{ln, su};
    }

    private static double norm360(double x) {
        double r = x % 360.0;
        return r < 0 ? r + 360.0 : r;
    }

    public static String fmtNazhika(double v) {
        int w = (int) Math.floor(v);
        int f = (int) Math.round((v - w) * 8.0);
        if (f == 8) { w++; f = 0; }
        String[] fr = {"", "⅛", "¼", "⅜", "½", "⅝", "¾", "⅞"};
        return w + fr[Math.max(0, Math.min(7, f))];
    }

    public static String fmtTime(int mins) {
        int q = mins / 60;
        int n = mins % 60;
        int h12 = q > 12 ? q - 12 : (q == 0 ? 12 : q);
        return h12 + ":" + (n < 10 ? "0" : "") + n + (q >= 12 ? " pm" : " am");
    }

    public String[] getMalDate(int y, int m0, int d) {
        if (y == 2027) {
            long target = utcDays(2027, m0, d);
            Object[] base = MM[0];
            for (Object[] row : MM) {
                if (utcDays(2027, (int) row[1], (int) row[2]) <= target) base = row;
            }
            int md = (int) (target - utcDays(2027, (int) base[1], (int) base[2])) + (int) base[3];
            int kv = target < utcDays(2027, 7, 18) ? 1202 : 1203;
            return new String[]{(String) base[0], String.valueOf(md), String.valueOf(kv)};
        }
        // Fallback approximation for late 2026 / adjacent years
        long target = utcDays(y, m0, d);
        if (y == 2026 && m0 == 11 && d >= 16) {
            return new String[]{"ധനു", String.valueOf(d - 15), "1202"};
        }
        // Approximate by projecting day-of-year against 2027 Malayalam calendar
        int refDay = Math.min(d, daysInMonth(2027, m0));
        long refTarget = utcDays(2027, m0, refDay);
        Object[] base = MM[0];
        for (Object[] row : MM) {
            if (utcDays(2027, (int) row[1], (int) row[2]) <= refTarget) base = row;
        }
        int md = (int) (refTarget - utcDays(2027, (int) base[1], (int) base[2])) + (int) base[3];
        int kv = (y < 2027) ? 1202 : (target < utcDays(y, 7, 17) ? y - 825 : y - 824);
        return new String[]{(String) base[0], String.valueOf(md), String.valueOf(kv)};
    }

    public String getSakaDate(int y, int m0, int d) {
        long target = utcDays(y, m0, d);
        Object[] base = SS[0];
        if (target >= utcDays(2026, 11, 22) && target <= utcDays(2027, 11, 31)) {
            for (Object[] row : SS) {
                if (utcDays((int) row[0], (int) row[1], (int) row[2]) <= target) base = row;
            }
            int sd = (int) (target - utcDays((int) base[0], (int) base[1], (int) base[2])) + 1;
            int sy = target < utcDays(2027, 2, 22) ? 1948 : 1949;
            return sd + " " + base[3] + " " + sy;
        }
        return "ശകവർഷം " + (m0 < 2 || (m0 == 2 && d < 22) ? y - 79 : y - 78);
    }

    public String getNakshatraThithi(int y, int m0, int d, boolean includeNazhika) {
        String key = m0 + "-" + d;
        String nkName = null, thName = null;
        String nkNz = "", thNz = "";
        if (y == 2027) {
            JSONObject pdObj = data.optJSONObject("PD");
            if (pdObj != null && pdObj.has(key)) {
                JSONArray p = pdObj.optJSONArray(key);
                if (p != null && p.length() >= 2) {
                    JSONArray nka = p.optJSONArray(0);
                    JSONArray tha = p.optJSONArray(1);
                    if (nka != null && nka.length() > 0) {
                        JSONArray first = nka.optJSONArray(0);
                        if (first != null) {
                            nkName = first.optString(0, null);
                            if (includeNazhika && !first.isNull(1)) nkNz = " (" + fmtNazhika(first.optDouble(1)) + ")";
                        }
                    }
                    if (tha != null && tha.length() > 0) {
                        JSONArray first = tha.optJSONArray(0);
                        if (first != null) {
                            thName = first.optString(0, null);
                            if (includeNazhika && !first.isNull(1)) thNz = " (" + fmtNazhika(first.optDouble(1)) + ")";
                        }
                    }
                }
            }
            JSONObject nzObj = data.optJSONObject("NZ");
            if (includeNazhika && nzObj != null && nzObj.has(key)) {
                JSONArray z = nzObj.optJSONArray(key);
                if (z != null) {
                    if (!z.isNull(0)) nkNz = " (" + fmtNazhika(z.optDouble(0)) + ")";
                    if (!z.isNull(1)) thNz = " (" + fmtNazhika(z.optDouble(1)) + ")";
                }
            }
            JSONObject nkOvr = data.optJSONObject("NK");
            if (nkOvr != null && nkOvr.has(key)) nkName = nkOvr.optString(key);
            JSONObject thOvr = data.optJSONObject("TH");
            if (thOvr != null && thOvr.has(key)) thName = thOvr.optString(key);
        }
        if (nkName == null || thName == null) {
            double[] a = moonSun(y, m0, d);
            int ni = (int) Math.floor(norm360(a[0] - 24.24) / (360.0 / 27.0));
            int ti = (int) Math.floor(norm360(a[0] - a[1]) / 12.0);
            if (nkName == null) nkName = NK[Math.max(0, Math.min(26, ni))];
            if (thName == null) thName = ti == 14 ? "പൗർണ്ണമി" : (ti == 29 ? "അമാവാസി" : TN[Math.max(0, Math.min(13, ti % 15))]);
        }
        return nkName + nkNz + " · " + thName + thNz;
    }

    public int[] getSunTimes(int y, int m0, int d) {
        String key = m0 + "-" + d;
        long target = utcDays(2027, m0, Math.min(d, daysInMonth(2027, m0)));
        int[] a = SUNP[0], b = SUNP[SUNP.length - 1];
        long ta = utcDays(2027, a[0], a[1]), tb = utcDays(2027, b[0], b[1]);
        for (int[] row : SUNP) {
            long t = utcDays(2027, row[0], row[1]);
            if (t <= target) { a = row; ta = t; }
            if (t >= target) { b = row; tb = t; break; }
        }
        double f = ta == tb ? 0.0 : (double) (target - ta) / (tb - ta);
        int sr = (int) Math.round(a[2] + (b[2] - a[2]) * f);
        int ss = (int) Math.round(a[3] + (b[3] - a[3]) * f);
        if (y == 2027) {
            JSONObject suObj = data.optJSONObject("SU");
            if (suObj != null && suObj.has(key)) {
                JSONArray o = suObj.optJSONArray(key);
                if (o != null) {
                    if (!o.isNull(0)) sr = o.optInt(0, sr);
                    if (!o.isNull(1)) ss = o.optInt(1, ss);
                }
            }
        }
        return new int[]{sr, ss};
    }

    public boolean isHoliday(int y, int m0, int d) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(y, m0, d);
        int w = c.get(Calendar.DAY_OF_WEEK) - 1; // 0 = Sun, 6 = Sat
        if (y == 2027) {
            String key = m0 + "-" + d;
            JSONObject ho = data.optJSONObject("HO");
            if (ho != null && ho.has(key)) return ho.optInt(key) == 1;
            for (String h : HL) if (h.equals(key)) return true;
        }
        return w == 0 || (w == 6 && ((d >= 8 && d <= 14) || (d >= 22 && d <= 28)));
    }

    public boolean hasEventDot(int y, int m0, int d) {
        String key = m0 + "-" + d;
        if (y == 2027) {
            if (nonEmpty(data.optJSONObject("HS"), key)) return true;
            if (nonEmpty(data.optJSONObject("SP"), key)) return true;
            if (nonEmpty(data.optJSONObject("TE"), key)) return true;
        }
        return hasInArray(puArr, m0 + 1, d) || hasInArray(xsArr, m0 + 1, d) || hasInArray(myArr, m0 + 1, d);
    }

    public String getEventSummary(int y, int m0, int d) {
        List<String> items = new ArrayList<>();
        String key = m0 + "-" + d;
        if (y == 2027) {
            addJsonStr(items, "", data.optJSONObject("HS"), key);
            addJsonStr(items, "", data.optJSONObject("SP"), key);
            addJsonStr(items, "🪔 ", data.optJSONObject("TE"), key);
        }
        addArrItems(items, "🌾 ", puArr, m0 + 1, d);
        addArrItems(items, "🏯 ", xsArr, m0 + 1, d);
        addArrItems(items, "👤 ", myArr, m0 + 1, d);
        if (items.isEmpty()) {
            if (y == 2027) {
                String vs = optNonEmpty(data.optJSONObject("VS"), key);
                if (vs != null) return vs;
            }
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, items.size()); i++) {
            if (i > 0) sb.append(" · ");
            sb.append(items.get(i));
        }
        return sb.toString();
    }

    private static boolean nonEmpty(JSONObject obj, String key) {
        String s = optNonEmpty(obj, key);
        return s != null && !s.isEmpty();
    }

    private static String optNonEmpty(JSONObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) return null;
        String s = obj.optString(key, "").trim();
        return s.isEmpty() ? null : s;
    }

    private static void addJsonStr(List<String> out, String prefix, JSONObject obj, String key) {
        String s = optNonEmpty(obj, key);
        if (s != null) {
            String first = s.split("[,\\n]")[0].trim();
            if (!first.isEmpty()) out.add(prefix + first);
        }
    }

    private static boolean hasInArray(JSONArray arr, int m1, int d) {
        for (int i = 0; i < arr.length(); i++) {
            JSONObject e = arr.optJSONObject(i);
            if (e != null && e.optInt("m") == m1 && e.optInt("d") == d) return true;
        }
        return false;
    }

    private static void addArrItems(List<String> out, String prefix, JSONArray arr, int m1, int d) {
        for (int i = 0; i < arr.length(); i++) {
            JSONObject e = arr.optJSONObject(i);
            if (e != null && e.optInt("m") == m1 && e.optInt("d") == d) {
                String n = e.optString("n", "").trim();
                if (!n.isEmpty()) out.add(prefix + n);
            }
        }
    }

    public static int daysInMonth(int y, int m0) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(y, m0, 1);
        return c.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    public static int firstWeekday(int y, int m0) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(y, m0, 1);
        return c.get(Calendar.DAY_OF_WEEK) - 1; // 0 = Sun
    }
}
