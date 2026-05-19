package com.aib.allindianbullion.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.data.network.IndianPriceService;
import com.aib.allindianbullion.utils.AppConstants;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * MAX ENHANCED MetalPriceRepository
 * ─────────────────────────────────
 * Sources (all FREE, no API key):
 *  PRIMARY  : Yahoo Finance v8 chart API (query1 + query2 fallback)
 *  BACKUP 1 : goldprice.org  — XAU/XAG/XPT/XPD
 *  BACKUP 2 : metals.live    — XAU/XAG spot
 *  BACKUP 3 : CoinGecko      — BTC/ETH
 *  BACKUP 4 : open.er-api.com → fawaz CDN → cached — USD/INR
 *  INDIAN   : Yahoo MCX symbols → IBJA scrape → GoodReturns → derived
 *
 * 18 symbols fetched in parallel, 12 s latch, strict 60 s cycle.
 */
public class MetalPriceRepository {

    private static final String TAG       = "MetalPriceRepo";
    private static final int    CACHE_VER = 14;

    public interface PriceCallback {
        void onSuccess(MetalPrice price);
        void onError(MetalPrice fallback, String message);
    }

    private final SharedPreferences prefs;
    private final Gson              gson = new Gson();
    private final IndianPriceService indianSvc = new IndianPriceService();
    private final ExecutorService   exec = Executors.newFixedThreadPool(24);

    private final OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true).followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .addInterceptor(chain -> chain.proceed(
                    chain.request().newBuilder()
                            .header("User-Agent",      "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/124 Safari/537.36")
                            .header("Accept",          "application/json,*/*")
                            .header("Accept-Language", "en-US,en;q=0.9")
                            .header("Referer",         "https://finance.yahoo.com/")
                            .header("Cache-Control",   "no-cache")
                            .build()))
            .build();

    private volatile IndianPriceService.IndianRates cachedIndian = null;
    private volatile long lastIndianFetch = 0;

    public MetalPriceRepository(Context ctx) {
        prefs = ctx.getSharedPreferences("aib_prefs", Context.MODE_PRIVATE);
        if (prefs.getInt("cache_version", 0) < CACHE_VER) {
            prefs.edit().clear().putInt("cache_version", CACHE_VER).apply();
            Log.d(TAG, "Cache cleared v" + CACHE_VER);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  MAIN FETCH — 18 parallel tasks, 12 s latch
    // ─────────────────────────────────────────────────────────────────────
    public void fetchLivePrices(PriceCallback cb) {
        exec.submit(() -> {
            try {
                // Yahoo Finance symbols
                AtomicReference<double[]> goldR   = ar(); // GC=F
                AtomicReference<double[]> silverR = ar(); // SI=F
                AtomicReference<double[]> platR   = ar(); // PL=F
                AtomicReference<double[]> palR    = ar(); // PA=F
                AtomicReference<double[]> inrR    = ar(); // USDINR=X
                AtomicReference<double[]> eurR    = ar(); // EURUSD=X
                AtomicReference<double[]> gbpR    = ar(); // GBPUSD=X
                AtomicReference<double[]> jpyR    = ar(); // JPYUSD=X
                AtomicReference<double[]> brentR  = ar(); // BZ=F
                AtomicReference<double[]> wtiR    = ar(); // CL=F
                AtomicReference<double[]> ngasR   = ar(); // NG=F natural gas
                AtomicReference<double[]> sensexR = ar(); // ^BSESN
                AtomicReference<double[]> niftyR  = ar(); // ^NSEI
                AtomicReference<double[]> btcR    = ar(); // BTC-USD
                AtomicReference<double[]> ethR    = ar(); // ETH-USD
                // Backup sources
                AtomicReference<double[]> gpR     = ar(); // goldprice.org
                AtomicReference<double[]> mlR     = ar(); // metals.live
                AtomicReference<double[]> cgR     = ar(); // CoinGecko
                AtomicReference<double[]> fxR     = ar(); // forex backup

                CountDownLatch latch = new CountDownLatch(19);

                exec.submit(() -> { try { goldR.set(yq("GC=F",      1500, 5000));   } finally { latch.countDown(); } });
                exec.submit(() -> { try { silverR.set(yq("SI=F",     15,   200));    } finally { latch.countDown(); } });
                exec.submit(() -> { try { platR.set(yq("PL=F",       400,  3000));   } finally { latch.countDown(); } });
                exec.submit(() -> { try { palR.set(yq("PA=F",        300,  4000));   } finally { latch.countDown(); } });
                exec.submit(() -> { try { inrR.set(yq("USDINR=X",    70,   110));    } finally { latch.countDown(); } });
                exec.submit(() -> { try { eurR.set(yq("EURUSD=X",    0.8,  1.6));    } finally { latch.countDown(); } });
                exec.submit(() -> { try { gbpR.set(yq("GBPUSD=X",    1.0,  1.7));    } finally { latch.countDown(); } });
                exec.submit(() -> { try { jpyR.set(yq("JPY=X",       100,  200));    } finally { latch.countDown(); } });
                exec.submit(() -> { try { brentR.set(yq("BZ=F",      50,   200));    } finally { latch.countDown(); } });
                exec.submit(() -> { try { wtiR.set(yq("CL=F",        40,   200));    } finally { latch.countDown(); } });
                exec.submit(() -> { try { ngasR.set(yq("NG=F",       1,    20));     } finally { latch.countDown(); } });
                exec.submit(() -> { try { sensexR.set(yq("^BSESN",   40000,150000)); } finally { latch.countDown(); } });
                exec.submit(() -> { try { niftyR.set(yq("^NSEI",     10000, 50000)); } finally { latch.countDown(); } });
                exec.submit(() -> { try { btcR.set(yq("BTC-USD",     10000,500000)); } finally { latch.countDown(); } });
                exec.submit(() -> { try { ethR.set(yq("ETH-USD",     500,  50000));  } finally { latch.countDown(); } });
                exec.submit(() -> { try { gpR.set(goldpriceOrg());   } finally { latch.countDown(); } });
                exec.submit(() -> { try { mlR.set(metalsLive());     } finally { latch.countDown(); } });
                exec.submit(() -> { try { cgR.set(coinGecko());      } finally { latch.countDown(); } });
                exec.submit(() -> { try { fxR.set(forexBackup());    } finally { latch.countDown(); } });

                boolean done = latch.await(12, TimeUnit.SECONDS);
                Log.d(TAG, "Latch done=" + done);

                // ── Extract Yahoo values ──────────────────────────────────
                double xauUsd = goldR.get()[0];
                double xagUsd = silverR.get()[0];
                double xptUsd = platR.get()[0];
                double xpdUsd = palR.get()[0];
                double usdInr = inrR.get()[0];
                double eurUsd = eurR.get()[0];
                double gbpUsd = gbpR.get()[0];
                double jpyUsd = jpyR.get()[0];
                double brent  = brentR.get()[0];
                double wti    = wtiR.get()[0];
                double ngas   = ngasR.get()[0];
                double sensex = sensexR.get()[0];
                double nifty  = niftyR.get()[0];
                double btcUsd = btcR.get()[0];
                double ethUsd = ethR.get()[0];

                Log.d(TAG, String.format("Yahoo: XAU=%.2f XAG=%.3f INR=%.4f BTC=%.0f SENSEX=%.0f",
                        xauUsd, xagUsd, usdInr, btcUsd, sensex));

                // ── Apply goldprice.org backup ────────────────────────────
                double[] gp = gpR.get();
                if (xauUsd < 1500 && gp[0] > 1500) { xauUsd = gp[0]; Log.d(TAG, "GP.org XAU=" + xauUsd); }
                if (xagUsd < 15   && gp[1] > 15)   { xagUsd = gp[1]; }
                if (xptUsd < 400  && gp[2] > 400)  { xptUsd = gp[2]; }
                if (xpdUsd < 300  && gp[3] > 300)  { xpdUsd = gp[3]; }

                // ── Apply metals.live backup ──────────────────────────────
                double[] ml = mlR.get();
                if (xauUsd < 1500 && ml[0] > 1500) { xauUsd = ml[0]; Log.d(TAG, "ML XAU=" + xauUsd); }
                if (xagUsd < 15   && ml[1] > 15)   { xagUsd = ml[1]; }

                // ── Apply CoinGecko backup ────────────────────────────────
                double[] cg = cgR.get();
                if (btcUsd < 10000 && cg[0] > 10000) { btcUsd = cg[0]; ethUsd = cg[1]; }

                // ── Apply forex backup ────────────────────────────────────
                double[] fx = fxR.get();
                if (usdInr < 70 && fx[0] > 70) { usdInr = fx[0]; Log.d(TAG, "FX INR=" + usdInr); }

                // ── Hard fallback to cache / defaults ─────────────────────
                MetalPrice cached = getCachedPrice();
                xauUsd = guard(xauUsd, 1500, 5000,    cached != null ? cached.xauUsd    : 3300);
                xagUsd = guard(xagUsd, 15,   200,     cached != null ? cached.xagUsd    : 33);
                usdInr = guard(usdInr, 70,   110,     cached != null ? cached.usdInr    : 96.5);
                xptUsd = guard(xptUsd, 400,  3000,    cached != null ? cached.xptUsd    : 1050);
                xpdUsd = guard(xpdUsd, 300,  4000,    cached != null ? cached.xpdUsd    : 1000);
                eurUsd = guard(eurUsd, 0.8,  1.6,     cached != null ? cached.eurUsd    : 1.085);
                gbpUsd = guard(gbpUsd, 1.0,  1.7,     cached != null ? cached.gbpUsd    : 1.27);
                jpyUsd = guard(jpyUsd, 100,  200,     cached != null ? cached.jpyUsd    : 149.5);
                brent  = guard(brent,  50,   200,     cached != null ? cached.crudeBrent: 110.0);
                wti    = guard(wti,    40,   200,     cached != null ? cached.crudeWti  : 107.0);
                ngas   = guard(ngas,   1,    20,      cached != null ? cached.naturalGas: 3.5);
                sensex = guard(sensex, 40000,150000,  cached != null ? cached.sensex    : 74500);
                nifty  = guard(nifty,  10000, 50000,  cached != null ? cached.nifty50   : 22600);
                btcUsd = guard(btcUsd, 10000,500000,  cached != null ? cached.btcUsd    : 76300);
                ethUsd = guard(ethUsd, 500,  50000,   cached != null ? cached.ethUsd    : 1800);

                // ── Build MetalPrice ──────────────────────────────────────
                MetalPrice p = new MetalPrice(xauUsd, xagUsd, usdInr, System.currentTimeMillis());
                p.xptUsd = xptUsd; p.xpdUsd = xpdUsd;
                p.eurUsd = eurUsd; p.gbpUsd = gbpUsd; p.jpyUsd = jpyUsd;
                p.crudeBrent = brent; p.crudeWti = wti; p.naturalGas = ngas;
                p.sensex = sensex; p.nifty50 = nifty;
                p.btcUsd = btcUsd; p.ethUsd = ethUsd;

                p.chgXauUsd = goldR.get()[3];
                p.chgXagUsd = silverR.get()[3];
                p.chgXptUsd = platR.get()[3];
                p.chgXpdUsd = palR.get()[3];
                p.chgUsdInr = inrR.get()[3];
                p.chgEurUsd = eurR.get()[3];
                p.chgGbpUsd = gbpR.get()[3];

                p.goldUsdHigh   = hi(goldR,   xauUsd); p.goldUsdLow   = lo(goldR,   xauUsd);
                p.silverUsdHigh = hi(silverR, xagUsd); p.silverUsdLow = lo(silverR, xagUsd);
                p.usdInrHigh    = hi(inrR,    usdInr); p.usdInrLow    = lo(inrR,    usdInr);
                p.platUsdHigh   = hi(platR,   xptUsd); p.platUsdLow   = lo(platR,   xptUsd);
                p.palUsdHigh    = hi(palR,    xpdUsd); p.palUsdLow    = lo(palR,    xpdUsd);

                // Accumulate running day H/L
                if (cached != null && isSameDay(cached.timestamp)) {
                    p.goldUsdHigh   = Math.max(p.goldUsdHigh,   cached.goldUsdHigh);
                    p.goldUsdLow    = minPos(p.goldUsdLow,   cached.goldUsdLow);
                    p.silverUsdHigh = Math.max(p.silverUsdHigh, cached.silverUsdHigh);
                    p.silverUsdLow  = minPos(p.silverUsdLow, cached.silverUsdLow);
                    p.usdInrHigh    = Math.max(p.usdInrHigh,    cached.usdInrHigh);
                    p.usdInrLow     = minPos(p.usdInrLow,    cached.usdInrLow);
                    if (p.chgUsdInr == 0 && cached.usdInr > 0) p.chgUsdInr = usdInr - cached.usdInr;
                }

                // ── Indian rates every 60 s ───────────────────────────────
                long now = System.currentTimeMillis();
                if (cachedIndian == null || (now - lastIndianFetch) >= AppConstants.REFRESH_INTERVAL_INDIAN_MS) {
                    cachedIndian    = indianSvc.fetch(xauUsd, xagUsd, usdInr);
                    lastIndianFetch = now;
                }
                applyIndian(p, cachedIndian);

                prefs.edit()
                        .putString(AppConstants.PREF_CACHED_PRICE,   gson.toJson(p))
                        .putLong(AppConstants.PREF_LAST_FETCH_TIME,   now)
                        .putFloat("last_usd_inr", (float) usdInr)
                        .apply();

                Log.d(TAG, String.format("✅ XAU=$%.2f XAG=$%.3f INR=%.4f MCX=%.0f BTC=$%.0f",
                        xauUsd, xagUsd, usdInr, p.getMcxGold(), btcUsd));
                cb.onSuccess(p);

            } catch (Exception e) {
                Log.e(TAG, "FETCH ERROR: " + e.getMessage());
                MetalPrice cached = getCachedPrice();
                cb.onError(cached != null ? cached : MetalPrice.getMock(), "Network error — cached data");
            }
        });
    }

    // ── Yahoo Finance v8 ─────────────────────────────────────────────────
    private double[] yq(String symbol, double min, double max) {
        for (int m = 1; m <= 2; m++) {
            String url = "https://query" + m + ".finance.yahoo.com/v8/finance/chart/"
                    + symbol + "?interval=1m&range=1d&includePrePost=false";
            try {
                String json = get(url);
                if (json == null) continue;
                JsonObject root  = JsonParser.parseString(json).getAsJsonObject();
                JsonObject chart = root.getAsJsonObject("chart");
                if (chart == null || !chart.get("error").isJsonNull()) continue;
                JsonArray results = chart.getAsJsonArray("result");
                if (results == null || results.size() == 0) continue;
                JsonObject meta = results.get(0).getAsJsonObject().getAsJsonObject("meta");
                if (meta == null) continue;
                double price = meta.get("regularMarketPrice").getAsDouble();
                double high  = meta.has("regularMarketDayHigh") ? meta.get("regularMarketDayHigh").getAsDouble() : price;
                double low   = meta.has("regularMarketDayLow")  ? meta.get("regularMarketDayLow").getAsDouble()  : price;
                double prev  = meta.has("chartPreviousClose")   ? meta.get("chartPreviousClose").getAsDouble()   : price;
                if (price >= min && price <= max) {
                    Log.d(TAG, "✓ " + symbol + "=" + price);
                    return new double[]{price, high, low, price - prev};
                }
            } catch (Exception e) { Log.e(TAG, "yq[" + m + "] " + symbol + ": " + e.getMessage()); }
        }
        return new double[4];
    }

    // ── goldprice.org ─────────────────────────────────────────────────────
    private double[] goldpriceOrg() {
        double[] r = new double[4];
        try {
            String json = get("https://data-asg.goldprice.org/dbXRates/USD");
            if (json == null) return r;
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.has("items")) return r;
            for (com.google.gson.JsonElement el : root.getAsJsonArray("items")) {
                JsonObject item = el.getAsJsonObject();
                if (!"USD".equalsIgnoreCase(item.get("curr").getAsString())) continue;
                r[0] = safe(item, "xauPrice"); r[1] = safe(item, "xagPrice");
                r[2] = safe(item, "xptPrice"); r[3] = safe(item, "xpdPrice");
                Log.d(TAG, "✓ goldprice.org XAU=" + r[0]);
                break;
            }
        } catch (Exception e) { Log.e(TAG, "goldprice.org: " + e.getMessage()); }
        return r;
    }

    // ── metals.live ───────────────────────────────────────────────────────
    private double[] metalsLive() {
        double[] r = new double[2];
        try {
            String json = get("https://metals.live/api/spot");
            if (json == null) return r;
            com.google.gson.JsonArray arr = JsonParser.parseString(json).getAsJsonArray();
            for (com.google.gson.JsonElement el : arr) {
                JsonObject o = el.getAsJsonObject();
                String metal = o.has("metal") ? o.get("metal").getAsString().toLowerCase() : "";
                double price = o.has("price") ? o.get("price").getAsDouble() : 0;
                if ("gold".equals(metal)   && price > 1500) r[0] = price;
                if ("silver".equals(metal) && price > 15)   r[1] = price;
            }
            if (r[0] > 0) Log.d(TAG, "✓ metals.live XAU=" + r[0]);
        } catch (Exception e) { Log.e(TAG, "metals.live: " + e.getMessage()); }
        return r;
    }

    // ── CoinGecko ─────────────────────────────────────────────────────────
    private double[] coinGecko() {
        try {
            String json = get("https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,ethereum&vs_currencies=usd");
            if (json != null) {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                double btc = root.has("bitcoin")  ? root.getAsJsonObject("bitcoin").get("usd").getAsDouble()  : 0;
                double eth = root.has("ethereum") ? root.getAsJsonObject("ethereum").get("usd").getAsDouble() : 0;
                if (btc > 0) { Log.d(TAG, "✓ CoinGecko BTC=" + btc); return new double[]{btc, eth}; }
            }
        } catch (Exception e) { Log.e(TAG, "CoinGecko: " + e.getMessage()); }
        return new double[2];
    }

    // ── Forex backup chain ────────────────────────────────────────────────
    private double[] forexBackup() {
        try {
            String json = get("https://open.er-api.com/v6/latest/USD");
            if (json != null) {
                double r = JsonParser.parseString(json).getAsJsonObject()
                        .getAsJsonObject("rates").get("INR").getAsDouble();
                if (r > 70 && r < 110) { Log.d(TAG, "✓ er-api INR=" + r); return new double[]{r}; }
            }
        } catch (Exception e) { Log.e(TAG, "er-api: " + e.getMessage()); }
        try {
            String json = get("https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json");
            if (json != null) {
                double r = JsonParser.parseString(json).getAsJsonObject()
                        .getAsJsonObject("usd").get("inr").getAsDouble();
                if (r > 70 && r < 110) { Log.d(TAG, "✓ fawaz INR=" + r); return new double[]{r}; }
            }
        } catch (Exception e) { Log.e(TAG, "fawaz: " + e.getMessage()); }
        return new double[]{prefs.getFloat("last_usd_inr", 96.5f)};
    }

    private void applyIndian(MetalPrice p, IndianPriceService.IndianRates r) {
        if (r == null) return;
        // Base rates (pre-GST)
        p.ibjaGold999 = r.ibjaGold999Per10g;
        p.ibjaGold995 = r.ibjaGold995Per10g;
        p.ibjaSilver  = r.ibjaSilverPer1kg;
        // GST-inclusive retail
        p.ibjaGold999Gst = r.ibjaGold999RetailGst;
        p.ibjaGold995Gst = r.ibjaGold995RetailGst;
        p.ibjaSilverGst  = r.ibjaSilverRetailGst;
        // MCX
        p.mcxGold         = r.mcxGoldNear;
        p.mcxSilver       = r.mcxSilverNear;
        p.mcxGoldHigh     = r.mcxGoldHigh;
        p.mcxGoldLow      = r.mcxGoldLow;
        p.mcxSilverHigh   = r.mcxSilverHigh;
        p.mcxSilverLow    = r.mcxSilverLow;
        p.mcxGoldChange   = r.mcxGoldChange;
        p.mcxSilverChange = r.mcxSilverChange;
        // Ambica / spread rates
        p.gold999ImpBuy   = r.gold999ImpBuy;
        p.gold999ImpSell  = r.gold999ImpSell;
        p.gold995BarBuy   = r.gold995BarBuy;
        p.gold995BarSell  = r.gold995BarSell;
        p.silverBuy       = r.silverBuy;
        p.silverSell      = r.silverSell;
        // GST on spreads
        p.gold999ImpBuyGst  = r.gold999ImpBuyGst;
        p.gold999ImpSellGst = r.gold999ImpSellGst;
        p.silverBuyGst      = r.silverBuyGst;
        p.silverSellGst     = r.silverSellGst;
        // Status
        p.indianPricesLive = r.isLive;
        p.ambicaLive       = r.ambicaLive;
        p.priceSourceLabel = r.sourceLabel;
        // City arrays
        p.cityGold24k      = r.cityGold24k;
        p.cityGold22k      = r.cityGold22k;
        p.citySilverKg     = r.citySilverKg;
        p.cityGoldChange   = r.cityGoldChange;
        p.citySilverChange = r.citySilverChange;
    }

    private AtomicReference<double[]> ar() { return new AtomicReference<>(new double[4]); }
    private double hi(AtomicReference<double[]> r, double fb) { double v = r.get()[1]; return v > 0 ? v : fb * 1.002; }
    private double lo(AtomicReference<double[]> r, double fb) { double v = r.get()[2]; return v > 0 ? v : fb * 0.998; }
    private double minPos(double a, double b) { if (a <= 0) return b; if (b <= 0) return a; return Math.min(a, b); }
    private double guard(double v, double min, double max, double fb) { return (v >= min && v <= max) ? v : fb; }
    private double safe(JsonObject o, String k) { try { return o.has(k) ? o.get(k).getAsDouble() : 0; } catch (Exception e) { return 0; } }
    private boolean isSameDay(long ts) {
        Calendar a = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        Calendar b = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        b.setTimeInMillis(ts);
        return a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR) && a.get(Calendar.YEAR) == b.get(Calendar.YEAR);
    }
    private String get(String url) {
        try {
            Response r = http.newCall(new Request.Builder().url(url).build()).execute();
            if (!r.isSuccessful() || r.body() == null) return null;
            return r.body().string();
        } catch (Exception e) { Log.e(TAG, "GET " + url + ": " + e.getMessage()); return null; }
    }
    public MetalPrice getCachedPrice() {
        String json = prefs.getString(AppConstants.PREF_CACHED_PRICE, null);
        if (json == null) return null;
        try { return gson.fromJson(json, MetalPrice.class); } catch (Exception e) { return null; }
    }
    public long getLastFetchTime() { return prefs.getLong(AppConstants.PREF_LAST_FETCH_TIME, 0); }
}
