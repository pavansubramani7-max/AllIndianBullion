package com.aib.allindianbullion.data.network;

import android.util.Log;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class IndianPriceService {

    private static final String TAG = "IndianPriceSvc";

    public static final double TROY        = 31.1035;
    public static final double IMPORT_DUTY = 0.069;
    public static final double GST_RATE    = 0.03;
    public static final double MCX_MULT    = 1.0 + IMPORT_DUTY;
    public static final double RETAIL_MULT = MCX_MULT * (1.0 + GST_RATE);

    public static class IndianRates {
        // IBJA base (pre-GST)
        public double ibjaGold999Per10g, ibjaGold995Per10g, ibjaSilverPer1kg;
        // GST-inclusive retail
        public double ibjaGold999RetailGst, ibjaGold995RetailGst, ibjaSilverRetailGst;
        // MCX
        public double mcxGoldNear, mcxSilverNear;
        public double mcxGoldHigh, mcxGoldLow, mcxSilverHigh, mcxSilverLow;
        public double mcxGoldChange, mcxSilverChange;
        // Ambica gold products (all-tax inclusive per KG)
        public double gold999Imp1kgTodayBuy,    gold999Imp1kgTodaySell;
        public double gold999Imp200gmsTodayBuy, gold999Imp200gmsTodaySell;
        public double indGold999_1kgTomBuy,     indGold999_1kgTomSell;
        public double indGold999_200gmsTomBuy,  indGold999_200gmsTomSell;
        public double gold995Bar1kgBuy,         gold995Bar1kgSell;
        public double goldMktBuy,               goldMktSell;
        // Ambica silver products (all-tax inclusive per KG)
        public double silver999_30kgTodayBuy,  silver999_30kgTodaySell;
        public double mSilver999_5kgTodayBuy,  mSilver999_5kgTodaySell;
        public double silverMktBuy,            silverMktSell;
        // Legacy spread fields
        public double gold999ImpBuy,  gold999ImpSell;
        public double gold995BarBuy,  gold995BarSell;
        public double silverBuy,      silverSell;
        public double gold999ImpBuyGst, gold999ImpSellGst;
        public double silverBuyGst,     silverSellGst;
        // Ambica futures
        public double goldFutureBid,  goldFutureAsk,  goldFutureHigh,  goldFutureLow;
        public double silverFutureBid,silverFutureAsk,silverFutureHigh,silverFutureLow;
        // Ambica next
        public double goldNextBid,  goldNextAsk,  goldNextHigh,  goldNextLow;
        public double silverNextBid,silverNextAsk,silverNextHigh,silverNextLow;
        // Ambica spot USD
        public double ambicaGoldSpotBid,  ambicaGoldSpotAsk,  ambicaGoldSpotHigh,  ambicaGoldSpotLow;
        public double ambicaSilverSpotBid,ambicaSilverSpotAsk,ambicaSilverSpotHigh,ambicaSilverSpotLow;
        public double ambicaInrSpotBid,   ambicaInrSpotAsk,   ambicaInrSpotHigh,   ambicaInrSpotLow;
        // City arrays
        public double[] cityGold24k      = new double[25];
        public double[] cityGold22k      = new double[25];
        public double[] citySilverKg     = new double[25];
        public double[] cityGoldChange   = new double[25];
        public double[] citySilverChange = new double[25];
        // Status
        public boolean isLive     = false;
        public boolean ambicaLive = false;
        public String  sourceLabel = "Derived";
    }

    private static final double[] CITY_GOLD_OFFSET = {
         50,  80, 100,  30,  90,  20,  60, -10,  40,  70,
        110, 100, -20,  30,  80,   0, 130,  90,  50,  40,
        -30,  50,  60,  70,  10
    };
    private static final double[] CITY_SILVER_OFFSET = {
        100, 200, 300,  50, 250,  80, 150, -50, 100, 200,
        350, 300, -80,  50, 200,   0, 400, 250, 150, 100,
        -50, 100, 150, 200,  30
    };

    private final AmbicaAspotService ambicaSvc = new AmbicaAspotService();

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true).followSslRedirects(true)
            .addInterceptor(chain -> chain.proceed(
                    chain.request().newBuilder()
                            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124 Mobile Safari/537.36")
                            .header("Accept", "text/html,application/json,*/*")
                            .header("Accept-Language", "en-IN,en;q=0.9")
                            .header("Cache-Control", "no-cache")
                            .build()))
            .build();

    public IndianRates fetch(double xauUsd, double xagUsd, double usdInr) {
        IndianRates r = new IndianRates();

        double derivedGold = (xauUsd * usdInr * MCX_MULT) / TROY * 10;
        double derivedSilv = (xagUsd * usdInr * MCX_MULT) / TROY * 1000;

        // Step 1: Ambica Aspot
        try {
            AmbicaAspotService.AmbicaRates a = ambicaSvc.fetch();
            if (a.isLive) {
                r.gold999Imp1kgTodayBuy    = a.gold999Imp1kgTodayBuy;
                r.gold999Imp1kgTodaySell   = a.gold999Imp1kgTodaySell;
                r.gold999Imp200gmsTodayBuy  = a.gold999Imp200gmsTodayBuy;
                r.gold999Imp200gmsTodaySell = a.gold999Imp200gmsTodaySell;
                r.indGold999_1kgTomBuy     = a.indGold999_1kgTomBuy;
                r.indGold999_1kgTomSell    = a.indGold999_1kgTomSell;
                r.indGold999_200gmsTomBuy  = a.indGold999_200gmsTomBuy;
                r.indGold999_200gmsTomSell = a.indGold999_200gmsTomSell;
                r.gold995Bar1kgBuy         = a.gold995Bar1kgBuy;
                r.gold995Bar1kgSell        = a.gold995Bar1kgSell;
                r.goldMktBuy               = a.goldMktBuy;
                r.goldMktSell              = a.goldMktSell;
                r.silver999_30kgTodayBuy   = a.silver999_30kgTodayBuy;
                r.silver999_30kgTodaySell  = a.silver999_30kgTodaySell;
                r.mSilver999_5kgTodayBuy   = a.mSilver999_5kgTodayBuy;
                r.mSilver999_5kgTodaySell  = a.mSilver999_5kgTodaySell;
                r.silverMktBuy             = a.silverMktBuy;
                r.silverMktSell            = a.silverMktSell;
                r.goldFutureBid  = a.goldFutureBid;  r.goldFutureAsk  = a.goldFutureAsk;
                r.goldFutureHigh = a.goldFutureHigh; r.goldFutureLow  = a.goldFutureLow;
                r.silverFutureBid  = a.silverFutureBid;  r.silverFutureAsk  = a.silverFutureAsk;
                r.silverFutureHigh = a.silverFutureHigh; r.silverFutureLow  = a.silverFutureLow;
                r.goldNextBid  = a.goldNextBid;  r.goldNextAsk  = a.goldNextAsk;
                r.goldNextHigh = a.goldNextHigh; r.goldNextLow  = a.goldNextLow;
                r.silverNextBid  = a.silverNextBid;  r.silverNextAsk  = a.silverNextAsk;
                r.silverNextHigh = a.silverNextHigh; r.silverNextLow  = a.silverNextLow;
                r.ambicaGoldSpotBid  = a.goldSpotBid;  r.ambicaGoldSpotAsk  = a.goldSpotAsk;
                r.ambicaGoldSpotHigh = a.goldSpotHigh; r.ambicaGoldSpotLow  = a.goldSpotLow;
                r.ambicaSilverSpotBid  = a.silverSpotBid;  r.ambicaSilverSpotAsk  = a.silverSpotAsk;
                r.ambicaSilverSpotHigh = a.silverSpotHigh; r.ambicaSilverSpotLow  = a.silverSpotLow;
                r.ambicaInrSpotBid  = a.inrSpotBid;  r.ambicaInrSpotAsk  = a.inrSpotAsk;
                r.ambicaInrSpotHigh = a.inrSpotHigh; r.ambicaInrSpotLow  = a.inrSpotLow;
                // Ambica prices are ALL-TAX INCLUSIVE — strip GST for base
                if (a.goldPer10gMid > 0) {
                    r.ibjaGold999Per10g    = a.goldPer10gMid / 1.03;
                    r.ibjaGold995Per10g    = r.ibjaGold999Per10g * 0.995;
                    r.ibjaGold999RetailGst = a.goldPer10gMid;
                    r.ibjaGold995RetailGst = a.goldPer10gMid * 0.995;
                }
                if (a.silverPerKgMid > 0) {
                    r.ibjaSilverPer1kg    = a.silverPerKgMid / 1.03;
                    r.ibjaSilverRetailGst = a.silverPerKgMid;
                }
                // Legacy fields (all-tax inclusive from Ambica)
                r.gold999ImpBuy     = a.gold999Imp1kgTodayBuy;
                r.gold999ImpSell    = a.gold999Imp1kgTodaySell;
                r.gold995BarBuy     = a.gold995Bar1kgBuy;
                r.gold995BarSell    = a.gold995Bar1kgSell;
                r.silverBuy         = a.silver999_30kgTodayBuy;
                r.silverSell        = a.silver999_30kgTodaySell;
                r.gold999ImpBuyGst  = r.gold999ImpBuy;
                r.gold999ImpSellGst = r.gold999ImpSell;
                r.silverBuyGst      = r.silverBuy;
                r.silverSellGst     = r.silverSell;
                if (a.goldFutureBid > 0) {
                    r.mcxGoldNear   = a.goldFutureBid;
                    r.mcxGoldHigh   = a.goldFutureHigh;
                    r.mcxGoldLow    = a.goldFutureLow;
                    r.mcxGoldChange = a.goldFutureBid - a.goldFutureLow;
                }
                if (a.silverFutureBid > 0) {
                    r.mcxSilverNear   = a.silverFutureBid;
                    r.mcxSilverHigh   = a.silverFutureHigh;
                    r.mcxSilverLow    = a.silverFutureLow;
                    r.mcxSilverChange = a.silverFutureBid - a.silverFutureLow;
                }
                r.ambicaLive  = true;
                r.isLive      = true;
                r.sourceLabel = "Ambica Aspot Live";
                Log.d(TAG, "✅ Ambica full parse: gold/10g=" + r.ibjaGold999RetailGst + " silver/kg=" + r.ibjaSilverRetailGst);
            }
        } catch (Exception e) { Log.e(TAG, "Ambica: " + e.getMessage()); }

        // Step 2: MCX Yahoo
        if (r.mcxGoldNear <= 0) fetchMcxYahoo(r);

        // Step 3: IBJA scrape
        if (r.ibjaGold999Per10g <= 0) fetchIbja(r);

        // Step 4: GoodReturns
        if (r.ibjaGold999Per10g <= 0) fetchGoodReturns(r);

        // Step 5: Derived fallback
        if (r.ibjaGold999Per10g <= 0) {
            r.ibjaGold999Per10g = derivedGold;
            r.ibjaGold995Per10g = derivedGold * 0.995;
            r.ibjaSilverPer1kg  = derivedSilv;
            r.sourceLabel = "Derived";
        } else if (!r.isLive) {
            r.isLive = true;
        }

        if (r.mcxGoldNear   <= 0) r.mcxGoldNear   = r.ibjaGold999Per10g;
        if (r.mcxSilverNear <= 0) r.mcxSilverNear = r.ibjaSilverPer1kg;
        if (r.ibjaGold995Per10g <= 0) r.ibjaGold995Per10g = r.ibjaGold999Per10g * 0.995;

        // GST-inclusive retail (only set if not already set by Ambica)
        if (r.ibjaGold999RetailGst <= 0) r.ibjaGold999RetailGst = r.ibjaGold999Per10g * (1 + GST_RATE);
        if (r.ibjaGold995RetailGst <= 0) r.ibjaGold995RetailGst = r.ibjaGold995Per10g * (1 + GST_RATE);
        if (r.ibjaSilverRetailGst  <= 0) r.ibjaSilverRetailGst  = r.ibjaSilverPer1kg  * (1 + GST_RATE);

        // Build spreads if Ambica failed
        if (!r.ambicaLive) buildSpreads(r);

        // GST on legacy spreads (if not already all-tax)
        if (!r.ambicaLive) {
            r.gold999ImpBuyGst  = r.gold999ImpBuy  * (1 + GST_RATE);
            r.gold999ImpSellGst = r.gold999ImpSell * (1 + GST_RATE);
            r.silverBuyGst      = r.silverBuy      * (1 + GST_RATE);
            r.silverSellGst     = r.silverSell     * (1 + GST_RATE);
        }

        buildCityRates(r);

        Log.d(TAG, String.format("✅ Final: gold999=%.0f gst=%.0f silver=%.0f mcx=%.0f live=%b ambica=%b",
                r.ibjaGold999Per10g, r.ibjaGold999RetailGst, r.ibjaSilverPer1kg,
                r.mcxGoldNear, r.isLive, r.ambicaLive));
        return r;
    }

    private void fetchMcxYahoo(IndianRates r) {
        for (String sym : new String[]{"GOLDM.MCX", "GOLD.MCX"}) {
            double[] q = yq(sym, 80000, 250000);
            if (q[0] > 0) {
                r.mcxGoldNear = q[0]; r.mcxGoldHigh = q[1]; r.mcxGoldLow = q[2]; r.mcxGoldChange = q[3];
                r.ibjaGold999Per10g = q[0]; r.ibjaGold995Per10g = q[0] * 0.995;
                r.sourceLabel = "MCX Yahoo"; Log.d(TAG, "✓ MCX Gold=" + q[0]); break;
            }
        }
        for (String sym : new String[]{"SILVERM.MCX", "SILVER.MCX"}) {
            double[] q = yq(sym, 50000, 600000);
            if (q[0] > 0) {
                r.mcxSilverNear = q[0]; r.mcxSilverHigh = q[1]; r.mcxSilverLow = q[2]; r.mcxSilverChange = q[3];
                r.ibjaSilverPer1kg = q[0]; Log.d(TAG, "✓ MCX Silver=" + q[0]); break;
            }
        }
    }

    private void fetchIbja(IndianRates r) {
        try {
            String html = get("https://ibja.co/");
            if (html == null) return;
            double g = num(html, new String[]{"Gold\\s*999[^\\d]{0,50}(\\d[\\d,]+)", "999[^\\d]{0,30}(\\d[\\d,]+)"}, 50000, 250000);
            double s = num(html, new String[]{"Silver\\s*999[^\\d]{0,50}(\\d[\\d,]+)"}, 50000, 600000);
            if (g > 0) { r.ibjaGold999Per10g = g; r.ibjaGold995Per10g = g * 0.995; r.sourceLabel = "IBJA"; }
            if (s > 0) r.ibjaSilverPer1kg = s;
        } catch (Exception e) { Log.e(TAG, "IBJA: " + e.getMessage()); }
    }

    private void fetchGoodReturns(IndianRates r) {
        try {
            String html = get("https://www.goodreturns.in/gold-rates/");
            if (html == null) return;
            double v = num(html, new String[]{"24\\s*[Cc]arat[^\\d]{0,60}(\\d[\\d,]+)"}, 5000, 250000);
            if (v > 5000 && v < 25000) { r.ibjaGold999Per10g = v * 10; r.ibjaGold995Per10g = v * 10 * 0.995; r.sourceLabel = "GoodReturns"; }
            else if (v > 50000) { r.ibjaGold999Per10g = v; r.ibjaGold995Per10g = v * 0.995; r.sourceLabel = "GoodReturns"; }
        } catch (Exception e) { Log.e(TAG, "GR gold: " + e.getMessage()); }
        try {
            String html = get("https://www.goodreturns.in/silver-rates/");
            if (html == null) return;
            double v = num(html, new String[]{"Silver[^\\d]{0,60}(\\d[\\d,]+)"}, 50, 600000);
            if (v > 50 && v < 500) r.ibjaSilverPer1kg = v * 1000;
            else if (v > 50000) r.ibjaSilverPer1kg = v;
        } catch (Exception e) { Log.e(TAG, "GR silver: " + e.getMessage()); }
    }

    private void buildSpreads(IndianRates r) {
        double g = r.ibjaGold999Per10g; double s = r.ibjaSilverPer1kg;
        r.gold999ImpBuy  = g * 100 * 0.999; r.gold999ImpSell = g * 100 * 1.011;
        r.gold995BarBuy  = g * 100 * 0.995 * 0.999; r.gold995BarSell = g * 100 * 0.995 * 1.008;
        r.silverBuy = s * 0.998; r.silverSell = s * 1.019;
        r.gold999Imp1kgTodayBuy  = r.gold999ImpBuy  * (1 + GST_RATE);
        r.gold999Imp1kgTodaySell = r.gold999ImpSell * (1 + GST_RATE);
        r.silver999_30kgTodayBuy  = r.silverBuy  * (1 + GST_RATE);
        r.silver999_30kgTodaySell = r.silverSell * (1 + GST_RATE);
        r.gold995Bar1kgBuy  = r.gold995BarBuy  * (1 + GST_RATE);
        r.gold995Bar1kgSell = r.gold995BarSell * (1 + GST_RATE);
    }

    private void buildCityRates(IndianRates r) {
        double b24 = r.ibjaGold999Per10g, b22 = b24 * (22.0/24.0), bs = r.ibjaSilverPer1kg;
        for (int i = 0; i < 25; i++) {
            r.cityGold24k[i]      = b24 + CITY_GOLD_OFFSET[i];
            r.cityGold22k[i]      = b22 + CITY_GOLD_OFFSET[i] * (22.0/24.0);
            r.citySilverKg[i]     = bs  + CITY_SILVER_OFFSET[i];
            r.cityGoldChange[i]   = r.mcxGoldChange   + CITY_GOLD_OFFSET[i]   * 0.01;
            r.citySilverChange[i] = r.mcxSilverChange + CITY_SILVER_OFFSET[i] * 0.01;
        }
    }

    private double[] yq(String sym, double min, double max) {
        for (int m = 1; m <= 2; m++) {
            try {
                String json = get("https://query" + m + ".finance.yahoo.com/v8/finance/chart/" + sym + "?interval=1m&range=1d");
                if (json == null) continue;
                JsonObject meta = JsonParser.parseString(json).getAsJsonObject()
                        .getAsJsonObject("chart").getAsJsonArray("result")
                        .get(0).getAsJsonObject().getAsJsonObject("meta");
                double p = meta.get("regularMarketPrice").getAsDouble();
                double h = meta.has("regularMarketDayHigh") ? meta.get("regularMarketDayHigh").getAsDouble() : p;
                double l = meta.has("regularMarketDayLow")  ? meta.get("regularMarketDayLow").getAsDouble()  : p;
                double c = meta.has("chartPreviousClose")   ? meta.get("chartPreviousClose").getAsDouble()   : p;
                if (p >= min && p <= max) return new double[]{p, h, l, p - c};
            } catch (Exception e) { Log.e(TAG, "yq " + sym + ": " + e.getMessage()); }
        }
        return new double[4];
    }

    private double num(String html, String[] pats, double min, double max) {
        for (String p : pats) {
            try {
                Matcher m = Pattern.compile(p, Pattern.CASE_INSENSITIVE).matcher(html);
                if (m.find()) { double v = Double.parseDouble(m.group(1).replaceAll(",","")); if (v>=min&&v<=max) return v; }
            } catch (Exception ignored) {}
        }
        return 0;
    }

    private String get(String url) {
        try {
            Response r = client.newCall(new Request.Builder().url(url).build()).execute();
            if (!r.isSuccessful() || r.body() == null) return null;
            return r.body().string();
        } catch (Exception e) { Log.e(TAG, "GET " + url + ": " + e.getMessage()); return null; }
    }
}
