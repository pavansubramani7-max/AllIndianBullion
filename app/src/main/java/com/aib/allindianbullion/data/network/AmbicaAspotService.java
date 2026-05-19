package com.aib.allindianbullion.data.network;

import android.util.Log;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * AmbicaAspotService — scrapes www.ambicaaspot.com
 *
 * Live products parsed (exact as shown on site):
 *
 * GOLD PRODUCTS (BUY / SELL):
 *   999 IMP GOLD 1KG today       161600 / 163353
 *   999 IMP GOLD 200GMS today    161393 / 163377
 *   IND GOLD[999] 1KG tom        160774 / 163094
 *   IND GOLD[999] 200GMS tom     160774 / 163120
 *   995 GOLD BAR 1KG             160305 / 161439
 *   GOLD MKT                     152320 / 152217
 *
 * SILVER PRODUCTS (BUY / SELL):
 *   SILVER{999} 30KG today       268512 / 273409
 *   M-SILVER[999] 5KG today      268512 / 273409
 *   SILVER MKT                   268511 / 263098
 *
 * FUTURES (BID / ASK / HIGH / LOW):
 *   GOLD FUTURE   159083/159140  H:160200 L:158420
 *   SILVER FUTURE 270170/270437  H:276666 L:265929
 *
 * SPOT (BID / ASK / HIGH / LOW):
 *   GOLD SPOT     4482.86/4483.38  H:4589.37 L:4464.94
 *   SILVER SPOT   73.85/73.89      H:78.89   L:73.09
 *   INR SPOT      96.52/96.57      H:96.82   L:96.28
 *
 * NEXT (BID / ASK / HIGH / LOW):
 *   GOLD NEXT     161462/161500  H:163505 L:160953
 *   SILVER NEXT   275282/275920  H:281253 L:271061
 *
 * All prices are INCLUSIVE of all taxes (as stated on site).
 * GST (3%) is already included in Ambica prices.
 */
public class AmbicaAspotService {

    private static final String TAG = "AmbicaAspot";

    private static final String[] URLS = {
        "http://www.ambicaaspot.com/",
        "http://ambicaaspot.com/",
        "https://www.ambicaaspot.com/"
    };

    public static class AmbicaRates {
        // ── GOLD PRODUCTS (BUY/SELL, all-tax inclusive) ───────────────────
        public double gold999Imp1kgTodayBuy,   gold999Imp1kgTodaySell;
        public double gold999Imp200gmsTodayBuy, gold999Imp200gmsTodaySell;
        public double indGold999_1kgTomBuy,    indGold999_1kgTomSell;
        public double indGold999_200gmsTomBuy, indGold999_200gmsTomSell;
        public double gold995Bar1kgBuy,        gold995Bar1kgSell;
        public double goldMktBuy,              goldMktSell;

        // ── SILVER PRODUCTS (BUY/SELL, all-tax inclusive) ─────────────────
        public double silver999_30kgTodayBuy,  silver999_30kgTodaySell;
        public double mSilver999_5kgTodayBuy,  mSilver999_5kgTodaySell;
        public double silverMktBuy,            silverMktSell;

        // ── GOLD FUTURES (BID/ASK/HIGH/LOW) ──────────────────────────────
        public double goldFutureBid,  goldFutureAsk;
        public double goldFutureHigh, goldFutureLow;

        // ── SILVER FUTURES (BID/ASK/HIGH/LOW) ────────────────────────────
        public double silverFutureBid,  silverFutureAsk;
        public double silverFutureHigh, silverFutureLow;

        // ── GOLD SPOT USD (BID/ASK/HIGH/LOW) ─────────────────────────────
        public double goldSpotBid,  goldSpotAsk;
        public double goldSpotHigh, goldSpotLow;

        // ── SILVER SPOT USD (BID/ASK/HIGH/LOW) ───────────────────────────
        public double silverSpotBid,  silverSpotAsk;
        public double silverSpotHigh, silverSpotLow;

        // ── INR SPOT (BID/ASK/HIGH/LOW) ──────────────────────────────────
        public double inrSpotBid,  inrSpotAsk;
        public double inrSpotHigh, inrSpotLow;

        // ── GOLD NEXT (BID/ASK/HIGH/LOW) ─────────────────────────────────
        public double goldNextBid,  goldNextAsk;
        public double goldNextHigh, goldNextLow;

        // ── SILVER NEXT (BID/ASK/HIGH/LOW) ───────────────────────────────
        public double silverNextBid,  silverNextAsk;
        public double silverNextHigh, silverNextLow;

        // ── Derived convenience fields ────────────────────────────────────
        // Best gold reference per 10g (all-tax inclusive)
        public double goldPer10gBuy;   // from 999 IMP 1KG today ÷ 100
        public double goldPer10gSell;
        // Best silver reference per kg (all-tax inclusive)
        public double silverPerKgBuy;
        public double silverPerKgSell;
        // Mid prices
        public double goldPer10gMid;
        public double silverPerKgMid;

        public boolean isLive  = false;
        public long    fetchedAt = 0;
        public String  rawHtmlSnippet = ""; // for debug
    }

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor(chain -> chain.proceed(
                    chain.request().newBuilder()
                            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/124 Safari/537.36")
                            .header("Accept", "text/html,application/xhtml+xml,*/*;q=0.9")
                            .header("Accept-Language", "en-IN,en;q=0.9")
                            .header("Cache-Control", "no-cache, no-store, must-revalidate")
                            .header("Pragma", "no-cache")
                            .header("Referer", "https://www.google.com/")
                            .build()))
            .build();

    public AmbicaRates fetch() {
        AmbicaRates r = new AmbicaRates();
        for (String url : URLS) {
            try {
                String html = get(url);
                if (html != null && html.length() > 200) {
                    // Normalize: remove HTML tags, collapse whitespace
                    String text = html.replaceAll("<[^>]+>", " ")
                                      .replaceAll("&nbsp;", " ")
                                      .replaceAll("&amp;", "&")
                                      .replaceAll("\\s+", " ")
                                      .toUpperCase();
                    r.rawHtmlSnippet = text.length() > 500 ? text.substring(0, 500) : text;
                    parseAll(text, r);
                    if (r.gold999Imp1kgTodayBuy > 0 || r.goldFutureBid > 0 || r.goldSpotBid > 0) {
                        r.isLive    = true;
                        r.fetchedAt = System.currentTimeMillis();
                        deriveConvenience(r);
                        Log.d(TAG, String.format(
                            "✅ Ambica: 999IMP1KG Buy=%.0f Sell=%.0f | Silver30kg Buy=%.0f | GoldFut=%.0f | GoldSpot=%.2f | INR=%.2f",
                            r.gold999Imp1kgTodayBuy, r.gold999Imp1kgTodaySell,
                            r.silver999_30kgTodayBuy, r.goldFutureBid,
                            r.goldSpotBid, r.inrSpotBid));
                        return r;
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "fetch " + url + ": " + e.getMessage());
            }
        }
        Log.w(TAG, "Ambica: all URLs failed");
        return r;
    }

    private void parseAll(String t, AmbicaRates r) {
        // ── GOLD PRODUCTS ─────────────────────────────────────────────────

        // 999 IMP GOLD 1KG today  →  161600 / 163353
        double[] v = buyAndSell(t,
            "999[\\s\\-]*IMP[\\s\\-]*GOLD[\\s\\-]*1\\s*KG[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})",
            4000000, 8000000, 4000000, 8000000);
        r.gold999Imp1kgTodayBuy  = v[0];
        r.gold999Imp1kgTodaySell = v[1];

        // 999 IMP GOLD 200GMS today  →  161393 / 163377
        v = buyAndSell(t,
            "999[\\s\\-]*IMP[\\s\\-]*GOLD[\\s\\S]{0,10}200[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})",
            4000000, 8000000, 4000000, 8000000);
        r.gold999Imp200gmsTodayBuy  = v[0];
        r.gold999Imp200gmsTodaySell = v[1];

        // IND GOLD[999] 1KG tom  →  160774 / 163094
        v = buyAndSell(t,
            "IND[\\s\\-]*GOLD[\\s\\S]{0,15}999[\\s\\S]{0,15}1\\s*KG[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})",
            4000000, 8000000, 4000000, 8000000);
        r.indGold999_1kgTomBuy  = v[0];
        r.indGold999_1kgTomSell = v[1];

        // IND GOLD[999] 200GMS tom  →  160774 / 163120
        v = buyAndSell(t,
            "IND[\\s\\-]*GOLD[\\s\\S]{0,15}999[\\s\\S]{0,15}200[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})",
            4000000, 8000000, 4000000, 8000000);
        r.indGold999_200gmsTomBuy  = v[0];
        r.indGold999_200gmsTomSell = v[1];

        // 995 GOLD BAR 1KG  →  160305 / 161439
        v = buyAndSell(t,
            "995[\\s\\-]*GOLD[\\s\\-]*BAR[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})",
            4000000, 8000000, 4000000, 8000000);
        r.gold995Bar1kgBuy  = v[0];
        r.gold995Bar1kgSell = v[1];

        // GOLD MKT  →  152320 / 152217
        v = buyAndSell(t,
            "GOLD\\s*MKT[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})",
            4000000, 8000000, 4000000, 8000000);
        r.goldMktBuy  = v[0];
        r.goldMktSell = v[1];

        // ── SILVER PRODUCTS ───────────────────────────────────────────────

        // SILVER{999} 30KG today  →  268512 / 273409
        v = buyAndSell(t,
            "SILVER[\\s\\S]{0,10}999[\\s\\S]{0,15}30[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})",
            50000, 600000, 50000, 600000);
        r.silver999_30kgTodayBuy  = v[0];
        r.silver999_30kgTodaySell = v[1];

        // M-SILVER[999] 5KG today  →  268512 / 273409
        v = buyAndSell(t,
            "M[\\s\\-]*SILVER[\\s\\S]{0,10}999[\\s\\S]{0,15}5[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})",
            50000, 600000, 50000, 600000);
        r.mSilver999_5kgTodayBuy  = v[0];
        r.mSilver999_5kgTodaySell = v[1];

        // SILVER MKT  →  268511 / 263098
        v = buyAndSell(t,
            "SILVER\\s*MKT[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})",
            50000, 600000, 50000, 600000);
        r.silverMktBuy  = v[0];
        r.silverMktSell = v[1];

        // ── GOLD FUTURE  →  159083/159140  H:160200 L:158420 ─────────────
        double[] fut = bidAskHighLow(t,
            "GOLD\\s*FUTURE[\\s\\S]{0,80}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,60}?(\\d{5,7})",
            80000, 250000);
        r.goldFutureBid  = fut[0]; r.goldFutureAsk  = fut[1];
        r.goldFutureHigh = fut[2]; r.goldFutureLow  = fut[3];

        // ── SILVER FUTURE  →  270170/270437  H:276666 L:265929 ───────────
        fut = bidAskHighLow(t,
            "SILVER\\s*FUTURE[\\s\\S]{0,80}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,60}?(\\d{5,7})",
            50000, 600000);
        r.silverFutureBid  = fut[0]; r.silverFutureAsk  = fut[1];
        r.silverFutureHigh = fut[2]; r.silverFutureLow  = fut[3];

        // ── GOLD SPOT USD  →  4482.86/4483.38  H:4589.37 L:4464.94 ───────
        double[] spot = bidAskHighLowDecimal(t,
            "GOLD\\s*SPOT[\\s\\S]{0,80}?([\\d]{3,5}\\.[\\d]{1,4})[\\s\\S]{0,30}?([\\d]{3,5}\\.[\\d]{1,4})[\\s\\S]{0,60}?([\\d]{3,5}\\.[\\d]{1,4})[\\s\\S]{0,60}?([\\d]{3,5}\\.[\\d]{1,4})",
            1500, 6000);
        r.goldSpotBid  = spot[0]; r.goldSpotAsk  = spot[1];
        r.goldSpotHigh = spot[2]; r.goldSpotLow  = spot[3];

        // ── SILVER SPOT USD  →  73.85/73.89  H:78.89 L:73.09 ─────────────
        spot = bidAskHighLowDecimal(t,
            "SILVER\\s*SPOT[\\s\\S]{0,80}?([\\d]{1,3}\\.[\\d]{1,4})[\\s\\S]{0,30}?([\\d]{1,3}\\.[\\d]{1,4})[\\s\\S]{0,60}?([\\d]{1,3}\\.[\\d]{1,4})[\\s\\S]{0,60}?([\\d]{1,3}\\.[\\d]{1,4})",
            15, 200);
        r.silverSpotBid  = spot[0]; r.silverSpotAsk  = spot[1];
        r.silverSpotHigh = spot[2]; r.silverSpotLow  = spot[3];

        // ── INR SPOT  →  96.52/96.57  H:96.82 L:96.28 ────────────────────
        spot = bidAskHighLowDecimal(t,
            "INR\\s*SPOT[\\s\\S]{0,80}?([\\d]{2}\\.[\\d]{1,4})[\\s\\S]{0,30}?([\\d]{2}\\.[\\d]{1,4})[\\s\\S]{0,60}?([\\d]{2}\\.[\\d]{1,4})[\\s\\S]{0,60}?([\\d]{2}\\.[\\d]{1,4})",
            70, 110);
        r.inrSpotBid  = spot[0]; r.inrSpotAsk  = spot[1];
        r.inrSpotHigh = spot[2]; r.inrSpotLow  = spot[3];

        // ── GOLD NEXT  →  161462/161500  H:163505 L:160953 ────────────────
        fut = bidAskHighLow(t,
            "GOLD\\s*NEXT[\\s\\S]{0,80}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,60}?(\\d{5,7})",
            80000, 250000);
        r.goldNextBid  = fut[0]; r.goldNextAsk  = fut[1];
        r.goldNextHigh = fut[2]; r.goldNextLow  = fut[3];

        // ── SILVER NEXT  →  275282/275920  H:281253 L:271061 ─────────────
        fut = bidAskHighLow(t,
            "SILVER\\s*NEXT[\\s\\S]{0,80}?(\\d{5,7})[\\s\\S]{0,30}?(\\d{5,7})[\\s\\S]{0,60}?(\\d{5,7})[\\s\\S]{0,60}?(\\d{5,7})",
            50000, 600000);
        r.silverNextBid  = fut[0]; r.silverNextAsk  = fut[1];
        r.silverNextHigh = fut[2]; r.silverNextLow  = fut[3];
    }

    private void deriveConvenience(AmbicaRates r) {
        // Best gold per 10g reference (999 IMP 1KG ÷ 100) — all-tax inclusive
        if (r.gold999Imp1kgTodayBuy > 0) {
            r.goldPer10gBuy  = r.gold999Imp1kgTodayBuy  / 100.0;
            r.goldPer10gSell = r.gold999Imp1kgTodaySell / 100.0;
        } else if (r.goldFutureBid > 0) {
            r.goldPer10gBuy  = r.goldFutureBid;
            r.goldPer10gSell = r.goldFutureAsk;
        }
        r.goldPer10gMid = (r.goldPer10gBuy + r.goldPer10gSell) / 2.0;

        // Best silver per kg reference — all-tax inclusive
        if (r.silver999_30kgTodayBuy > 0) {
            r.silverPerKgBuy  = r.silver999_30kgTodayBuy;
            r.silverPerKgSell = r.silver999_30kgTodaySell;
        } else if (r.silverFutureBid > 0) {
            r.silverPerKgBuy  = r.silverFutureBid;
            r.silverPerKgSell = r.silverFutureAsk;
        }
        r.silverPerKgMid = (r.silverPerKgBuy + r.silverPerKgSell) / 2.0;
    }

    // ── Extract BUY and SELL from a pattern with 2 capture groups ─────────
    private double[] buyAndSell(String t, String pat, double minB, double maxB, double minS, double maxS) {
        double[] r = {0, 0};
        try {
            Matcher m = Pattern.compile(pat, Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(t);
            if (m.find()) {
                double b = num(m.group(1));
                double s = m.groupCount() >= 2 ? num(m.group(2)) : 0;
                if (b >= minB && b <= maxB) r[0] = b;
                if (s >= minS && s <= maxS) r[1] = s;
            }
        } catch (Exception ignored) {}
        return r;
    }

    // ── Extract BID/ASK/HIGH/LOW (integer) ────────────────────────────────
    private double[] bidAskHighLow(String t, String pat, double min, double max) {
        double[] r = {0, 0, 0, 0};
        try {
            Matcher m = Pattern.compile(pat, Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(t);
            if (m.find()) {
                for (int i = 0; i < 4 && i < m.groupCount(); i++) {
                    double v = num(m.group(i + 1));
                    if (v >= min && v <= max) r[i] = v;
                }
            }
        } catch (Exception ignored) {}
        return r;
    }

    // ── Extract BID/ASK/HIGH/LOW (decimal) ────────────────────────────────
    private double[] bidAskHighLowDecimal(String t, String pat, double min, double max) {
        double[] r = {0, 0, 0, 0};
        try {
            Matcher m = Pattern.compile(pat, Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(t);
            if (m.find()) {
                for (int i = 0; i < 4 && i < m.groupCount(); i++) {
                    double v = num(m.group(i + 1));
                    if (v >= min && v <= max) r[i] = v;
                }
            }
        } catch (Exception ignored) {}
        return r;
    }

    private double num(String s) {
        try { return Double.parseDouble(s.replaceAll(",", "").trim()); }
        catch (Exception e) { return 0; }
    }

    private String get(String url) {
        try {
            Response r = client.newCall(new Request.Builder().url(url).build()).execute();
            if (!r.isSuccessful() || r.body() == null) return null;
            return r.body().string();
        } catch (Exception e) {
            Log.e(TAG, "GET " + url + ": " + e.getMessage());
            return null;
        }
    }
}
