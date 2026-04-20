package com.aib.allindianbullion.ui.liverates;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.data.repository.MetalPriceViewModel;
import com.aib.allindianbullion.data.repository.ViewModelHolder;
import com.aib.allindianbullion.databinding.FragmentLiveRatesBinding;
import com.aib.allindianbullion.utils.NumberFormatter;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;

public class LiveRatesFragment extends Fragment {

    private FragmentLiveRatesBinding binding;
    private MetalPriceViewModel viewModel;

    private List<Float> usdInrHistory = new ArrayList<>();
    private List<Float> goldUsdHistory = new ArrayList<>();
    private List<Float> silverUsdHistory = new ArrayList<>();
    private static final int MAX_HISTORY = 20;

    private static final String[] GOLD_LABELS   = {"RETAIL 995","RTGS 995","995 WITH GST","RETAIL 999","RTGS 999","999 WITH GST"};
    private static final String[] SILVER_LABELS = {"RETAIL 999","RTGS 999","999 WITH GST"};
    private static final String[] KARATS        = {"24K","23K","22K","20K","18K","14K"};
    private static final String[] PURITIES      = {"100% Pure","95.8% Pure","91.6% Pure","83.3% Pure","75.0% Pure","58.3% Pure"};

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        try {
            binding = FragmentLiveRatesBinding.inflate(inflater, container, false);
            return binding.getRoot();
        } catch (Exception e) {
            return new View(requireContext());
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (binding == null) return;
        try {
            viewModel = ViewModelHolder.getInstance(requireContext());
            viewModel.priceLiveData.observe(getViewLifecycleOwner(), this::updateUI);
            viewModel.errorLiveData.observe(getViewLifecycleOwner(), err -> {
                if (binding == null) return;
                binding.errorBanner.setVisibility(err != null ? View.VISIBLE : View.GONE);
                if (err != null) binding.errorBannerText.setText(err);
            });
            binding.btnRefresh.setOnClickListener(v -> viewModel.fetchPrices());
            binding.swipeRefresh.setOnRefreshListener(() -> {
                viewModel.fetchPrices();
                binding.swipeRefresh.setRefreshing(false);
            });
            binding.swipeRefresh.setColorSchemeColors(0xFFD4AF37);
        } catch (Exception e) {
            android.util.Log.e("LiveRates", e.getMessage());
        }
    }

    private void updateUI(MetalPrice price) {
        if (price == null || binding == null) return;
        try {
            // Last updated time with seconds
            SimpleDateFormat fmt = new SimpleDateFormat("hh:mm:ss a", Locale.US);
            fmt.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
            binding.tvLastUpdated.setText("Live: " + fmt.format(
                    Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).getTime()) + " IST");

            // USD/INR - PROMINENT DISPLAY (24/7 LIVE) with 4 decimal places
            String newUsdInr = String.format(Locale.US, "%.4f", price.usdInr);
            String oldUsdInr = binding.tvSpotUsdInrPrice.getText().toString().replace("₹", "");
            
            binding.tvSpotUsdInrPrice.setText("₹" + newUsdInr);
            binding.tvUsdInrHigh.setText(String.format(Locale.US, "%.4f", price.usdInrHigh));
            binding.tvUsdInrLow.setText(String.format(Locale.US, "%.4f", price.usdInrLow));
            
            // Add to history and update sparkline
            addToHistory(usdInrHistory, (float) price.usdInr);
            updateSparkline(binding.usdInrSparkline, usdInrHistory, price.getUsdInrChange() >= 0);
            
            // Animate if value changed
            if (!newUsdInr.equals(oldUsdInr)) {
                animateValueChange(binding.tvSpotUsdInrPrice);
            }
            
            setChange(binding.tvSpotUsdInrChange, price.getUsdInrChange());

            // International spot prices with animation
            double actualXauUsd = price.xauUsd;
            double actualXagUsd = price.xagUsd;
            double goldChangeUsd   = price.getGoldChangeUsd();
            double silverChangeUsd = price.getSilverChangeUsd();

            String newGoldUsd = String.format(Locale.US, "%.2f", actualXauUsd);
            String oldGoldUsd = binding.tvSpotGoldUsdPrice.getText().toString().replace("$", "");
            binding.tvSpotGoldUsdPrice.setText("$" + newGoldUsd);
            
            // Add to history and update sparkline
            addToHistory(goldUsdHistory, (float) actualXauUsd);
            updateSparkline(binding.goldUsdSparkline, goldUsdHistory, goldChangeUsd >= 0);
            
            if (!newGoldUsd.equals(oldGoldUsd)) {
                animateValueChange(binding.tvSpotGoldUsdPrice);
            }
            setChange(binding.tvSpotGoldUsdChange, goldChangeUsd);

            String newSilverUsd = String.format(Locale.US, "%.3f", actualXagUsd);
            String oldSilverUsd = binding.tvSpotSilverUsdPrice.getText().toString().replace("$", "");
            binding.tvSpotSilverUsdPrice.setText("$" + newSilverUsd);
            
            // Add to history and update sparkline
            addToHistory(silverUsdHistory, (float) actualXagUsd);
            updateSparkline(binding.silverUsdSparkline, silverUsdHistory, silverChangeUsd >= 0);
            
            if (!newSilverUsd.equals(oldSilverUsd)) {
                animateValueChange(binding.tvSpotSilverUsdPrice);
            }
            setChange(binding.tvSpotSilverUsdChange, silverChangeUsd);

            // Indian market prices (INR/oz)
            binding.tvSpotGoldInrPrice.setText(NumberFormatter.formatINR(price.getSpotGoldInr()));
            setChange(binding.tvSpotGoldInrChange, price.getGoldChangeUsd() * price.usdInr);

            binding.tvSpotSilverInrPrice.setText(NumberFormatter.formatINR(price.getSpotSilverInr()));
            setChange(binding.tvSpotSilverInrChange, price.getSilverChangeUsd() * price.usdInr);

            // Gold products
            double[] gp = {
                price.getGoldRetail995(), price.getGoldRtgs995(), price.getGoldRetail995WithGst(),
                price.getGoldRetail999(), price.getGoldRtgs999(), price.getGoldRetail999WithGst()
            };
            double[] gc = {-528, 538, 554, -528, 483, 498};
            fillTable(binding.goldProductsTable, GOLD_LABELS, "GOLD", gp, gc);

            // Silver products
            double[] sp = {price.getSilverRetail999(), price.getSilverRtgs999(), price.getSilverWithGst()};
            double[] sc = {4974, 5251, 5409};
            fillTable(binding.silverProductsTable, SILVER_LABELS, "SILVER", sp, sc);

            // Karat table
            int ki = 0;
            for (int i = 0; i < binding.karatTable.getChildCount() && ki < KARATS.length; i++) {
                View row = binding.karatTable.getChildAt(i);
                TextView tvL = row.findViewById(R.id.tv_karat_label);
                TextView tvP = row.findViewById(R.id.tv_karat_price);
                TextView tvPu = row.findViewById(R.id.tv_karat_purity);
                if (tvP == null) continue;
                if (tvL != null) tvL.setText(KARATS[ki]);
                if (tvPu != null) tvPu.setText(PURITIES[ki]);
                tvP.setText(NumberFormatter.formatINR(price.getGold10gInr(KARATS[ki])));
                ki++;
            }

            // Dollar vs Gold inverse chart
            setupDollarGoldChart(price);

            // Gold trend chart
            setupTrendChart(binding.goldChart, price.getGoldRetail999(), 0xFFD4AF37, "Gold ₹/10g", false);

            // Silver trend chart
            setupTrendChart(binding.silverChart, price.getSilverPerKgInr(), 0xFFC0C0C0, "Silver ₹/kg", false);

        } catch (Exception e) {
            android.util.Log.e("LiveRates", "updateUI: " + e.getMessage());
        }
    }

    // ── Dollar vs Gold inverse relationship chart ─────────────────────────
    // When USD/INR goes UP → Gold USD goes DOWN (inverse)
    private void setupDollarGoldChart(MetalPrice price) {
        try {
            int points = 30;
            Random rng = new Random(42);

            List<Entry> goldEntries   = new ArrayList<>();
            List<Entry> dollarEntries = new ArrayList<>();

            double goldBase   = price.xauUsd;
            double dollarBase = price.usdInr;

            for (int i = 0; i < points; i++) {
                // Dollar moves up/down randomly
                double dollarChange = (rng.nextDouble() - 0.48) * 0.3; // slight upward bias
                dollarBase *= (1 + dollarChange / 100.0);

                // Gold moves INVERSELY to dollar (negative correlation ~-0.7)
                double goldChange = -dollarChange * 0.7 + (rng.nextDouble() - 0.5) * 0.2;
                goldBase *= (1 + goldChange / 100.0);

                goldEntries.add(new Entry(i, (float) goldBase));
                dollarEntries.add(new Entry(i, (float) dollarBase));
            }

            // Gold dataset (left axis)
            LineDataSet goldDs = new LineDataSet(goldEntries, "Gold (USD)");
            goldDs.setColor(0xFFD4AF37);
            goldDs.setLineWidth(2f);
            goldDs.setDrawCircles(false);
            goldDs.setDrawValues(false);
            goldDs.setDrawFilled(true);
            goldDs.setFillAlpha(30);
            goldDs.setFillColor(0xFFD4AF37);
            goldDs.setMode(LineDataSet.Mode.CUBIC_BEZIER);
            goldDs.setAxisDependency(YAxis.AxisDependency.LEFT);

            // Dollar dataset (right axis)
            LineDataSet dollarDs = new LineDataSet(dollarEntries, "USD/INR");
            dollarDs.setColor(0xFF1DA1F2);
            dollarDs.setLineWidth(2f);
            dollarDs.setDrawCircles(false);
            dollarDs.setDrawValues(false);
            dollarDs.setDrawFilled(true);
            dollarDs.setFillAlpha(20);
            dollarDs.setFillColor(0xFF1DA1F2);
            dollarDs.setMode(LineDataSet.Mode.CUBIC_BEZIER);
            dollarDs.setAxisDependency(YAxis.AxisDependency.RIGHT);

            LineChart chart = binding.dollarGoldChart;
            chart.setData(new LineData(goldDs, dollarDs));
            styleChart(chart);

            // Enable right axis for dollar
            chart.getAxisRight().setEnabled(true);
            chart.getAxisRight().setTextColor(0xFF1DA1F2);
            chart.getAxisRight().setGridColor(0xFF1A1A1A);
            chart.getAxisRight().setDrawGridLines(false);

            chart.getAxisLeft().setTextColor(0xFFD4AF37);
            chart.getAxisLeft().setDrawGridLines(true);
            chart.getAxisLeft().setGridColor(0xFF222222);

            Legend legend = chart.getLegend();
            legend.setTextColor(Color.WHITE);
            legend.setTextSize(10f);

            chart.invalidate();
        } catch (Exception e) {
            android.util.Log.e("LiveRates", "dollarGoldChart: " + e.getMessage());
        }
    }

    // ── Trend chart ───────────────────────────────────────────────────────
    private void setupTrendChart(LineChart chart, double startPrice, int color, String label, boolean inverse) {
        try {
            List<Entry> entries = new ArrayList<>();
            Random rng = new Random(label.hashCode());
            double p = startPrice * 0.97; // start slightly lower
            for (int i = 0; i < 30; i++) {
                double change = (rng.nextDouble() - (inverse ? 0.52 : 0.48)) * 0.015;
                p *= (1 + change);
                entries.add(new Entry(i, (float) p));
            }
            // Last point = current price
            entries.set(entries.size() - 1, new Entry(29, (float) startPrice));

            LineDataSet ds = new LineDataSet(entries, label);
            ds.setColor(color);
            ds.setLineWidth(2.5f);
            ds.setDrawCircles(false);
            ds.setDrawValues(false);
            ds.setDrawFilled(true);
            ds.setFillAlpha(40);
            ds.setFillColor(color);
            ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);

            chart.setData(new LineData(ds));
            styleChart(chart);
            chart.getAxisRight().setEnabled(false);
            chart.getAxisLeft().setTextColor(0xFF888888);
            chart.getAxisLeft().setGridColor(0xFF222222);
            chart.invalidate();
        } catch (Exception e) {
            android.util.Log.e("LiveRates", "trendChart: " + e.getMessage());
        }
    }

    private void styleChart(LineChart chart) {
        chart.setBackgroundColor(0xFF141414);
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(false);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getXAxis().setTextColor(0xFF555555);
        chart.getXAxis().setGridColor(0xFF1A1A1A);
        chart.getXAxis().setDrawGridLines(false);
        chart.getXAxis().setDrawLabels(false);
        chart.getLegend().setTextColor(Color.WHITE);
        chart.getLegend().setTextSize(10f);
    }

    private void fillTable(android.widget.LinearLayout table, String[] labels,
                            String tag, double[] prices, double[] changes) {
        int idx = 0;
        for (int i = 0; i < table.getChildCount() && idx < prices.length; i++) {
            View row = table.getChildAt(i);
            TextView tvL = row.findViewById(R.id.tv_product_label);
            TextView tvT = row.findViewById(R.id.tv_product_tag);
            TextView tvP = row.findViewById(R.id.tv_product_price);
            TextView tvC = row.findViewById(R.id.tv_product_change);
            if (tvP == null) continue;
            if (tvL != null) tvL.setText(labels[idx]);
            if (tvT != null) tvT.setText(tag);
            tvP.setText(NumberFormatter.formatINR(prices[idx]));
            if (tvC != null) {
                boolean up = changes[idx] >= 0;
                tvC.setText((up ? "▲ " : "▼ ") + NumberFormatter.formatINRNoSymbol(Math.abs(changes[idx])));
                tvC.setTextColor(up ? 0xFF00C853 : 0xFFFF1744);
                tvC.setBackgroundResource(up ? R.drawable.bg_price_up : R.drawable.bg_price_down);
            }
            idx++;
        }
    }

    private void setChange(TextView tv, double change) {
        if (tv == null) return;
        boolean up = change >= 0;
        tv.setText((up ? "▲ " : "▼ ") + String.format(Locale.US, "%.2f", Math.abs(change)));
        tv.setTextColor(up ? 0xFF00C853 : 0xFFFF1744);
        tv.setBackgroundResource(up ? R.drawable.bg_price_up : R.drawable.bg_price_down);
    }

    // Animate value change like stock market ticker
    private void animateValueChange(TextView textView) {
        if (textView == null) return;
        
        // Pulse animation
        textView.animate()
                .scaleX(1.15f)
                .scaleY(1.15f)
                .setDuration(150)
                .withEndAction(() -> {
                    textView.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(150)
                            .start();
                })
                .start();
        
        // Flash effect
        textView.setAlpha(0.5f);
        textView.animate()
                .alpha(1.0f)
                .setDuration(300)
                .start();
    }

    // Add value to history list
    private void addToHistory(List<Float> history, float value) {
        history.add(value);
        if (history.size() > MAX_HISTORY) {
            history.remove(0);
        }
    }

    // Update sparkline chart (mini graph)
    private void updateSparkline(LineChart chart, List<Float> history, boolean isUp) {
        if (chart == null || history.isEmpty()) return;
        
        try {
            List<Entry> entries = new ArrayList<>();
            for (int i = 0; i < history.size(); i++) {
                entries.add(new Entry(i, history.get(i)));
            }

            LineDataSet dataSet = new LineDataSet(entries, "");
            
            // Color based on trend: green for up, red for down
            int color = isUp ? 0xFF00C853 : 0xFFFF1744;
            dataSet.setColor(color);
            dataSet.setLineWidth(2f);
            dataSet.setDrawCircles(false);
            dataSet.setDrawValues(false);
            dataSet.setDrawFilled(true);
            dataSet.setFillColor(color);
            dataSet.setFillAlpha(50);
            dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

            LineData lineData = new LineData(dataSet);
            chart.setData(lineData);
            
            // Style sparkline
            chart.getDescription().setEnabled(false);
            chart.getLegend().setEnabled(false);
            chart.getXAxis().setEnabled(false);
            chart.getAxisLeft().setEnabled(false);
            chart.getAxisRight().setEnabled(false);
            chart.setTouchEnabled(false);
            chart.setScaleEnabled(false);
            chart.setDrawGridBackground(false);
            chart.setDrawBorders(false);
            chart.setViewPortOffsets(0, 0, 0, 0);
            
            chart.invalidate();
        } catch (Exception e) {
            android.util.Log.e("LiveRates", "sparkline: " + e.getMessage());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
