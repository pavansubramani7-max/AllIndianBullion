package com.aib.allindianbullion.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.utils.AppConstants;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MetalPriceRepository {

    private static final String TAG = "MetalPriceRepo";

    public interface PriceCallback {
        void onSuccess(MetalPrice price);
        void onError(MetalPrice fallback, String message);
    }

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(chain -> chain.proceed(
                    chain.request().newBuilder()
                            .header("User-Agent",
                                    "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36")
                            .header("Accept", "application/json")
                            .header("Referer", "https://goldprice.org/")
                            .header("Origin", "https://goldprice.org")
                            .build()))
            .build();

    public MetalPriceRepository(Context context) {
        prefs = context.getSharedPreferences("aib_prefs", Context.MODE_PRIVATE);
    }

    public void fetchLivePrices(PriceCallback callback) {
        new Thread(() -> {
            try {
                Log.d(TAG, "Starting price fetch...");
                
                // Step 1: Get USD/INR
                double usdInr = fetchUsdInr();
                boolean usdInrLive = (usdInr > 0);
                Log.d(TAG, "USD/INR: " + usdInr + (usdInrLive ? " (LIVE)" : " (CACHED)"));
                if (usdInr <= 0) {
                    usdInr = getLastKnownUsdInr();
                    Log.d(TAG, "Using cached USD/INR: " + usdInr);
                }

                // Step 2: Try multiple free sources in priority order
                MetalPrice price = null;
                
                // Priority 1: goldprice.org (most reliable, free, no key)
                Log.d(TAG, "Trying goldprice.org...");
                price = fetchFromGoldPriceOrg(usdInr);
                if (price != null) {
                    Log.d(TAG, "SUCCESS: goldprice.org");
                }
                
                // Priority 2: metals.live (free, no key)
                if (price == null) {
                    Log.d(TAG, "Trying metals.live...");
                    price = fetchFromMetalsLive(usdInr);
                    if (price != null) {
                        Log.d(TAG, "SUCCESS: metals.live");
                    }
                }
                
                // Priority 3: metals.dev (free, no key)
                if (price == null) {
                    Log.d(TAG, "Trying metals.dev...");
                    price = fetchFromMetalsDev(usdInr);
                    if (price != null) {
                        Log.d(TAG, "SUCCESS: metals.dev");
                    }
                }
                
                // Priority 4: goldapi.io (free tier 100/month)
                if (price == null) {
                    Log.d(TAG, "Trying goldapi.io...");
                    price = fetchFromGoldApi(usdInr);
                    if (price != null) {
                        Log.d(TAG, "SUCCESS: goldapi.io");
                    }
                }

                if (price != null) {
                    Log.d(TAG, "LIVE: XAU=$" + price.xauUsd
                            + " XAG=$" + price.xagUsd
                            + " USD/INR=₹" + price.usdInr
                            + " | Gold/10g=₹" + (int) price.getGoldRetail999()
                            + " Silver/kg=₹" + (int) price.getSilverRetail999()
                            + " | chgXau=" + price.chgXauUsd
                            + " chgXag=" + price.chgXagUsd);
                    cachePrice(price);
                    callback.onSuccess(price);
                } else {
                    Log.e(TAG, "ALL APIs FAILED - Using cached/mock data");
                    MetalPrice cached = getCachedPrice();
                    callback.onError(
                            cached != null ? cached : MetalPrice.getMock(),
                            "Using cached data");
                }
            } catch (Exception e) {
                Log.e(TAG, "fetchLivePrices ERROR: " + e.getMessage(), e);
                MetalPrice cached = getCachedPrice();
                callback.onError(
                        cached != null ? cached : MetalPrice.getMock(),
                        "Network error");
            }
        }).start();
    }

    // ── goldprice.org — primary source ───────────────────────────────────
    // Returns: xauPrice (gold USD/oz), xagPrice (silver USD/oz),
    //          chgXau (gold change USD), chgXag (silver change USD)
    private MetalPrice fetchFromGoldPriceOrg(double usdInr) {
        try {
            String json = get("https://data-asg.goldprice.org/dbXRates/USD");
            if (json == null) return null;

            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.has("items")) return null;

            JsonArray items = root.getAsJsonArray("items");
            for (JsonElement el : items) {
                JsonObject item = el.getAsJsonObject();
                if (!"USD".equalsIgnoreCase(item.get("curr").getAsString())) continue;

                double xauUsd = item.get("xauPrice").getAsDouble();
                double xagUsd = item.get("xagPrice").getAsDouble();
                double chgXau = item.has("chgXau") ? item.get("chgXau").getAsDouble() : 0;
                double chgXag = item.has("chgXag") ? item.get("chgXag").getAsDouble() : 0;

                // Sanity: gold must be $1000–$10000, silver $10–$500
                if (xauUsd < 1000 || xauUsd > 10000) return null;
                if (xagUsd < 10   || xagUsd > 500)   return null;

                MetalPrice price = new MetalPrice(xauUsd, xagUsd, usdInr,
                        System.currentTimeMillis());
                price.chgXauUsd = chgXau;
                price.chgXagUsd = chgXag;
                price.chgUsdInr = 0;
                return price;
            }
        } catch (Exception e) {
            Log.e(TAG, "goldprice.org: " + e.getMessage());
        }
        return null;
    }

    // ── metals.live — fallback ────────────────────────────────────────────
    private MetalPrice fetchFromMetalsLive(double usdInr) {
        try {
            String json = get("https://metals.live/api/spot");
            if (json == null) return null;

            // Check it's actually JSON array
            if (!json.trim().startsWith("[")) return null;

            JsonArray arr = JsonParser.parseString(json).getAsJsonArray();
            double xau = 0, xag = 0;
            for (JsonElement el : arr) {
                JsonObject obj = el.getAsJsonObject();
                String metal = obj.get("metal").getAsString();
                double price = obj.get("price").getAsDouble();
                if ("gold".equalsIgnoreCase(metal))   xau = price;
                if ("silver".equalsIgnoreCase(metal)) xag = price;
            }
            if (xau < 1000) return null;

            return new MetalPrice(xau, xag, usdInr, System.currentTimeMillis());
        } catch (Exception e) {
            Log.e(TAG, "metals.live: " + e.getMessage());
            return null;
        }
    }

    // ── metals.dev — free API, no key needed ──────────────────────────────
    private MetalPrice fetchFromMetalsDev(double usdInr) {
        try {
            String json = get("https://api.metals.dev/v1/latest?api_key=&currency=USD&unit=toz");
            if (json == null) return null;

            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.has("metals")) return null;

            JsonObject metals = root.getAsJsonObject("metals");
            double xau = metals.has("gold") ? metals.get("gold").getAsDouble() : 0;
            double xag = metals.has("silver") ? metals.get("silver").getAsDouble() : 0;

            if (xau < 1000 || xau > 10000) return null;
            if (xag < 10 || xag > 500) return null;

            return new MetalPrice(xau, xag, usdInr, System.currentTimeMillis());
        } catch (Exception e) {
            Log.e(TAG, "metals.dev: " + e.getMessage());
            return null;
        }
    }

    // ── goldapi.io — 100 free requests/month ──────────────────────────────
    private MetalPrice fetchFromGoldApi(double usdInr) {
        try {
            // Only use if API key is set
            if (AppConstants.GOLD_API_KEY == null || 
                AppConstants.GOLD_API_KEY.equals("YOUR_GOLDAPI_KEY")) {
                return null;
            }

            String json = get("https://www.goldapi.io/api/XAU/USD");
            if (json == null) return null;

            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            double xau = root.has("price") ? root.get("price").getAsDouble() : 0;
            
            // Get silver
            String jsonAg = get("https://www.goldapi.io/api/XAG/USD");
            double xag = 0;
            if (jsonAg != null) {
                JsonObject rootAg = JsonParser.parseString(jsonAg).getAsJsonObject();
                xag = rootAg.has("price") ? rootAg.get("price").getAsDouble() : 0;
            }

            if (xau < 1000) return null;

            return new MetalPrice(xau, xag > 0 ? xag : 30.0, usdInr, System.currentTimeMillis());
        } catch (Exception e) {
            Log.e(TAG, "goldapi.io: " + e.getMessage());
            return null;
        }
    }

    // ── USD/INR from multiple sources ────────────────────────────────────
    private double fetchUsdInr() {
        double usdInr = 0;
        
        // Try Source 1: exchangerate-api.com (free, unlimited)
        try {
            Log.d(TAG, "Trying exchangerate-api.com for USD/INR...");
            String json = get("https://api.exchangerate-api.com/v4/latest/USD");
            if (json != null) {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                if (root.has("rates")) {
                    JsonObject rates = root.getAsJsonObject("rates");
                    if (rates.has("INR")) {
                        usdInr = rates.get("INR").getAsDouble();
                        if (usdInr > 70 && usdInr < 130) {
                            Log.d(TAG, "SUCCESS: exchangerate-api.com - USD/INR: " + usdInr);
                            prefs.edit().putFloat("last_usd_inr", (float) usdInr).apply();
                            return usdInr;
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "exchangerate-api.com failed: " + e.getMessage());
        }
        
        // Try Source 2: open.er-api.com (free, unlimited)
        try {
            Log.d(TAG, "Trying open.er-api.com for USD/INR...");
            String json = get("https://open.er-api.com/v6/latest/USD");
            if (json != null) {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                if (root.has("rates")) {
                    JsonObject rates = root.getAsJsonObject("rates");
                    if (rates.has("INR")) {
                        usdInr = rates.get("INR").getAsDouble();
                        if (usdInr > 70 && usdInr < 130) {
                            Log.d(TAG, "SUCCESS: open.er-api.com - USD/INR: " + usdInr);
                            prefs.edit().putFloat("last_usd_inr", (float) usdInr).apply();
                            return usdInr;
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "open.er-api.com failed: " + e.getMessage());
        }
        
        // Try Source 3: frankfurter.app (free, unlimited, European Central Bank)
        try {
            Log.d(TAG, "Trying frankfurter.app for USD/INR...");
            String json = get("https://api.frankfurter.app/latest?from=USD&to=INR");
            if (json != null) {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                if (root.has("rates")) {
                    JsonObject rates = root.getAsJsonObject("rates");
                    if (rates.has("INR")) {
                        usdInr = rates.get("INR").getAsDouble();
                        if (usdInr > 70 && usdInr < 130) {
                            Log.d(TAG, "SUCCESS: frankfurter.app - USD/INR: " + usdInr);
                            prefs.edit().putFloat("last_usd_inr", (float) usdInr).apply();
                            return usdInr;
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "frankfurter.app failed: " + e.getMessage());
        }
        
        // Try Source 4: fixer.io alternative - currencyapi.com (free tier)
        try {
            Log.d(TAG, "Trying api.currencyapi.com for USD/INR...");
            String json = get("https://api.currencyapi.com/v3/latest?apikey=&base_currency=USD&currencies=INR");
            if (json != null) {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                if (root.has("data")) {
                    JsonObject data = root.getAsJsonObject("data");
                    if (data.has("INR")) {
                        JsonObject inrObj = data.getAsJsonObject("INR");
                        if (inrObj.has("value")) {
                            usdInr = inrObj.get("value").getAsDouble();
                            if (usdInr > 70 && usdInr < 130) {
                                Log.d(TAG, "SUCCESS: currencyapi.com - USD/INR: " + usdInr);
                                prefs.edit().putFloat("last_usd_inr", (float) usdInr).apply();
                                return usdInr;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "currencyapi.com failed: " + e.getMessage());
        }
        
        // Try Source 5: exchangeratesapi.io (free tier)
        try {
            Log.d(TAG, "Trying exchangeratesapi.io for USD/INR...");
            String json = get("https://api.exchangeratesapi.io/latest?base=USD&symbols=INR");
            if (json != null) {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                if (root.has("rates")) {
                    JsonObject rates = root.getAsJsonObject("rates");
                    if (rates.has("INR")) {
                        usdInr = rates.get("INR").getAsDouble();
                        if (usdInr > 70 && usdInr < 130) {
                            Log.d(TAG, "SUCCESS: exchangeratesapi.io - USD/INR: " + usdInr);
                            prefs.edit().putFloat("last_usd_inr", (float) usdInr).apply();
                            return usdInr;
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "exchangeratesapi.io failed: " + e.getMessage());
        }
        
        Log.e(TAG, "ALL USD/INR APIs FAILED - Using cached rate");
        return 0;
    }

    private double getLastKnownUsdInr() {
        return prefs.getFloat("last_usd_inr", 93.0315f);
    }

    private String get(String url) {
        try {
            Response r = client.newCall(
                    new Request.Builder().url(url).build()).execute();
            if (!r.isSuccessful() || r.body() == null) {
                Log.w(TAG, "HTTP " + r.code() + " for " + url);
                return null;
            }
            return r.body().string();
        } catch (Exception e) {
            Log.e(TAG, "GET " + url + ": " + e.getMessage());
            return null;
        }
    }

    private void cachePrice(MetalPrice price) {
        // Calculate USD/INR change from previous cached price
        MetalPrice cached = getCachedPrice();
        if (cached != null) {
            price.chgUsdInr = price.usdInr - cached.usdInr;
            
            // Update high/low for the day
            price.usdInrHigh = Math.max(price.usdInr, cached.usdInrHigh);
            price.usdInrLow = Math.min(price.usdInr, cached.usdInrLow);
            price.goldUsdHigh = Math.max(price.xauUsd, cached.goldUsdHigh);
            price.goldUsdLow = Math.min(price.xauUsd, cached.goldUsdLow);
            price.silverUsdHigh = Math.max(price.xagUsd, cached.silverUsdHigh);
            price.silverUsdLow = Math.min(price.xagUsd, cached.silverUsdLow);
        }
        
        prefs.edit()
                .putString(AppConstants.PREF_CACHED_PRICE, gson.toJson(price))
                .putLong(AppConstants.PREF_LAST_FETCH_TIME, System.currentTimeMillis())
                .apply();
    }

    public MetalPrice getCachedPrice() {
        String json = prefs.getString(AppConstants.PREF_CACHED_PRICE, null);
        if (json == null) return null;
        try { return gson.fromJson(json, MetalPrice.class); }
        catch (Exception e) { return null; }
    }

    public long getLastFetchTime() {
        return prefs.getLong(AppConstants.PREF_LAST_FETCH_TIME, 0);
    }
}
