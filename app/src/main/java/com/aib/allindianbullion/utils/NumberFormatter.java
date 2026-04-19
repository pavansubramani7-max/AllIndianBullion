package com.aib.allindianbullion.utils;

import java.text.NumberFormat;
import java.util.Locale;

public class NumberFormatter {

    private static final Locale INDIA = new Locale("en", "IN");
    private static final NumberFormat INR_FORMAT = NumberFormat.getCurrencyInstance(INDIA);

    static {
        INR_FORMAT.setMaximumFractionDigits(0);
        INR_FORMAT.setMinimumFractionDigits(0);
    }

    public static String formatINR(double amount) {
        return INR_FORMAT.format(amount);
    }

    public static String formatINRNoSymbol(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(INDIA);
        nf.setMaximumFractionDigits(0);
        nf.setMinimumFractionDigits(0);
        return nf.format(amount);
    }

    public static String formatCompact(double amount) {
        if (amount >= 10_000_000) return String.format(INDIA, "₹%.2fCr", amount / 10_000_000);
        if (amount >= 100_000)    return String.format(INDIA, "₹%.2fL",  amount / 100_000);
        return formatINR(amount);
    }

    public static String formatChange(double change) {
        String abs = formatINRNoSymbol(Math.abs(change));
        return change >= 0 ? "▲ " + abs : "▼ " + abs;
    }

    public static String formatGoldRate(double perGram, String unit) {
        double value;
        switch (unit) {
            case "1g":    value = perGram; break;
            case "10g":   value = perGram * 10; break;
            case "tola":  value = perGram * AppConstants.TOLA_GRAMS; break;
            case "ounce": value = perGram * AppConstants.OUNCE_GRAMS; break;
            case "kg":    value = perGram * 1000; break;
            default:      value = perGram * 10;
        }
        return formatINR(value);
    }
}
