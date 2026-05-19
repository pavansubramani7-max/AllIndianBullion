package com.aib.allindianbullion.ui.chat;

import android.util.Log;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.utils.NumberFormatter;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * AIBullionBot — Gemini-powered AI chatbot for bullion queries.
 *
 * Uses Google Gemini 1.5 Flash (free tier: 15 req/min, 1M tokens/day).
 * Get your free key at: https://aistudio.google.com/app/apikey
 *
 * Falls back to a smart rule-based engine when no key is set or network fails.
 */
public class AIBullionBot {

    private static final String TAG = "AIBullionBot";

    private static final String GEMINI_API_KEY = com.aib.allindianbullion.BuildConfig.GEMINI_API_KEY;
    private static final String GEMINI_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key="
        + GEMINI_API_KEY;

    public interface BotCallback {
        void onResponse(String reply);
        void onError(String fallback);
    }

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build();

    private MetalPrice currentPrice;

    public void setCurrentPrice(MetalPrice price) {
        this.currentPrice = price;
    }

    public void ask(String userMessage, BotCallback callback) {
        new Thread(() -> {
            try {
                // Always try Gemini first — fallback to rule-based on any error
                String systemContext = buildSystemContext();
                String prompt = systemContext + "\n\nUser: " + userMessage;

                JSONObject textPart = new JSONObject().put("text", prompt);
                JSONArray parts = new JSONArray().put(textPart);
                JSONObject content = new JSONObject().put("parts", parts);
                JSONArray contents = new JSONArray().put(content);

                JSONObject generationConfig = new JSONObject()
                        .put("temperature", 0.7)
                        .put("maxOutputTokens", 512);

                JSONObject body = new JSONObject()
                        .put("contents", contents)
                        .put("generationConfig", generationConfig);

                Request request = new Request.Builder()
                        .url(GEMINI_URL)
                        .post(RequestBody.create(body.toString(),
                                MediaType.parse("application/json")))
                        .build();

                Response response = client.newCall(request).execute();
                if (!response.isSuccessful() || response.body() == null) {
                    callback.onResponse(ruleBasedReply(userMessage));
                    return;
                }

                String json = response.body().string();
                JSONObject root = new JSONObject(json);
                String reply = root
                        .getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text");

                callback.onResponse(reply.trim());

            } catch (Exception e) {
                Log.e(TAG, "Gemini error: " + e.getMessage());
                callback.onResponse(ruleBasedReply(userMessage));
            }
        }).start();
    }

    // ── Build live price context for Gemini ──────────────────────────────
    private String buildSystemContext() {
        StringBuilder sb = new StringBuilder();
        sb.append("You are AIBullionBot, an expert AI assistant for All India Bullion (AIB). ");
        sb.append("You help users with gold, silver, bullion, jewellery, and Indian commodity market queries. ");
        sb.append("Be concise, friendly, and use ₹ for Indian prices. ");
        sb.append("Always mention that prices are live from IBJA/MCX. ");

        if (currentPrice != null) {
            sb.append("\n\nCURRENT LIVE PRICES (incl. 3% GST):\n");
            sb.append(String.format("Gold 24K (per 10g, +GST): %s\n",
                    NumberFormatter.formatINR(currentPrice.getIbjaGold999WithGst())));
            sb.append(String.format("Gold 22K (per 10g, +GST): %s\n",
                    NumberFormatter.formatINR(currentPrice.getGold10gInrGst("22K"))));
            sb.append(String.format("Silver (per kg, +GST): %s\n",
                    NumberFormatter.formatINR(currentPrice.getIbjaSilverWithGst())));
            sb.append(String.format("Gold USD: $%.2f/oz\n", currentPrice.xauUsd));
            sb.append(String.format("Silver USD: $%.3f/oz\n", currentPrice.xagUsd));
            sb.append(String.format("USD/INR: \u20b9%.4f\n", currentPrice.usdInr));
            sb.append(String.format("MCX Gold (pre-GST): %s\n",
                    NumberFormatter.formatINR(currentPrice.getMcxGold())));
            sb.append(String.format("MCX Silver (pre-GST): %s\n",
                    NumberFormatter.formatINR(currentPrice.getMcxSilver())));
            sb.append(String.format("Source: %s\n", currentPrice.getSourceLabel()));
            if (currentPrice.sensex > 0)
                sb.append(String.format("SENSEX: %.0f | NIFTY: %.0f\n",
                        currentPrice.sensex, currentPrice.nifty50));
            if (currentPrice.btcUsd > 0)
                sb.append(String.format("BTC: $%.0f | ETH: $%.0f\n",
                        currentPrice.btcUsd, currentPrice.ethUsd));
        }
        return sb.toString();
    }

    // ── Smart rule-based fallback (works without API key) ────────────────
    public String ruleBasedReply(String input) {
        String q = input.toLowerCase(Locale.US).trim();

        // Greetings
        if (q.matches(".*(hi|hello|hey|namaste|good morning|good evening).*"))
            return greet();

        // Gold price queries
        if (q.matches(".*(gold price|gold rate|sone ka bhav|gold today|24k|24 karat).*"))
            return goldPriceReply();

        // Silver price queries
        if (q.matches(".*(silver price|silver rate|chandi|silver today).*"))
            return silverPriceReply();

        // USD/INR
        if (q.matches(".*(usd|dollar|inr|rupee|forex|exchange rate).*"))
            return forexReply();

        // MCX
        if (q.matches(".*(mcx|futures|commodity exchange).*"))
            return mcxReply();

        // Karat / purity
        if (q.matches(".*(22k|22 karat|18k|18 karat|karat|purity|hallmark).*"))
            return karatReply(q);

        // GST / tax
        if (q.matches(".*(gst|tax|duty|import|tcs|tds).*"))
            return gstReply();

        // Calculator
        if (q.matches(".*(calculat|how much|price of \\d|cost of \\d|value of \\d).*"))
            return calcHint();

        // City rates
        if (q.matches(".*(city|mumbai|delhi|bangalore|chennai|kolkata|hyderabad|jaipur|pune).*"))
            return cityReply(q);

        // Investment advice
        if (q.matches(".*(invest|buy gold|should i buy|good time|market|trend).*"))
            return investmentReply();

        // IBJA
        if (q.matches(".*(ibja|india bullion|jewellers association).*"))
            return ibjaReply();

        // Platinum / Palladium
        if (q.matches(".*(platinum|palladium|plat|pall).*"))
            return platReply();

        // Crypto
        if (q.matches(".*(bitcoin|btc|ethereum|eth|crypto).*"))
            return cryptoReply();

        // Help
        if (q.matches(".*(help|what can you|features|options).*"))
            return helpReply();

        // Default
        return defaultReply();
    }

    private String greet() {
        String gold = currentPrice != null
                ? "\n\n\uD83E\uDD47 Gold 24K today: " + NumberFormatter.formatINR(currentPrice.getIbjaGold999WithGst()) + " /10g (incl. GST)"
                : "";
        return "Namaste! \uD83D\uDE4F I'm AIBullionBot, your personal bullion assistant.\n\n"
                + "I can help you with:\n"
                + "• Live gold & silver prices\n"
                + "• MCX & IBJA rates\n"
                + "• City-wise rates across India\n"
                + "• GST, TCS/TDS calculations\n"
                + "• Investment insights\n"
                + "• Karat & purity info"
                + gold;
    }

    private String goldPriceReply() {
        if (currentPrice == null) return "Fetching live gold prices... Please try again in a moment.";
        return String.format(
            "\uD83E\uDD47 Live Gold Rates (incl. 3%% GST)\n\n" +
            "24K (999) per 10g: %s\n" +
            "22K (916) per 10g: %s\n" +
            "18K (750) per 10g: %s\n\n" +
            "International: $%.2f/oz\n" +
            "USD/INR: \u20b9%.4f\n\n" +
            "MCX Gold (pre-GST): %s\n" +
            "Change today: %s\n" +
            "Source: %s",
            NumberFormatter.formatINR(currentPrice.getIbjaGold999WithGst()),
            NumberFormatter.formatINR(currentPrice.getGold10gInrGst("22K")),
            NumberFormatter.formatINR(currentPrice.getGold10gInrGst("18K")),
            currentPrice.xauUsd,
            currentPrice.usdInr,
            NumberFormatter.formatINR(currentPrice.getMcxGold()),
            NumberFormatter.formatChange(currentPrice.mcxGoldChange != 0
                    ? currentPrice.mcxGoldChange : currentPrice.getGoldChangeInr()),
            currentPrice.getSourceLabel()
        );
    }

    private String silverPriceReply() {
        if (currentPrice == null) return "Fetching live silver prices... Please try again.";
        return String.format(
            "\uD83E\uDD48 Live Silver Rates (incl. 3%% GST)\n\n" +
            "Silver 999 per kg: %s\n" +
            "Silver per gram: %s\n\n" +
            "International: $%.3f/oz\n" +
            "MCX Silver (pre-GST): %s\n" +
            "Change today: %s\n" +
            "Source: %s",
            NumberFormatter.formatINR(currentPrice.getIbjaSilverWithGst()),
            NumberFormatter.formatINR(currentPrice.getSilverPerGramInrGst()),
            currentPrice.xagUsd,
            NumberFormatter.formatINR(currentPrice.getMcxSilver()),
            NumberFormatter.formatChange(currentPrice.mcxSilverChange != 0
                    ? currentPrice.mcxSilverChange : currentPrice.getSilverChangeInr()),
            currentPrice.getSourceLabel()
        );
    }

    private String forexReply() {
        if (currentPrice == null) return "Fetching forex rates...";
        return String.format(
            "💱 Live Forex Rates\n\n" +
            "USD/INR: ₹%.4f\n" +
            "EUR/USD: %.4f\n" +
            "GBP/USD: %.4f\n\n" +
            "Day High: ₹%.4f\n" +
            "Day Low:  ₹%.4f\n\n" +
            "💡 A stronger rupee (lower USD/INR) generally means lower gold prices in India.",
            currentPrice.usdInr, currentPrice.eurUsd, currentPrice.gbpUsd,
            currentPrice.usdInrHigh, currentPrice.usdInrLow
        );
    }

    private String mcxReply() {
        if (currentPrice == null) return "Fetching MCX rates...";
        return String.format(
            "📊 MCX Live Rates\n\n" +
            "MCX Gold (near month): %s\n" +
            "MCX Silver (near month): %s\n\n" +
            "Gold Change: %s\n" +
            "Silver Change: %s\n\n" +
            "MCX prices include 9.35%% import duty but exclude 3%% GST (applicable on physical delivery).",
            NumberFormatter.formatINR(currentPrice.getMcxGold()),
            NumberFormatter.formatINR(currentPrice.getMcxSilver()),
            NumberFormatter.formatChange(currentPrice.mcxGoldChange),
            NumberFormatter.formatChange(currentPrice.mcxSilverChange)
        );
    }

    private String karatReply(String q) {
        if (currentPrice == null) return "Fetching prices...";
        String[] karats = {"24K","23K","22K","20K","18K","14K"};
        StringBuilder sb = new StringBuilder("\uD83D\uDC8E Gold by Karat (per 10g, incl. 3% GST)\n\n");
        for (String k : karats) {
            sb.append(String.format("%-4s \u2192 %s\n", k, NumberFormatter.formatINR(currentPrice.getGold10gInrGst(k))));
        }
        sb.append("\n\uD83D\uDCA1 22K (916) is most common for jewellery in India.\n");
        sb.append("24K (999) is used for coins, bars & investment.");
        return sb.toString();
    }

    private String gstReply() {
        String ambica = (currentPrice != null && currentPrice.ambicaLive)
                ? "\nAmbica Aspot Buy: " + NumberFormatter.formatINR(currentPrice.getGold999BuyGst()) + " /kg (incl. GST)"
                + "\nAmbica Aspot Sell: " + NumberFormatter.formatINR(currentPrice.getGold999SellGst()) + " /kg (incl. GST)\n"
                : "";
        return "\uD83E\uDDFE Gold & Silver Tax Structure (Budget 2024)\n\n" +
               "BCD (Basic Customs Duty): 6.00%\n" +
               "AIDC (Agri Infra Dev Cess): 0.30%\n" +
               "SWS (Social Welfare Surcharge): 0.60%\n" +
               "Effective Import Duty: 6.90%\n" +
               "GST on Gold/Silver: 3.00%\n" +
               "Total landed cost: 10.107%\n\n" +
               ambica +
               "TCS: 1% on purchase > \u20b92 lakh\n" +
               "TDS: 1% on purchase > \u20b91 lakh from seller\n\n" +
               "\uD83D\uDCA1 Use our Calculator tab for exact TCS/TDS amounts!";
    }

    private String calcHint() {
        return "🧮 Use the Calculator tab for:\n\n" +
               "• Unit converter (gram → tola → oz → kg)\n" +
               "• Making charges + GST calculator\n" +
               "• Buy/Sell spread & profit\n" +
               "• TCS/TDS calculator\n\n" +
               "Tap the Calculator icon in the bottom navigation!";
    }

    private String cityReply(String q) {
        if (currentPrice == null) return "Fetching city rates...";
        String city = "Mumbai";
        int idx = 15; // Mumbai default
        if (q.contains("delhi")) { city = "Delhi"; idx = 5; }
        else if (q.contains("bangalore")) { city = "Bangalore"; idx = 12; }
        else if (q.contains("chennai")) { city = "Chennai"; idx = 20; }
        else if (q.contains("kolkata")) { city = "Kolkata"; idx = 24; }
        else if (q.contains("hyderabad")) { city = "Hyderabad"; idx = 0; }
        else if (q.contains("jaipur")) { city = "Jaipur"; idx = 19; }
        else if (q.contains("pune")) { city = "Mumbai"; idx = 15; }

        double g24 = currentPrice.cityGold24k.length > idx ? currentPrice.cityGold24k[idx] : currentPrice.getIbjaGold999();
        double g22 = currentPrice.cityGold22k.length > idx ? currentPrice.cityGold22k[idx] : currentPrice.getGold10gInr("22K");
        double silv = currentPrice.citySilverKg.length > idx ? currentPrice.citySilverKg[idx] : currentPrice.getIbjaSilver();

        return String.format(
            "📍 %s Gold & Silver Rates\n\n" +
            "Gold 24K (per 10g): %s\n" +
            "Gold 22K (per 10g): %s\n" +
            "Silver (per kg):    %s\n\n" +
            "💡 Rates include local state taxes & making charges may vary by jeweller.\n" +
            "Check City Rates tab for all 25 cities!",
            city,
            NumberFormatter.formatINR(g24),
            NumberFormatter.formatINR(g22),
            NumberFormatter.formatINR(silv)
        );
    }

    private String investmentReply() {
        String goldStr = currentPrice != null
                ? NumberFormatter.formatINR(currentPrice.getIbjaGold999WithGst()) + " /10g (incl. GST)"
                : "N/A";
        return "📈 Gold Investment Insights\n\n" +
               "Current Gold 24K: " + goldStr + "\n\n" +
               "✅ Gold is a safe-haven asset — it tends to rise during:\n" +
               "  • Rupee depreciation (USD/INR ↑)\n" +
               "  • Global uncertainty & inflation\n" +
               "  • Festive season (Oct–Feb in India)\n\n" +
               "⚠️ Disclaimer: This is general information only, not financial advice. " +
               "Please consult a SEBI-registered advisor before investing.\n\n" +
               "💡 Sovereign Gold Bonds (SGBs) offer 2.5% annual interest + gold appreciation!";
    }

    private String ibjaReply() {
        return "🏛 About IBJA\n\n" +
               "India Bullion and Jewellers Association (IBJA) is the apex body " +
               "for the bullion trade in India.\n\n" +
               "• Sets daily reference rates for gold & silver\n" +
               "• Rates are used by banks, jewellers & MCX\n" +
               "• Published twice daily (AM & PM rates)\n" +
               "• Based on international spot × USD/INR + import duty\n\n" +
               "Our app fetches IBJA rates live from ibja.co!";
    }

    private String platReply() {
        if (currentPrice == null) return "Fetching precious metals data...";
        return String.format(
            "⚗️ Precious Metals (USD/oz)\n\n" +
            "Platinum (Pt): $%.2f\n" +
            "Palladium (Pd): $%.2f\n\n" +
            "In INR per gram:\n" +
            "Platinum: %s/g\n" +
            "Palladium: %s/g\n\n" +
            "💡 Platinum is used in jewellery & catalytic converters.\n" +
            "Palladium is primarily used in automotive catalysts.",
            currentPrice.xptUsd, currentPrice.xpdUsd,
            NumberFormatter.formatINR(currentPrice.getPlatPerGramInr()),
            NumberFormatter.formatINR(currentPrice.getPalPerGramInr())
        );
    }

    private String cryptoReply() {
        if (currentPrice == null || currentPrice.btcUsd == 0) return "Fetching crypto prices...";
        return String.format(
            "₿ Crypto Prices\n\n" +
            "Bitcoin (BTC): $%,.0f\n" +
            "  In INR: %s\n\n" +
            "Ethereum (ETH): $%,.0f\n" +
            "  In INR: %s\n\n" +
            "💡 Gold vs Bitcoin: Gold is a 5,000-year-old store of value; " +
            "Bitcoin is digital gold. Many investors hold both!",
            currentPrice.btcUsd,
            NumberFormatter.formatINR(currentPrice.btcUsd * currentPrice.usdInr),
            currentPrice.ethUsd,
            NumberFormatter.formatINR(currentPrice.ethUsd * currentPrice.usdInr)
        );
    }

    private String helpReply() {
        return "🤖 AIBullionBot — What I can do:\n\n" +
               "💰 Prices\n" +
               "  • \"Gold price today\"\n" +
               "  • \"Silver rate per kg\"\n" +
               "  • \"MCX gold rate\"\n\n" +
               "📍 City Rates\n" +
               "  • \"Gold rate in Mumbai\"\n" +
               "  • \"Delhi silver price\"\n\n" +
               "💱 Forex & Markets\n" +
               "  • \"USD to INR rate\"\n" +
               "  • \"SENSEX today\"\n\n" +
               "🧾 Tax & Calculations\n" +
               "  • \"GST on gold\"\n" +
               "  • \"TCS on gold purchase\"\n\n" +
               "📈 Investment\n" +
               "  • \"Should I buy gold now?\"\n" +
               "  • \"Gold investment tips\"";
    }

    private String defaultReply() {
        return "I'm not sure about that, but I can help with:\n\n" +
               "• Gold & silver live prices\n" +
               "• MCX & IBJA rates\n" +
               "• City-wise rates across India\n" +
               "• GST, TCS/TDS on bullion\n" +
               "• Investment insights\n\n" +
               "Try asking: \"What is gold price today?\" or type \"help\" for all options.";
    }
}
