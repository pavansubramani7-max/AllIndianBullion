package com.aib.allindianbullion.utils;

public class PriceCalculator {

    public static double karatPrice(double gold24kPer10g, String karat, String unit) {
        double multiplier = AppConstants.KARAT_MULTIPLIER.containsKey(karat)
                ? AppConstants.KARAT_MULTIPLIER.get(karat) : 1.0;
        double per10g = gold24kPer10g * multiplier;
        switch (unit) {
            case "1g":    return per10g / 10;
            case "10g":   return per10g;
            case "tola":  return (per10g / 10) * AppConstants.TOLA_GRAMS;
            case "ounce": return (per10g / 10) * AppConstants.OUNCE_GRAMS;
            default:      return per10g;
        }
    }

    public static double estimateJewelleryPct(double ratePerGram, double weight,
                                               double makingPct, double gstPct) {
        double base   = ratePerGram * weight;
        double making = base * (makingPct / 100.0);
        double gst    = (base + making) * (gstPct / 100.0);
        return base + making + gst;
    }

    public static double estimateJewelleryFixed(double ratePerGram, double weight,
                                                 double makingFixed, double gstPct) {
        double base = ratePerGram * weight;
        double gst  = (base + makingFixed) * (gstPct / 100.0);
        return base + makingFixed + gst;
    }

    public static double spreadProfit(double buyRate, double sellRate, double weight) {
        return (sellRate - buyRate) * weight;
    }

    public static double tcsAmount(double txnAmount, double tcsPct) {
        return txnAmount * (tcsPct / 100.0);
    }

    public static double tdsAmount(double txnAmount, double tdsPct) {
        return txnAmount * (tdsPct / 100.0);
    }

    public static double convertUnit(double amount, String fromUnit, String toUnit) {
        double grams = toGrams(amount, fromUnit);
        return fromGrams(grams, toUnit);
    }

    private static double toGrams(double amount, String unit) {
        switch (unit) {
            case "gram":  return amount;
            case "10g":   return amount * 10;
            case "kg":    return amount * 1000;
            case "tola":  return amount * AppConstants.TOLA_GRAMS;
            case "ounce": return amount * AppConstants.OUNCE_GRAMS;
            default:      return amount;
        }
    }

    private static double fromGrams(double grams, String unit) {
        switch (unit) {
            case "gram":  return grams;
            case "10g":   return grams / 10;
            case "kg":    return grams / 1000;
            case "tola":  return grams / AppConstants.TOLA_GRAMS;
            case "ounce": return grams / AppConstants.OUNCE_GRAMS;
            default:      return grams;
        }
    }
}
