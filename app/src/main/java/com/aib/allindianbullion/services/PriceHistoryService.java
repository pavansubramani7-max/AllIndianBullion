package com.aib.allindianbullion.services;

import android.content.Context;
import android.content.SharedPreferences;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class PriceHistoryService {
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private static final int MAX_HISTORY = 365; // 1 year

    public static class PricePoint {
        public long timestamp;
        public double goldPrice;
        public double silverPrice;
        public double usdInr;
        
        public PricePoint(long timestamp, double gold, double silver, double usd) {
            this.timestamp = timestamp;
            this.goldPrice = gold;
            this.silverPrice = silver;
            this.usdInr = usd;
        }
    }

    public PriceHistoryService(Context context) {
        this.prefs = context.getSharedPreferences("price_history", Context.MODE_PRIVATE);
    }

    public void addPrice(MetalPrice price) {
        List<PricePoint> history = getHistory();
        PricePoint point = new PricePoint(
            System.currentTimeMillis(),
            price.getGoldRetail999(),
            price.getSilverRetail999(),
            price.usdInr
        );
        
        history.add(point);
        if (history.size() > MAX_HISTORY) {
            history.remove(0);
        }
        
        prefs.edit().putString("history", gson.toJson(history)).apply();
    }

    public List<PricePoint> getHistory() {
        String json = prefs.getString("history", "[]");
        return gson.fromJson(json, new TypeToken<List<PricePoint>>(){}.getType());
    }

    public List<PricePoint> getDailyHistory() {
        return filterByDays(1);
    }

    public List<PricePoint> getWeeklyHistory() {
        return filterByDays(7);
    }

    public List<PricePoint> getMonthlyHistory() {
        return filterByDays(30);
    }

    private List<PricePoint> filterByDays(int days) {
        List<PricePoint> all = getHistory();
        List<PricePoint> filtered = new ArrayList<>();
        long cutoff = System.currentTimeMillis() - (days * 24L * 60 * 60 * 1000);
        
        for (PricePoint p : all) {
            if (p.timestamp >= cutoff) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    public double getGoldChange24h() {
        List<PricePoint> history = getDailyHistory();
        if (history.size() < 2) return 0;
        return history.get(history.size() - 1).goldPrice - history.get(0).goldPrice;
    }

    public double getSilverChange24h() {
        List<PricePoint> history = getDailyHistory();
        if (history.size() < 2) return 0;
        return history.get(history.size() - 1).silverPrice - history.get(0).silverPrice;
    }
}
