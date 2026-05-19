package com.aib.allindianbullion.data.model;

import com.aib.allindianbullion.utils.AppConstants;

public class MetalPrice {

    // ── International spot (USD/oz) ───────────────────────────────────────
    public double xauUsd, xagUsd, xptUsd, xpdUsd;

    // ── Forex ─────────────────────────────────────────────────────────────
    public double usdInr, eurUsd, gbpUsd, jpyUsd;

    // ── Day change ────────────────────────────────────────────────────────
    public double chgXauUsd, chgXagUsd, chgXptUsd, chgXpdUsd;
    public double chgUsdInr, chgEurUsd, chgGbpUsd;

    // ── Day High / Low ────────────────────────────────────────────────────
    public double usdInrHigh, usdInrLow;
    public double goldUsdHigh, goldUsdLow;
    public double silverUsdHigh, silverUsdLow;
    public double platUsdHigh, platUsdLow;
    public double palUsdHigh, palUsdLow;

    // ── Indian market ─────────────────────────────────────────────────────
    public double mcxGold, mcxSilver, mcxGoldChange, mcxSilverChange;
    public double mcxGoldHigh, mcxGoldLow, mcxSilverHigh, mcxSilverLow;
    public double ibjaGold999, ibjaGold995, ibjaSilver;
    public boolean indianPricesLive;
    public double sensex, nifty50;
    public double crudeBrent, crudeWti, naturalGas;
    // ── Buy/Sell spreads (Ambica Aspot — ALL TAX INCLUSIVE) ────────────────────────
    // GOLD PRODUCTS per KG (all-tax incl.)
    public double gold999Imp1kgTodayBuy,   gold999Imp1kgTodaySell;
    public double gold999Imp200gmsTodayBuy, gold999Imp200gmsTodaySell;
    public double indGold999_1kgTomBuy,    indGold999_1kgTomSell;
    public double indGold999_200gmsTomBuy, indGold999_200gmsTomSell;
    public double gold995Bar1kgBuy,        gold995Bar1kgSell;
    public double goldMktBuy,              goldMktSell;
    // SILVER PRODUCTS per KG (all-tax incl.)
    public double silver999_30kgTodayBuy,  silver999_30kgTodaySell;
    public double mSilver999_5kgTodayBuy,  mSilver999_5kgTodaySell;
    public double silverMktBuy,            silverMktSell;
    // Legacy convenience fields (kept for backward compat)
    public double gold999ImpBuy,  gold999ImpSell;
    public double gold995BarBuy,  gold995BarSell;
    public double silverBuy,      silverSell;
    public double gold999ImpBuyGst,  gold999ImpSellGst;
    public double silverBuyGst,      silverSellGst;
    // GOLD FUTURES
    public double goldFutureBid,  goldFutureAsk;
    public double goldFutureHigh, goldFutureLow;
    // SILVER FUTURES
    public double silverFutureBid,  silverFutureAsk;
    public double silverFutureHigh, silverFutureLow;
    // GOLD NEXT
    public double goldNextBid,  goldNextAsk;
    public double goldNextHigh, goldNextLow;
    // SILVER NEXT
    public double silverNextBid,  silverNextAsk;
    public double silverNextHigh, silverNextLow;
    // SPOT USD (from Ambica)
    public double ambicaGoldSpotBid,  ambicaGoldSpotAsk;
    public double ambicaGoldSpotHigh, ambicaGoldSpotLow;
    public double ambicaSilverSpotBid,  ambicaSilverSpotAsk;
    public double ambicaSilverSpotHigh, ambicaSilverSpotLow;
    public double ambicaInrSpotBid,  ambicaInrSpotAsk;
    public double ambicaInrSpotHigh, ambicaInrSpotLow;

    // ── GST-inclusive IBJA retail rates ───────────────────────────────────────
    public double ibjaGold999Gst;   // per 10g incl. 3% GST
    public double ibjaGold995Gst;
    public double ibjaSilverGst;    // per kg incl. 3% GST

    // ── Source metadata ───────────────────────────────────────────────────────────────
    public boolean ambicaLive = false;
    public String  priceSourceLabel = "";

    // ── City arrays (25 cities) ───────────────────────────────────────────
    public double[] cityGold24k      = new double[25];
    public double[] cityGold22k      = new double[25];
    public double[] citySilverKg     = new double[25];
    public double[] cityGoldChange   = new double[25];
    public double[] citySilverChange = new double[25];

    // ── Crypto ────────────────────────────────────────────────────────────
    public double btcUsd, ethUsd;

    public long timestamp;

    // ── Indian duty structure (Budget 2024) ───────────────────────────────
    private static final double TROY             = 31.1035;
    private static final double IMPORT_DUTY      = 0.069;
    private static final double GST_RATE         = 0.03;
    private static final double INDIA_MULTIPLIER = (1 + IMPORT_DUTY) * (1 + GST_RATE);
    private static final double MCX_MULTIPLIER   = (1 + IMPORT_DUTY);

    public MetalPrice(double xauUsd, double xagUsd, double usdInr, long timestamp) {
        this.xauUsd = xauUsd; this.xagUsd = xagUsd;
        this.usdInr = usdInr; this.timestamp = timestamp;
        this.goldUsdHigh = xauUsd; this.goldUsdLow = xauUsd;
        this.silverUsdHigh = xagUsd; this.silverUsdLow = xagUsd;
        this.usdInrHigh = usdInr; this.usdInrLow = usdInr;
    }

    // ── Spot prices ───────────────────────────────────────────────────────
    public double getSpotGoldInr()          { return xauUsd * usdInr; }
    public double getSpotSilverInr()        { return xagUsd * usdInr; }
    public double getSpotGoldPerGramInr()   { return (xauUsd * usdInr) / TROY; }
    public double getSpotSilverPerGramInr() { return (xagUsd * usdInr) / TROY; }

    // ── Indian retail per gram (spot + duty + GST) ────────────────────────
    public double getGoldPerGramInr()   { return (xauUsd * usdInr * INDIA_MULTIPLIER) / TROY; }
    public double getSilverPerGramInr() { return (xagUsd * usdInr * INDIA_MULTIPLIER) / TROY; }
    public double getPlatPerGramInr()   { return xptUsd > 0 ? (xptUsd * usdInr * INDIA_MULTIPLIER) / TROY : 0; }
    public double getPalPerGramInr()    { return xpdUsd > 0 ? (xpdUsd * usdInr * INDIA_MULTIPLIER) / TROY : 0; }
    public double getGoldPerKgInr()     { return getGoldPerGramInr() * 1000; }
    public double getSilverPerKgInr()   { return getSilverPerGramInr() * 1000; }

    // ── MCX per gram (duty only, no GST) ─────────────────────────────────
    public double getMcxGoldPerGramInr()   { return (xauUsd * usdInr * MCX_MULTIPLIER) / TROY; }
    public double getMcxSilverPerGramInr() { return (xagUsd * usdInr * MCX_MULTIPLIER) / TROY; }

    // ── Gold per 10g by karat ─────────────────────────────────────────────
    public double getGold10gInr(String karat) {
        double m = AppConstants.KARAT_MULTIPLIER.containsKey(karat)
                ? AppConstants.KARAT_MULTIPLIER.get(karat) : 1.0;
        return getGoldPerGramInr() * 10.0 * m;
    }

    // ── IBJA products ─────────────────────────────────────────────────────
    public double getGoldRetail999()        { return getGold10gInr("24K"); }
    public double getGoldRetail995()        { return getGoldRetail999() * 0.995; }
    public double getGoldRtgs999()          { return getGoldRetail999() + 15; }
    public double getGoldRtgs995()          { return getGoldRetail995() + 15; }
    public double getGoldRetail999WithGst() { return getGoldRetail999() * 1.03; }
    public double getGoldRetail995WithGst() { return getGoldRetail995() * 1.03; }
    public double getSilverRetail999()      { return getSilverPerKgInr(); }
    public double getSilverRtgs999()        { return getSilverRetail999() + 110; }
    public double getSilverWithGst()        { return getSilverRetail999() * 1.03; }

    // ── MCX / IBJA (use fetched if available, else derive) ────────────────
    public double getMcxGold()     { return mcxGold     > 0 ? mcxGold     : getMcxGoldPerGramInr() * 10; }
    public double getMcxSilver()   { return mcxSilver   > 0 ? mcxSilver   : getMcxSilverPerGramInr() * 1000; }
    public double getIbjaGold999() { return ibjaGold999 > 0 ? ibjaGold999 : getGoldRetail999(); }
    public double getIbjaGold995() { return ibjaGold995 > 0 ? ibjaGold995 : getGoldRetail995(); }
    public double getIbjaSilver()  { return ibjaSilver  > 0 ? ibjaSilver  : getSilverRetail999(); }

    // ── GST-inclusive getters (always correct) ────────────────────────────
    public double getIbjaGold999WithGst() { return ibjaGold999Gst > 0 ? ibjaGold999Gst : getIbjaGold999() * (1 + GST_RATE); }
    public double getIbjaGold995WithGst() { return ibjaGold995Gst > 0 ? ibjaGold995Gst : getIbjaGold995() * (1 + GST_RATE); }
    public double getIbjaSilverWithGst()  { return ibjaSilverGst  > 0 ? ibjaSilverGst  : getIbjaSilver()  * (1 + GST_RATE); }
    public double getGold10gInrGst(String karat) { return getGold10gInr(karat) * (1 + GST_RATE); }
    public double getGoldPerGramInrGst()   { return getGoldPerGramInr()   * (1 + GST_RATE); }
    public double getSilverPerGramInrGst() { return getSilverPerGramInr() * (1 + GST_RATE); }
    public double getSilverPerKgInrGst()   { return getSilverPerKgInr()   * (1 + GST_RATE); }
    // Ambica buy/sell with GST
    public double getGold999BuyGst()  { return gold999ImpBuyGst  > 0 ? gold999ImpBuyGst  : getIbjaGold999() * 100 * 0.999 * (1 + GST_RATE); }
    public double getGold999SellGst() { return gold999ImpSellGst > 0 ? gold999ImpSellGst : getIbjaGold999() * 100 * 1.011 * (1 + GST_RATE); }
    public double getSilverBuyGst()   { return silverBuyGst  > 0 ? silverBuyGst  : getIbjaSilver() * 0.998 * (1 + GST_RATE); }
    public double getSilverSellGst()  { return silverSellGst > 0 ? silverSellGst : getIbjaSilver() * 1.019 * (1 + GST_RATE); }
    // Source label
    public String getSourceLabel() {
        if (ambicaLive) return "Ambica Aspot + Yahoo Finance";
        if (indianPricesLive) return "MCX Yahoo + IBJA Live";
        return priceSourceLabel.isEmpty() ? "Yahoo Finance (Derived)" : priceSourceLabel;
    }

    // ── Coin rates ────────────────────────────────────────────────────────
    public double getGoldCoin1g()     { return getGoldPerGramInr() * 1.020; }
    public double getGoldCoin5g()     { return getGoldPerGramInr() * 5   * 1.018; }
    public double getGoldCoin8g()     { return getGoldPerGramInr() * 8   * 1.015; }
    public double getGoldCoin10g()    { return getGoldPerGramInr() * 10  * 1.012; }
    public double getSilverCoin10g()  { return getSilverPerGramInr() * 10  * 1.050; }
    public double getSilverCoin100g() { return getSilverPerGramInr() * 100 * 1.030; }

    // ── Change helpers ────────────────────────────────────────────────────
    public double getGoldChangeUsd()   { return chgXauUsd; }
    public double getSilverChangeUsd() { return chgXagUsd; }
    public double getUsdInrChange()    { return chgUsdInr; }
    public double getGoldChangeInr()   { return (chgXauUsd * usdInr * INDIA_MULTIPLIER) / TROY * 10; }
    public double getSilverChangeInr() { return (chgXagUsd * usdInr * INDIA_MULTIPLIER) / TROY * 1000; }

    // ── Gold:Silver ratio ─────────────────────────────────────────────────
    public double getGoldSilverRatio() { return xagUsd > 0 ? xauUsd / xagUsd : 0; }

    // ── Mock for fallback ─────────────────────────────────────────────────
    public static MetalPrice getMock() {
        // Real market values May 2026 — XAU≈$4500/oz, INR≈96.5, Gold/10g≈₹159000
        MetalPrice m = new MetalPrice(4500.0, 74.5, 96.50, System.currentTimeMillis());
        m.xptUsd = 1050.0; m.xpdUsd = 1000.0;
        m.eurUsd = 1.1200; m.gbpUsd = 1.3400; m.jpyUsd = 145.0;
        m.chgXauUsd = -12.5; m.chgXagUsd = -0.35;
        m.goldUsdHigh = 4550.0; m.goldUsdLow = 4480.0;
        m.silverUsdHigh = 75.5; m.silverUsdLow = 73.5;
        m.usdInrHigh = 96.82; m.usdInrLow = 96.28;
        m.sensex = 82000.0; m.nifty50 = 24800.0;
        m.crudeBrent = 65.0; m.crudeWti = 62.0; m.naturalGas = 3.2;
        m.btcUsd = 103000; m.ethUsd = 2400;
        m.mcxGold   = m.getMcxGoldPerGramInr() * 10;
        m.mcxSilver = m.getMcxSilverPerGramInr() * 1000;
        m.mcxGoldHigh   = m.mcxGold   * 1.006;
        m.mcxGoldLow    = m.mcxGold   * 0.994;
        m.mcxSilverHigh = m.mcxSilver * 1.008;
        m.mcxSilverLow  = m.mcxSilver * 0.992;
        m.mcxGoldChange   = -350;
        m.mcxSilverChange = -1200;
        m.ibjaGold999 = m.getGoldRetail999();
        m.ibjaGold995 = m.getGoldRetail995();
        m.ibjaSilver  = m.getSilverRetail999();
        m.indianPricesLive = false;
        m.ambicaLive = false;
        m.priceSourceLabel = "Mock Data";
        // GST-inclusive IBJA
        m.ibjaGold999Gst = m.ibjaGold999 * 1.03;
        m.ibjaGold995Gst = m.ibjaGold995 * 1.03;
        m.ibjaSilverGst  = m.ibjaSilver  * 1.03;
        // Buy/sell spreads (duty incl, excl GST)
        m.gold999ImpBuy  = m.ibjaGold999 * 100 * 0.999;
        m.gold999ImpSell = m.ibjaGold999 * 100 * 1.011;
        m.gold995BarBuy  = m.ibjaGold995 * 100 * 0.999;
        m.gold995BarSell = m.ibjaGold995 * 100 * 1.008;
        m.silverBuy  = m.ibjaSilver * 0.998;
        m.silverSell = m.ibjaSilver * 1.019;
        // GST on spreads
        m.gold999ImpBuyGst  = m.gold999ImpBuy  * 1.03;
        m.gold999ImpSellGst = m.gold999ImpSell * 1.03;
        m.silverBuyGst  = m.silverBuy  * 1.03;
        m.silverSellGst = m.silverSell * 1.03;
        double[] offsets = {50,80,100,30,90,20,60,-10,40,70,110,100,-20,30,80,0,130,90,50,40,-30,50,60,70,10};
        for (int i = 0; i < 25; i++) {
            m.cityGold24k[i]      = m.ibjaGold999 + offsets[i];
            m.cityGold22k[i]      = m.ibjaGold999 * (22.0/24.0) + offsets[i] * (22.0/24.0);
            m.citySilverKg[i]     = m.ibjaSilver  + offsets[i] * 10;
            m.cityGoldChange[i]   = m.mcxGoldChange   + offsets[i] * 0.1;
            m.citySilverChange[i] = m.mcxSilverChange + offsets[i];
        }
        return m;
    }
}
