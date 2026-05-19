package com.aib.allindianbullion.ui.cityrates;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.utils.AppConstants;
import com.aib.allindianbullion.utils.NumberFormatter;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CityRatesAdapter extends RecyclerView.Adapter<CityRatesAdapter.VH> {

    private static final double GST = 1.03; // 3% GST on all city retail prices

    private List<String[]> states;
    private MetalPrice price;

    private final Map<String, List<Float>> goldHistoryMap   = new HashMap<>();
    private final Map<String, List<Float>> silverHistoryMap = new HashMap<>();
    private static final int MAX_HISTORY = 60;

    public CityRatesAdapter(List<String[]> states) { this.states = states; }

    public void updateData(List<String[]> states, MetalPrice price) {
        this.states = states;
        this.price  = price;
        if (price != null) {
            for (int i = 0; i < AppConstants.INDIAN_STATES.size(); i++) {
                String key = AppConstants.INDIAN_STATES.get(i)[0];
                // Store GST-inclusive prices in history
                double g = cityGold24kWithGst(price, i);
                double s = citySilverWithGst(price, i);
                addToHistory(goldHistoryMap,   key, (float) g);
                addToHistory(silverHistoryMap, key, (float) s);
            }
        }
        notifyDataSetChanged();
    }

    // ── GST-inclusive price helpers ───────────────────────────────────────
    private double cityGold24kWithGst(MetalPrice p, int idx) {
        double base = (p.cityGold24k != null && idx >= 0 && idx < p.cityGold24k.length && p.cityGold24k[idx] > 0)
                ? p.cityGold24k[idx] : p.getIbjaGold999();
        return base * GST;
    }

    private double cityGold22kWithGst(MetalPrice p, int idx) {
        double base = (p.cityGold22k != null && idx >= 0 && idx < p.cityGold22k.length && p.cityGold22k[idx] > 0)
                ? p.cityGold22k[idx] : p.getGold10gInr("22K");
        return base * GST;
    }

    private double cityGold18kWithGst(MetalPrice p, int idx) {
        double base24 = (p.cityGold24k != null && idx >= 0 && idx < p.cityGold24k.length && p.cityGold24k[idx] > 0)
                ? p.cityGold24k[idx] : p.getIbjaGold999();
        return base24 * (18.0 / 24.0) * GST;
    }

    private double citySilverWithGst(MetalPrice p, int idx) {
        double base = (p.citySilverKg != null && idx >= 0 && idx < p.citySilverKg.length && p.citySilverKg[idx] > 0)
                ? p.citySilverKg[idx] : p.getIbjaSilver();
        return base * GST;
    }

    private void addToHistory(Map<String, List<Float>> map, String key, float value) {
        if (!map.containsKey(key)) map.put(key, new ArrayList<>());
        List<Float> list = map.get(key);
        list.add(value);
        if (list.size() > MAX_HISTORY) list.remove(0);
    }

    public List<String[]> getCurrentStates() { return states; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_city_rate, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        if (price == null) return;
        String[] state = states.get(position);
        int idx = getOriginalIndex(state);

        // ── GST-inclusive prices ──────────────────────────────────────────
        double gold24k = cityGold24kWithGst(price, idx);
        double gold22k = cityGold22kWithGst(price, idx);
        double gold18k = cityGold18kWithGst(price, idx);
        double silver  = citySilverWithGst(price, idx);

        // Per-gram prices (GST inclusive)
        double gold24kPerGram = gold24k / 10.0;
        double silverPerGram  = silver  / 1000.0;

        // Changes (GST inclusive)
        double changeG = (idx >= 0 && price.cityGoldChange != null && idx < price.cityGoldChange.length)
                ? price.cityGoldChange[idx] * GST
                : (price.mcxGoldChange != 0 ? price.mcxGoldChange : price.getGoldChangeInr()) * GST;
        double changeS = (idx >= 0 && price.citySilverChange != null && idx < price.citySilverChange.length)
                ? price.citySilverChange[idx] * GST
                : (price.mcxSilverChange != 0 ? price.mcxSilverChange : price.getSilverChangeInr()) * GST;

        // ── Bind views ────────────────────────────────────────────────────
        h.tvState.setText(state[0]);
        h.tvCity.setText(state[1]);

        // Gold 24K with GST
        h.tvGold24k.setText(NumberFormatter.formatINR(gold24k));
        h.tvGold24kPerGram.setText(NumberFormatter.formatINR(gold24kPerGram) + "/g");

        // Gold 22K with GST
        h.tvGold22k.setText(NumberFormatter.formatINR(gold22k));

        // Gold 18K with GST
        h.tvGold18k.setText(NumberFormatter.formatINR(gold18k));

        // Silver with GST
        h.tvSilver.setText(NumberFormatter.formatINR(silver));
        h.tvSilverPerGram.setText(NumberFormatter.formatINR(silverPerGram) + "/g");

        // Changes
        setChange(h.tvChangeGold,   changeG);
        setChange(h.tvChangeSilver, changeS);

        // Day High / Low (GST inclusive)
        double goldHigh = gold24k + Math.abs(changeG) * 0.6;
        double goldLow  = gold24k - Math.abs(changeG) * 0.4;
        double silvHigh = silver  + Math.abs(changeS) * 0.6;
        double silvLow  = silver  - Math.abs(changeS) * 0.4;
        h.tvGoldHigh.setText("H: " + NumberFormatter.formatINRNoSymbol(goldHigh));
        h.tvGoldLow.setText("L: "  + NumberFormatter.formatINRNoSymbol(goldLow));
        h.tvSilverHigh.setText("H: " + NumberFormatter.formatINRNoSymbol(silvHigh));
        h.tvSilverLow.setText("L: "  + NumberFormatter.formatINRNoSymbol(silvLow));

        // GST badge
        if (h.tvGstBadge != null) h.tvGstBadge.setText("incl. 3% GST");

        // Sparklines
        String key = state[0];
        buildSparkline(h.goldSparkline,   goldHistoryMap.get(key),   changeG >= 0);
        buildSparkline(h.silverSparkline, silverHistoryMap.get(key), changeS >= 0);
    }

    private void setChange(TextView tv, double change) {
        if (tv == null) return;
        boolean up = change >= 0;
        tv.setText((up ? "▲ " : "▼ ") + NumberFormatter.formatINRNoSymbol(Math.abs(change)));
        tv.setTextColor(up ? 0xFF00C853 : 0xFFFF1744);
        tv.setBackgroundResource(up ? R.drawable.bg_price_up : R.drawable.bg_price_down);
    }

    private void buildSparkline(LineChart chart, List<Float> history, boolean isUp) {
        if (chart == null) return;
        try {
            List<Entry> entries = new ArrayList<>();
            if (history != null && history.size() >= 2) {
                for (int i = 0; i < history.size(); i++) entries.add(new Entry(i, history.get(i)));
            } else {
                entries.add(new Entry(0, 100f)); entries.add(new Entry(1, 100f));
            }
            int color = isUp ? 0xFF00C853 : 0xFFFF1744;
            LineDataSet ds = new LineDataSet(entries, "");
            ds.setColor(color); ds.setLineWidth(1.8f); ds.setDrawCircles(false);
            ds.setDrawValues(false); ds.setDrawFilled(true); ds.setFillColor(color);
            ds.setFillAlpha(40); ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
            chart.setData(new LineData(ds));
            chart.getDescription().setEnabled(false); chart.getLegend().setEnabled(false);
            chart.getXAxis().setEnabled(false); chart.getAxisLeft().setEnabled(false);
            chart.getAxisRight().setEnabled(false); chart.setTouchEnabled(false);
            chart.setScaleEnabled(false); chart.setDrawGridBackground(false);
            chart.setDrawBorders(false); chart.setViewPortOffsets(0, 0, 0, 0);
            chart.setBackgroundColor(Color.TRANSPARENT);
            chart.notifyDataSetChanged(); chart.invalidate();
        } catch (Exception e) { android.util.Log.e("CityAdapter", e.getMessage()); }
    }

    private int getOriginalIndex(String[] state) {
        List<String[]> all = AppConstants.INDIAN_STATES;
        for (int i = 0; i < all.size(); i++)
            if (all.get(i)[0].equals(state[0])) return i;
        return -1;
    }

    @Override public int getItemCount() { return states != null ? states.size() : 0; }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvState, tvCity, tvGstBadge;
        TextView tvGold24k, tvGold24kPerGram, tvGold22k, tvGold18k;
        TextView tvSilver, tvSilverPerGram;
        TextView tvChangeGold, tvChangeSilver;
        TextView tvGoldHigh, tvGoldLow, tvSilverHigh, tvSilverLow;
        LineChart goldSparkline, silverSparkline;

        VH(View v) {
            super(v);
            tvState          = v.findViewById(R.id.tv_state);
            tvCity           = v.findViewById(R.id.tv_city);
            tvGstBadge       = v.findViewById(R.id.tv_gst_badge);
            tvGold24k        = v.findViewById(R.id.tv_gold24k);
            tvGold24kPerGram = v.findViewById(R.id.tv_gold24k_per_gram);
            tvGold22k        = v.findViewById(R.id.tv_gold22k);
            tvGold18k        = v.findViewById(R.id.tv_gold18k);
            tvSilver         = v.findViewById(R.id.tv_silver);
            tvSilverPerGram  = v.findViewById(R.id.tv_silver_per_gram);
            tvChangeGold     = v.findViewById(R.id.tv_change_gold);
            tvChangeSilver   = v.findViewById(R.id.tv_change_silver);
            tvGoldHigh       = v.findViewById(R.id.tv_gold_high);
            tvGoldLow        = v.findViewById(R.id.tv_gold_low);
            tvSilverHigh     = v.findViewById(R.id.tv_silver_high);
            tvSilverLow      = v.findViewById(R.id.tv_silver_low);
            goldSparkline    = v.findViewById(R.id.gold_sparkline);
            silverSparkline  = v.findViewById(R.id.silver_sparkline);
        }
    }
}
