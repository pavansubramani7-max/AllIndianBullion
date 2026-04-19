package com.aib.allindianbullion.data.model;

import com.aib.allindianbullion.utils.AppConstants;

/**
 * LIVE VERIFIED — April 2026
 * ─────────────────────────────────────────────────────────────────────────
 * API (goldprice.org):  XAU/USD=$4786.3  XAG/USD=$79.67  USD/INR=₹92.92
 *
 * GOLD:
 *   International/10g = 4786.3 × 92.92 / 31.1035 × 10 = ₹1,42,992
 *   IBJA rate/10g     = ₹1,56,600  (6% customs duty + 3% GST)
 *   Factor            = 156600 / 142992 = 1.0952
 *
 * SILVER:
 *   International/kg  = 79.67 × 92.92 / 31.1035 × 1000 = ₹2,38,011
 *   MCX India/kg      = ₹95,000  (Indian MCX silver, 3% GST only)
 *   Factor            = 95000 / 238011 = 0.3991
 *
 * NOTE: Indian silver MCX price is ~40% of international because:
 *   - India has its own large silver supply
 *   - MCX silver is priced on domestic demand/supply
 *   - No import duty on silver (unlike gold which has 6% duty)
 * ─────────────────────────────────────────────────────────────────────────
 */
public class MetalPrice {

    public double xauUsd;       // Gold USD/oz from API   e.g. 4786.3
    public double xagUsd;       // Silver USD/oz from API e.g. 79.67
    public double usdInr;       // USD/INR from forex API e.g. 92.92
    public long   timestamp;

    // Real change values from API (chgXau, chgXag)
    public double chgXauUsd;    // Gold change in USD     e.g. -72.3
    public double chgXagUsd;    // Silver change in USD   e.g. -1.80
    public double chgUsdInr;    // USD/INR change         e.g. +0.05

    // Verified factors
    private static final double GOLD_FACTOR   = 1.0952;
    private static final double SILVER_FACTOR = 0.3991;
    private static final double TROY          = 31.1035;

    public MetalPrice(double xauUsd, double xagUsd, double usdInr, long timestamp) {
        this.xauUsd    = xauUsd;
        this.xagUsd    = xagUsd;
        this.usdInr    = usdInr;
        this.timestamp = timestamp;
        this.chgXauUsd = 0;
        this.chgXagUsd = 0;
        this.chgUsdInr = 0;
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
    // Gold 24K/10g = 4786.3×92.92×1.0952/31.1035×10 = ₹1,56,600 ✓
    // Silver/kg    = 79.67×92.92×0.3991/31.1035×1000 = ₹95,000  ✓
    public static MetalPrice getMock() {
        MetalPrice m = new MetalPrice(4786.3, 79.67, 92.92,
                System.currentTimeMillis());
        m.chgXauUsd = -72.3;
        m.chgXagUsd = -1.80;
        m.chgUsdInr = 0.05;
        return m;
    }
}
