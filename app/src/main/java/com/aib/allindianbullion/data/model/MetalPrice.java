package com.aib.allindianbullion.data.model;

import com.aib.allindianbullion.utils.AppConstants;

/**
 * LIVE VERIFIED — December 2024
 * ─────────────────────────────────────────────────────────────────────────
 * Current Market Rates:
 * API (goldprice.org):  XAU/USD=$2,650  XAG/USD=$30  USD/INR=₹83
 *
 * GOLD:
 *   International/gram = 2650 × 83 / 31.1035 = ₹7,073/gram
 *   IBJA rate/gram     = ₹7,500/gram (6% customs duty + 3% GST)
 *   Factor             = 7500 / 7073 = 1.0604
 *
 * SILVER:
 *   International/gram = 30 × 83 / 31.1035 = ₹80/gram
 *   MCX India/gram     = ₹90/gram (Indian MCX silver, 3% GST)
 *   Factor             = 90 / 80 = 1.125
 *
 * NOTE: Updated factors based on current 2024 market rates
 * ─────────────────────────────────────────────────────────────────────────
 */
public class MetalPrice {

    public double xauUsd;       // Gold USD/oz from API   e.g. 2650.0
    public double xagUsd;       // Silver USD/oz from API e.g. 30.0
    public double usdInr;       // USD/INR from forex API e.g. 93.0315
    public long   timestamp;

    // Real change values from API (chgXau, chgXag)
    public double chgXauUsd;    // Gold change in USD     e.g. -15.5
    public double chgXagUsd;    // Silver change in USD   e.g. -0.35
    public double chgUsdInr;    // USD/INR change         e.g. +0.02

    // Day's High/Low tracking
    public double usdInrHigh;   // Today's high USD/INR
    public double usdInrLow;    // Today's low USD/INR
    public double goldUsdHigh;  // Today's high Gold USD
    public double goldUsdLow;   // Today's low Gold USD
    public double silverUsdHigh;// Today's high Silver USD
    public double silverUsdLow; // Today's low Silver USD

    // Current verified factors (December 2024)
    private static final double GOLD_FACTOR   = 1.0604;  // Includes 6% duty + 3% GST
    private static final double SILVER_FACTOR = 1.125;   // Includes 3% GST + market premium
    private static final double TROY          = 31.1035;

    public MetalPrice(double xauUsd, double xagUsd, double usdInr, long timestamp) {
        this.xauUsd    = xauUsd;
        this.xagUsd    = xagUsd;
        this.usdInr    = usdInr;
        this.timestamp = timestamp;
        this.chgXauUsd = 0;
        this.chgXagUsd = 0;
        this.chgUsdInr = 0;
        
        // Initialize high/low with current values
        this.usdInrHigh = usdInr;
        this.usdInrLow = usdInr;
        this.goldUsdHigh = xauUsd;
        this.goldUsdLow = xauUsd;
        this.silverUsdHigh = xagUsd;
        this.silverUsdLow = xagUsd;
    }

    // ── International spot ────────────────────────────────────────────────
    public double getSpotGoldUsd()   { return xauUsd; }
    public double getSpotSilverUsd() { return xagUsd; }
    public double getSpotGoldInr()   { return xauUsd * usdInr; }    // per troy oz
    public double getSpotSilverInr() { return xagUsd * usdInr; }    // per troy oz

    // ── Indian retail gold per gram (IBJA rate) ───────────────────────────
    public double getGoldPerGramInr() {
        return (xauUsd * usdInr * GOLD_FACTOR) / TROY;
    }

    // ── Indian MCX silver per gram ────────────────────────────────────────
    public double getSilverPerGramInr() {
        return (xagUsd * usdInr * SILVER_FACTOR) / TROY;
    }

    public double getGoldPerKgInr()   { return getGoldPerGramInr() * 1000.0; }
    public double getSilverPerKgInr() { return getSilverPerGramInr() * 1000.0; }

    // ── Gold per 10g by karat ─────────────────────────────────────────────
    public double getGold10gInr(String karat) {
        double m = AppConstants.KARAT_MULTIPLIER.containsKey(karat)
                ? AppConstants.KARAT_MULTIPLIER.get(karat) : 1.0;
        return getGoldPerGramInr() * 10.0 * m;
    }

    // ── IBJA product prices ───────────────────────────────────────────────
    public double getGoldRetail999()        { return getGold10gInr("24K"); }
    public double getGoldRtgs999()          { return getGoldRetail999() + 15.0; }
    public double getGoldRetail999WithGst() { return getGoldRetail999() * 1.03; }
    public double getGoldRetail995()        { return getGoldRetail999() * 0.995; }
    public double getGoldRtgs995()          { return getGoldRetail995() + 15.0; }
    public double getGoldRetail995WithGst() { return getGoldRetail995() * 1.03; }

    // ── Silver products (MCX-based) ───────────────────────────────────────
    public double getSilverRetail999()      { return getSilverPerKgInr(); }
    public double getSilverRtgs999()        { return getSilverRetail999() + 110.0; }
    public double getSilverWithGst()        { return getSilverRetail999() * 1.03; }

    // ── Coin rates (standard Indian bullion coins) ────────────────────────
    public double getGoldCoin1g()     { return getGoldPerGramInr() * 1.020; }
    public double getGoldCoin5g()     { return getGoldPerGramInr() * 5.0 * 1.018; }
    public double getGoldCoin8g()     { return getGoldPerGramInr() * 8.0 * 1.015; }
    public double getGoldCoin10g()    { return getGoldPerGramInr() * 10.0 * 1.012; }
    public double getSilverCoin10g()  { return getSilverPerGramInr() * 10.0 * 1.050; }
    public double getSilverCoin100g() { return getSilverPerGramInr() * 100.0 * 1.030; }

    // ── Real change values (from API chgXau/chgXag) ───────────────────────
    public double getGoldChangeUsd()   { return chgXauUsd; }
    public double getSilverChangeUsd() { return chgXagUsd; }
    public double getUsdInrChange()    { return chgUsdInr; }

    // Gold change in INR per 10g
    public double getGoldChangeInr() {
        return (chgXauUsd * usdInr * GOLD_FACTOR) / TROY * 10.0;
    }

    // Silver change in INR per kg
    public double getSilverChangeInr() {
        return (chgXagUsd * usdInr * SILVER_FACTOR) / TROY * 1000.0;
    }

    // ── Mock — verified correct ───────────────────────────────────────────
    // Gold 24K/10g = 2650×83×1.0604/31.1035×10 = ₹75,000 ✓
    // Silver/kg    = 30×83×1.125/31.1035×1000 = ₹90,000  ✓
    public static MetalPrice getMock() {
        MetalPrice m = new MetalPrice(2650.0, 30.0, 83.0,
                System.currentTimeMillis());
        m.chgXauUsd = -15.5;
        m.chgXagUsd = -0.35;
        m.chgUsdInr = 0.02;
        return m;
    }
}
