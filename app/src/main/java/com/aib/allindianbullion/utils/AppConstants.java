package com.aib.allindianbullion.utils;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AppConstants {

    public static final String EXCHANGE_RATE_URL  = "https://open.er-api.com/v6/latest/USD";
    public static final String GOLD_PRICE_ORG_URL = "https://data-asg.goldprice.org/dbXRates/USD";

    // ── Refresh intervals ─────────────────────────────────────────────────
    public static final int REFRESH_INTERVAL_MS        = 1_000;   // 1s  — UI tick
    public static final int NETWORK_FETCH_INTERVAL_MS  = 30_000;  // 30s — real network fetch
    public static final int REFRESH_INTERVAL_INDIAN_MS = 30_000;  // 30s — Indian rates (Ambica+MCX)

    // SharedPrefs keys
    public static final String PREF_CACHED_PRICE    = "cached_metal_price";
    public static final String PREF_LAST_FETCH_TIME = "last_fetch_time";

    // Gold/Silver constants
    public static final double TOLA_GRAMS  = 11.6638;
    public static final double OUNCE_GRAMS = 31.1035;

    public static final Map<String, Double> KARAT_MULTIPLIER = new LinkedHashMap<String, Double>() {{
        put("24K", 1.0000);
        put("23K", 0.9583);
        put("22K", 0.9167);
        put("20K", 0.8333);
        put("18K", 0.7500);
        put("14K", 0.5833);
    }};

    public static final List<String[]> INDIAN_STATES = Arrays.asList(
            new String[]{"Andhra Pradesh",   "Hyderabad"},
            new String[]{"Assam",            "Guwahati"},
            new String[]{"Bihar",            "Patna"},
            new String[]{"Chandigarh",       "Chandigarh"},
            new String[]{"Chhattisgarh",     "Raipur"},
            new String[]{"Delhi",            "Delhi"},
            new String[]{"Goa",              "Panaji"},
            new String[]{"Gujarat",          "Ahmedabad"},
            new String[]{"Haryana",          "Ambala"},
            new String[]{"Himachal Pradesh", "Shimla"},
            new String[]{"Jammu & Kashmir",  "Jammu"},
            new String[]{"Jharkhand",        "Ranchi"},
            new String[]{"Karnataka",        "Bangalore"},
            new String[]{"Kerala",           "Thiruvananthapuram"},
            new String[]{"Madhya Pradesh",   "Bhopal"},
            new String[]{"Maharashtra",      "Mumbai"},
            new String[]{"Manipur",          "Imphal"},
            new String[]{"Odisha",           "Bhubaneswar"},
            new String[]{"Punjab",           "Amritsar"},
            new String[]{"Rajasthan",        "Jaipur"},
            new String[]{"Tamil Nadu",       "Chennai"},
            new String[]{"Telangana",        "Hyderabad"},
            new String[]{"Uttar Pradesh",    "Lucknow"},
            new String[]{"Uttarakhand",      "Dehradun"},
            new String[]{"West Bengal",      "Kolkata"}
    );
}
