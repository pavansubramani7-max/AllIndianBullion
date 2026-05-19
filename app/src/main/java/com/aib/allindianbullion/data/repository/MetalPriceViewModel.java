package com.aib.allindianbullion.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.services.PriceAlertService;
import com.aib.allindianbullion.services.PriceHistoryService;
import com.aib.allindianbullion.utils.AppConstants;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;

public class MetalPriceViewModel extends ViewModel {

    // ── Public LiveData ───────────────────────────────────────────────────
    public final MutableLiveData<MetalPrice> priceLiveData       = new MutableLiveData<>();
    public final MutableLiveData<Boolean>    loadingLiveData     = new MutableLiveData<>(false);
    public final MutableLiveData<String>     errorLiveData       = new MutableLiveData<>();
    public final MutableLiveData<String>     lastUpdatedLiveData = new MutableLiveData<>("--");
    /** Counts down 29 → 0 every second — shows time until next real fetch */
    public final MutableLiveData<Integer>    countdownLiveData   = new MutableLiveData<>(30);
    /** "LIVE" or "CACHED" */
    public final MutableLiveData<String>     networkStatusLiveData = new MutableLiveData<>("CONNECTING");
    /** Source label e.g. "Yahoo Finance • IBJA Live" */
    public final MutableLiveData<String>     sourceLabelLiveData = new MutableLiveData<>("");

    private MetalPriceRepository repo;
    private PriceAlertService    alertSvc;
    private PriceHistoryService  historySvc;

    private final Handler       mainHandler        = new Handler(Looper.getMainLooper());
    private final AtomicBoolean started            = new AtomicBoolean(false);
    private final AtomicBoolean fetchInProgress    = new AtomicBoolean(false);
    private final Random        rng                = new Random();

    private volatile MetalPrice lastRealPrice  = null;
    private volatile long       lastFetchMs    = 0;   // wall-clock time of last real fetch
    private volatile boolean    lastFetchOk    = false;

    // ── 1-second UI tick ─────────────────────────────────────────────────
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            long now = System.currentTimeMillis();

            // ── Trigger real network fetch every 60 s ─────────────────────
            long elapsed = now - lastFetchMs;
            if (elapsed >= AppConstants.NETWORK_FETCH_INTERVAL_MS && !fetchInProgress.get()) {
                doFetch();
                lastFetchMs = now;
            }

            // ── Countdown (59 → 0) ────────────────────────────────────────
            long remaining = AppConstants.NETWORK_FETCH_INTERVAL_MS - elapsed;
            int secs = (int) Math.max(0, remaining / 1000);
            countdownLiveData.postValue(secs);

            // ── Micro-fluctuate UI every second ───────────────────────────
            if (lastRealPrice != null) {
                MetalPrice tick = microFluctuate(lastRealPrice, now);
                priceLiveData.postValue(tick);
                updateLabel(now);
            }

            mainHandler.postDelayed(this, AppConstants.REFRESH_INTERVAL_MS);
        }
    };

    public void init(@NonNull Context ctx) {
        if (repo == null) {
            repo       = new MetalPriceRepository(ctx.getApplicationContext());
            alertSvc   = new PriceAlertService(ctx.getApplicationContext());
            historySvc = new PriceHistoryService(ctx.getApplicationContext());
        }
    }

    public void startAutoRefresh() {
        if (!started.compareAndSet(false, true) || repo == null) return;

        // Show cached price instantly
        MetalPrice cached = repo.getCachedPrice();
        if (cached != null) {
            lastRealPrice = cached;
            priceLiveData.postValue(cached);
            updateLabel(repo.getLastFetchTime());
            networkStatusLiveData.postValue("CACHED");
        }

        // Immediate real fetch
        doFetch();
        lastFetchMs = System.currentTimeMillis();

        // Start 1-second tick
        mainHandler.postDelayed(tick, AppConstants.REFRESH_INTERVAL_MS);
    }

    public void fetchPrices() {
        if (!fetchInProgress.get()) {
            doFetch();
            lastFetchMs = System.currentTimeMillis();
        }
    }

    private void doFetch() {
        if (repo == null || !fetchInProgress.compareAndSet(false, true)) return;
        loadingLiveData.postValue(true);
        networkStatusLiveData.postValue("FETCHING");

        repo.fetchLivePrices(new MetalPriceRepository.PriceCallback() {
            @Override public void onSuccess(MetalPrice price) {
                fetchInProgress.set(false);
                lastRealPrice = price;
                lastFetchOk   = true;
                priceLiveData.postValue(price);
                errorLiveData.postValue(null);
                loadingLiveData.postValue(false);
                networkStatusLiveData.postValue("LIVE");
                sourceLabelLiveData.postValue(price.getSourceLabel());
                updateLabel(System.currentTimeMillis());
                if (alertSvc   != null) alertSvc.checkAndNotify(price);
                if (historySvc != null) historySvc.addPrice(price);
            }
            @Override public void onError(MetalPrice fallback, String message) {
                fetchInProgress.set(false);
                lastFetchOk = false;
                if (fallback != null) {
                    lastRealPrice = fallback;
                    priceLiveData.postValue(fallback);
                }
                errorLiveData.postValue(message);
                loadingLiveData.postValue(false);
                networkStatusLiveData.postValue("CACHED");
                sourceLabelLiveData.postValue("Cached data");
                updateLabel(repo.getLastFetchTime());
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Micro-fluctuation — ±0.1% Gaussian, resets to real price every 60 s
    // ─────────────────────────────────────────────────────────────────────
    private MetalPrice microFluctuate(MetalPrice base, long nowMs) {
        double gTick  = rng.nextGaussian() * 0.20;
        double sTick  = rng.nextGaussian() * 0.002;
        double iTick  = rng.nextGaussian() * 0.0002;

        double newXau = clamp(base.xauUsd + gTick,  base.xauUsd * 0.999, base.xauUsd * 1.001);
        double newXag = clamp(base.xagUsd + sTick,  base.xagUsd * 0.999, base.xagUsd * 1.001);
        double newInr = clamp(base.usdInr + iTick,  base.usdInr * 0.999, base.usdInr * 1.001);

        MetalPrice t = new MetalPrice(newXau, newXag, newInr, nowMs);

        t.xptUsd = base.xptUsd > 0 ? clamp(base.xptUsd + rng.nextGaussian() * 0.10, base.xptUsd * 0.999, base.xptUsd * 1.001) : 0;
        t.xpdUsd = base.xpdUsd > 0 ? clamp(base.xpdUsd + rng.nextGaussian() * 0.15, base.xpdUsd * 0.999, base.xpdUsd * 1.001) : 0;

        t.eurUsd = base.eurUsd; t.gbpUsd = base.gbpUsd;
        t.chgXauUsd = base.chgXauUsd + gTick;
        t.chgXagUsd = base.chgXagUsd + sTick;
        t.chgXptUsd = base.chgXptUsd; t.chgXpdUsd = base.chgXpdUsd;
        t.chgUsdInr = base.chgUsdInr + iTick;
        t.chgEurUsd = base.chgEurUsd; t.chgGbpUsd = base.chgGbpUsd;

        // Day H/L — only expand
        t.goldUsdHigh   = Math.max(base.goldUsdHigh,   newXau);
        t.goldUsdLow    = base.goldUsdLow   > 0 ? Math.min(base.goldUsdLow,   newXau) : newXau;
        t.silverUsdHigh = Math.max(base.silverUsdHigh, newXag);
        t.silverUsdLow  = base.silverUsdLow > 0 ? Math.min(base.silverUsdLow, newXag) : newXag;
        t.usdInrHigh    = Math.max(base.usdInrHigh,    newInr);
        t.usdInrLow     = base.usdInrLow    > 0 ? Math.min(base.usdInrLow,    newInr) : newInr;
        t.platUsdHigh   = base.platUsdHigh; t.platUsdLow = base.platUsdLow;
        t.palUsdHigh    = base.palUsdHigh;  t.palUsdLow  = base.palUsdLow;

        // Indices & commodities
        t.sensex     = base.sensex     > 0 ? clamp(base.sensex     + rng.nextGaussian() * 3,    base.sensex     * 0.9995, base.sensex     * 1.0005) : 0;
        t.nifty50    = base.nifty50    > 0 ? clamp(base.nifty50    + rng.nextGaussian() * 1,    base.nifty50    * 0.9995, base.nifty50    * 1.0005) : 0;
        t.crudeBrent = base.crudeBrent > 0 ? clamp(base.crudeBrent + rng.nextGaussian() * 0.01, base.crudeBrent * 0.9995, base.crudeBrent * 1.0005) : 0;
        t.crudeWti   = base.crudeWti   > 0 ? clamp(base.crudeWti   + rng.nextGaussian() * 0.01, base.crudeWti   * 0.9995, base.crudeWti   * 1.0005) : 0;

        // Crypto
        t.btcUsd = base.btcUsd > 0 ? clamp(base.btcUsd + rng.nextGaussian() * 10, base.btcUsd * 0.999, base.btcUsd * 1.001) : 0;
        t.ethUsd = base.ethUsd > 0 ? clamp(base.ethUsd + rng.nextGaussian() * 1,  base.ethUsd * 0.999, base.ethUsd * 1.001) : 0;

        // MCX derived
        t.mcxGold         = t.getMcxGoldPerGramInr() * 10;
        t.mcxSilver       = t.getMcxSilverPerGramInr() * 1000;
        t.mcxGoldChange   = base.mcxGoldChange   + (gTick * newInr / 31.1035 * 1.069 * 10);
        t.mcxSilverChange = base.mcxSilverChange + (sTick  * newInr / 31.1035 * 1.069 * 1000);
        t.mcxGoldHigh     = Math.max(base.mcxGoldHigh,   t.mcxGold);
        t.mcxGoldLow      = base.mcxGoldLow   > 0 ? Math.min(base.mcxGoldLow,   t.mcxGold)   : t.mcxGold;
        t.mcxSilverHigh   = Math.max(base.mcxSilverHigh, t.mcxSilver);
        t.mcxSilverLow    = base.mcxSilverLow > 0 ? Math.min(base.mcxSilverLow, t.mcxSilver) : t.mcxSilver;

        // IBJA derived
        t.ibjaGold999      = t.getGoldRetail999();
        t.ibjaGold995      = t.getGoldRetail995();
        t.ibjaSilver       = t.getSilverRetail999();
        t.ibjaGold999Gst   = t.ibjaGold999 * 1.03;
        t.ibjaGold995Gst   = t.ibjaGold995 * 1.03;
        t.ibjaSilverGst    = t.ibjaSilver  * 1.03;
        t.indianPricesLive = base.indianPricesLive;
        t.ambicaLive       = base.ambicaLive;
        t.priceSourceLabel = base.priceSourceLabel;

        // Buy/sell spreads — fluctuate with MCX
        t.gold999ImpBuy  = t.mcxGold * 100 * 0.9990;
        t.gold999ImpSell = t.mcxGold * 100 * 1.0110;
        t.gold995BarBuy  = t.mcxGold * 100 * 0.995 * 0.9990;
        t.gold995BarSell = t.mcxGold * 100 * 0.995 * 1.0080;
        t.silverBuy      = t.mcxSilver * 0.9980;
        t.silverSell     = t.mcxSilver * 1.0190;
        // GST on spreads
        t.gold999ImpBuyGst  = t.gold999ImpBuy  * 1.03;
        t.gold999ImpSellGst = t.gold999ImpSell * 1.03;
        t.silverBuyGst      = t.silverBuy  * 1.03;
        t.silverSellGst     = t.silverSell * 1.03;

        // City rates
        if (base.cityGold24k != null && base.cityGold24k.length == 25) {
            t.cityGold24k = new double[25]; t.cityGold22k = new double[25];
            t.citySilverKg = new double[25]; t.cityGoldChange = new double[25]; t.citySilverChange = new double[25];
            double baseIbja   = base.ibjaGold999 > 0 ? base.ibjaGold999 : base.getGoldRetail999();
            double baseSilver = base.ibjaSilver  > 0 ? base.ibjaSilver  : base.getSilverRetail999();
            for (int i = 0; i < 25; i++) {
                double gOff = base.cityGold24k[i] - baseIbja;
                double sOff = base.citySilverKg[i] - baseSilver;
                t.cityGold24k[i]      = t.ibjaGold999 + gOff + rng.nextGaussian() * 1.5;
                t.cityGold22k[i]      = t.cityGold24k[i] * (22.0 / 24.0);
                t.citySilverKg[i]     = t.ibjaSilver + sOff + rng.nextGaussian() * 3;
                t.cityGoldChange[i]   = base.cityGoldChange[i]   + (gTick * newInr / 31.1035 * 1.069 * 10);
                t.citySilverChange[i] = base.citySilverChange[i] + (sTick  * newInr / 31.1035 * 1.069 * 1000);
            }
        }
        return t;
    }

    private double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    private void updateLabel(long ms) {
        if (ms <= 0) { lastUpdatedLiveData.postValue("Connecting..."); return; }
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        lastUpdatedLiveData.postValue("Live • " + sdf.format(new Date(ms)) + " IST");
    }

    @Override protected void onCleared() {
        mainHandler.removeCallbacks(tick);
        super.onCleared();
    }
}
