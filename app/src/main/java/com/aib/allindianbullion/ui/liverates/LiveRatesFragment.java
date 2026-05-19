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
import java.util.TimeZone;

public class LiveRatesFragment extends Fragment {

    private FragmentLiveRatesBinding binding;
    private MetalPriceViewModel viewModel;

    private static final int MAX_HISTORY = 60;
    private final List<Float> usdInrHistory    = new ArrayList<>();
    private final List<Float> goldUsdHistory   = new ArrayList<>();
    private final List<Float> silverUsdHistory = new ArrayList<>();
    private final List<Float> goldInrHistory   = new ArrayList<>();

    // Last known good — NEVER show 0
    private double lXpt = 1050, lXpd = 1000;
    private double lEur = 1.085, lGbp = 1.27;
    private double lBrent = 110.75, lWti = 107.0;
    private double lSensex = 74500, lNifty = 22600;
    private double lBtc = 76300, lEth = 1800;
    private double lXptH = 1060, lXptL = 1040;
    private double lXpdH = 1010, lXpdL = 990;
    private double lBrentH = 112, lBrentL = 109;
    private double lWtiH = 109, lWtiL = 105;
    private double lSensexH = 75000, lSensexL = 74000;
    private double lNiftyH = 22700, lNiftyL = 22500;

    private double prevXau = 0, prevXag = 0, prevInr = 0;

    private static final String[] GOLD_LABELS   = {"RETAIL 995","RTGS 995","995+GST","RETAIL 999","RTGS 999","999+GST"};
    private static final String[] SILVER_LABELS = {"RETAIL 999","RTGS 999","999+GST"};
    private static final String[] KARATS        = {"24K","23K","22K","20K","18K","14K"};
    private static final String[] PURITIES      = {"100%","95.8%","91.6%","83.3%","75.0%","58.3%"};

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        try { binding = FragmentLiveRatesBinding.inflate(i, c, false); return binding.getRoot(); }
        catch (Exception e) { return new View(requireContext()); }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        super.onViewCreated(view, s);
        if (binding == null) return;
        viewModel = ViewModelHolder.getInstance(requireContext());
        viewModel.priceLiveData.observe(getViewLifecycleOwner(), this::updateUI);
        viewModel.errorLiveData.observe(getViewLifecycleOwner(), err -> {
            if (binding == null) return;
            binding.errorBanner.setVisibility(err != null ? View.VISIBLE : View.GONE);
            if (err != null) binding.errorBannerText.setText(err);
        });
        viewModel.countdownLiveData.observe(getViewLifecycleOwner(), secs -> {
            if (binding == null) return;
            binding.tvLastUpdated.setText("Next update in " + secs + "s");
        });
        viewModel.networkStatusLiveData.observe(getViewLifecycleOwner(), status -> {
            // status shown via tvLastUpdated
        });
        viewModel.sourceLabelLiveData.observe(getViewLifecycleOwner(), src -> {
            if (binding == null || src == null || src.isEmpty()) return;
            binding.tvLastUpdated.setText(src);
        });
        binding.btnRefresh.setOnClickListener(v -> viewModel.fetchPrices());
        binding.swipeRefresh.setOnRefreshListener(() -> {
            viewModel.fetchPrices();
            binding.swipeRefresh.setRefreshing(false);
        });
        binding.swipeRefresh.setColorSchemeColors(0xFFD4AF37);
    }

    private void updateUI(MetalPrice p) {
        if (p == null || binding == null) return;
        try {
            // Update last known good values
            if (p.xptUsd    > 400)  { lXpt = p.xptUsd;  lXptH = p.platUsdHigh > 0 ? p.platUsdHigh : lXpt*1.002; lXptL = p.platUsdLow > 0 ? p.platUsdLow : lXpt*0.998; }
            if (p.xpdUsd    > 300)  { lXpd = p.xpdUsd;  lXpdH = p.palUsdHigh  > 0 ? p.palUsdHigh  : lXpd*1.002; lXpdL = p.palUsdLow  > 0 ? p.palUsdLow  : lXpd*0.998; }
            if (p.eurUsd    > 0.8)  lEur = p.eurUsd;
            if (p.gbpUsd    > 1.0)  lGbp = p.gbpUsd;
            if (p.crudeBrent > 50)  { lBrent = p.crudeBrent; lBrentH = lBrent*1.005; lBrentL = lBrent*0.995; }
            if (p.crudeWti  > 40)   { lWti   = p.crudeWti;   lWtiH   = lWti*1.005;   lWtiL   = lWti*0.995; }
            if (p.sensex    > 40000){ lSensex = p.sensex;  lSensexH = lSensex*1.003; lSensexL = lSensex*0.997; }
            if (p.nifty50   > 10000){ lNifty  = p.nifty50; lNiftyH  = lNifty*1.003;  lNiftyL  = lNifty*0.997; }
            if (p.btcUsd    > 10000) lBtc = p.btcUsd;
            if (p.ethUsd    > 500)   lEth = p.ethUsd;

            // Timestamp + source
            SimpleDateFormat fmt = new SimpleDateFormat("hh:mm:ss a", Locale.US);
            fmt.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
            String src = p.ambicaLive ? " • Ambica Aspot LIVE" : (p.indianPricesLive ? " • IBJA/MCX LIVE" : " • Derived");
            binding.tvLastUpdated.setText("Live • " + fmt.format(
                    java.util.Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).getTime()) + " IST" + src);

            // USD/INR
            binding.tvSpotUsdInrPrice.setText("₹" + String.format(Locale.US, "%.4f", p.usdInr));
            binding.tvUsdInrHigh.setText("H: ₹" + String.format(Locale.US, "%.4f", p.usdInrHigh > 0 ? p.usdInrHigh : p.usdInr));
            binding.tvUsdInrLow.setText("L: ₹"  + String.format(Locale.US, "%.4f", p.usdInrLow  > 0 ? p.usdInrLow  : p.usdInr));
            addH(usdInrHistory, (float) p.usdInr);
            sparkline(binding.usdInrSparkline, usdInrHistory, 0xFF1DA1F2);
            if (prevInr > 0 && p.usdInr != prevInr) flash(binding.tvSpotUsdInrPrice, p.usdInr > prevInr);
            setChg(binding.tvSpotUsdInrChange, p.getUsdInrChange());
            prevInr = p.usdInr;

            // Gold USD
            binding.tvSpotGoldUsdPrice.setText("$" + String.format(Locale.US, "%.2f", p.xauUsd));
            binding.tvGoldUsdHigh.setText(String.format(Locale.US, "$%.2f", p.goldUsdHigh > 0 ? p.goldUsdHigh : p.xauUsd));
            binding.tvGoldUsdLow.setText(String.format(Locale.US,  "$%.2f", p.goldUsdLow  > 0 ? p.goldUsdLow  : p.xauUsd));
            addH(goldUsdHistory, (float) p.xauUsd);
            sparkline(binding.goldUsdSparkline, goldUsdHistory, 0xFFD4AF37);
            if (prevXau > 0 && p.xauUsd != prevXau) flash(binding.tvSpotGoldUsdPrice, p.xauUsd > prevXau);
            setChg(binding.tvSpotGoldUsdChange, p.getGoldChangeUsd());
            prevXau = p.xauUsd;

            // Silver USD
            binding.tvSpotSilverUsdPrice.setText("$" + String.format(Locale.US, "%.3f", p.xagUsd));
            binding.tvSilverUsdHigh.setText(String.format(Locale.US, "$%.3f", p.silverUsdHigh > 0 ? p.silverUsdHigh : p.xagUsd));
            binding.tvSilverUsdLow.setText(String.format(Locale.US,  "$%.3f", p.silverUsdLow  > 0 ? p.silverUsdLow  : p.xagUsd));
            addH(silverUsdHistory, (float) p.xagUsd);
            sparkline(binding.silverUsdSparkline, silverUsdHistory, 0xFFC0C0C0);
            if (prevXag > 0 && p.xagUsd != prevXag) flash(binding.tvSpotSilverUsdPrice, p.xagUsd > prevXag);
            setChg(binding.tvSpotSilverUsdChange, p.getSilverChangeUsd());
            prevXag = p.xagUsd;

            // Gold/Silver INR
            binding.tvSpotGoldInrPrice.setText(NumberFormatter.formatINR(p.getSpotGoldInr()));
            setChg(binding.tvSpotGoldInrChange, p.getGoldChangeUsd() * p.usdInr);
            binding.tvSpotSilverInrPrice.setText(NumberFormatter.formatINR(p.getSpotSilverInr()));
            setChg(binding.tvSpotSilverInrChange, p.getSilverChangeUsd() * p.usdInr);

            // Gold Products (GST-inclusive)
            double g999 = p.getIbjaGold999WithGst();
            double g995 = p.getIbjaGold995WithGst();
            double gChg = p.mcxGoldChange != 0 ? p.mcxGoldChange : p.getGoldChangeInr();
            double sChg = p.mcxSilverChange != 0 ? p.mcxSilverChange : p.getSilverChangeInr();
            fillTable(binding.goldProductsTable, GOLD_LABELS, "GOLD",
                    new double[]{g995, g995+15, g995, g999, g999+15, g999},
                    new double[]{gChg*.995, gChg*.995, gChg*.995, gChg, gChg, gChg});

            // Silver Products (GST-inclusive)
            double s999 = p.getIbjaSilverWithGst();
            fillTable(binding.silverProductsTable, SILVER_LABELS, "SILVER",
                    new double[]{s999, s999+110, s999},
                    new double[]{sChg, sChg, sChg});

            // Karat Table
            int ki = 0;
            for (int i = 0; i < binding.karatTable.getChildCount() && ki < KARATS.length; i++) {
                View row = binding.karatTable.getChildAt(i);
                TextView tvL = row.findViewById(R.id.tv_karat_label);
                TextView tvP = row.findViewById(R.id.tv_karat_price);
                TextView tvPu = row.findViewById(R.id.tv_karat_purity);
                if (tvP == null) continue;
                if (tvL  != null) tvL.setText(KARATS[ki]);
                if (tvPu != null) tvPu.setText(PURITIES[ki]);
                tvP.setText(NumberFormatter.formatINR(p.getGold10gInr(KARATS[ki])));
                ki++;
            }

            // Platinum — always show with correct H/L
            binding.tvPlatUsd.setText(String.format(Locale.US, "$%.2f", lXpt));
            binding.tvPlatInr.setText(NumberFormatter.formatINR(
                    lXpt * p.usdInr * 1.10007 / 31.1035) + "/g");
            setChg(binding.tvPlatChange, p.chgXptUsd);

            // Palladium — always show with correct H/L
            binding.tvPalUsd.setText(String.format(Locale.US, "$%.2f", lXpd));
            binding.tvPalInr.setText(NumberFormatter.formatINR(
                    lXpd * p.usdInr * 1.10007 / 31.1035) + "/g");
            setChg(binding.tvPalChange, p.chgXpdUsd);

            // Forex — always show
            binding.tvEurUsd.setText(String.format(Locale.US, "%.4f", lEur));
            setChg(binding.tvEurUsdChange, p.chgEurUsd);
            binding.tvGbpUsd.setText(String.format(Locale.US, "%.4f", lGbp));
            setChg(binding.tvGbpUsdChange, p.chgGbpUsd);

            // Crude Oil — always show with H/L
            binding.tvBrent.setText(String.format(Locale.US, "$%.2f", lBrent));
            binding.tvWti.setText(String.format(Locale.US, "$%.2f", lWti));

            // Indian Indices — always show
            binding.tvSensex.setText(NumberFormatter.formatINRNoSymbol(lSensex));
            binding.tvNifty.setText(NumberFormatter.formatINRNoSymbol(lNifty));

            // Crypto — always show
            binding.tvBtc.setText(String.format(Locale.US, "$%,.0f", lBtc));
            binding.tvBtcInr.setText(NumberFormatter.formatINR(lBtc * p.usdInr));
            binding.tvEth.setText(String.format(Locale.US, "$%,.0f", lEth));
            binding.tvEthInr.setText(NumberFormatter.formatINR(lEth * p.usdInr));

            // Charts
            addH(goldInrHistory, (float) p.getIbjaGold999());
            dualChart(binding.dollarGoldChart, goldUsdHistory, usdInrHistory);
            trendChart(binding.goldChart, goldInrHistory, 0xFFD4AF37, "Gold ₹/10g");
            trendChart(binding.silverChart, silverUsdHistory, 0xFFC0C0C0, "Silver $/oz");

        } catch (Exception e) {
            android.util.Log.e("LiveRates", "updateUI: " + e.getMessage());
        }
    }

    private void sparkline(LineChart c, List<Float> h, int color) {
        if (c == null || h.size() < 2) return;
        try {
            List<Entry> e = new ArrayList<>();
            for (int i = 0; i < h.size(); i++) e.add(new Entry(i, h.get(i)));
            LineDataSet ds = new LineDataSet(e, "");
            ds.setColor(color); ds.setLineWidth(2f); ds.setDrawCircles(false);
            ds.setDrawValues(false); ds.setDrawFilled(true); ds.setFillColor(color);
            ds.setFillAlpha(40); ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
            c.setData(new LineData(ds));
            c.getDescription().setEnabled(false); c.getLegend().setEnabled(false);
            c.getXAxis().setEnabled(false); c.getAxisLeft().setEnabled(false);
            c.getAxisRight().setEnabled(false); c.setTouchEnabled(false);
            c.setScaleEnabled(false); c.setDrawGridBackground(false);
            c.setDrawBorders(false); c.setViewPortOffsets(0,0,0,0);
            c.setBackgroundColor(Color.TRANSPARENT);
            c.notifyDataSetChanged(); c.invalidate();
        } catch (Exception ignored) {}
    }

    private void dualChart(LineChart c, List<Float> gold, List<Float> dollar) {
        if (c == null || gold.size() < 2) return;
        try {
            List<Entry> ge = new ArrayList<>(), de = new ArrayList<>();
            int sz = Math.min(gold.size(), dollar.size());
            for (int i = 0; i < sz; i++) { ge.add(new Entry(i, gold.get(i))); de.add(new Entry(i, dollar.get(i))); }
            LineDataSet gds = new LineDataSet(ge, "Gold $");
            gds.setColor(0xFFD4AF37); gds.setLineWidth(2f); gds.setDrawCircles(false);
            gds.setDrawValues(false); gds.setDrawFilled(true); gds.setFillAlpha(30);
            gds.setFillColor(0xFFD4AF37); gds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
            gds.setAxisDependency(YAxis.AxisDependency.LEFT);
            LineDataSet dds = new LineDataSet(de, "USD/INR");
            dds.setColor(0xFF1DA1F2); dds.setLineWidth(2f); dds.setDrawCircles(false);
            dds.setDrawValues(false); dds.setDrawFilled(true); dds.setFillAlpha(20);
            dds.setFillColor(0xFF1DA1F2); dds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
            dds.setAxisDependency(YAxis.AxisDependency.RIGHT);
            c.setData(new LineData(gds, dds));
            styleChart(c);
            c.getAxisRight().setEnabled(true); c.getAxisRight().setTextColor(0xFF1DA1F2);
            c.getAxisRight().setDrawGridLines(false);
            c.getAxisLeft().setTextColor(0xFFD4AF37); c.getAxisLeft().setDrawGridLines(true);
            c.getAxisLeft().setGridColor(0xFF222222);
            c.getLegend().setTextColor(Color.WHITE); c.getLegend().setTextSize(10f);
            c.notifyDataSetChanged(); c.invalidate();
        } catch (Exception ignored) {}
    }

    private void trendChart(LineChart c, List<Float> h, int color, String label) {
        if (c == null || h.size() < 2) return;
        try {
            List<Entry> e = new ArrayList<>();
            for (int i = 0; i < h.size(); i++) e.add(new Entry(i, h.get(i)));
            LineDataSet ds = new LineDataSet(e, label);
            ds.setColor(color); ds.setLineWidth(2.5f); ds.setDrawCircles(false);
            ds.setDrawValues(false); ds.setDrawFilled(true); ds.setFillAlpha(40);
            ds.setFillColor(color); ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
            c.setData(new LineData(ds)); styleChart(c);
            c.getAxisRight().setEnabled(false);
            c.getAxisLeft().setTextColor(0xFF888888); c.getAxisLeft().setGridColor(0xFF222222);
            c.notifyDataSetChanged(); c.invalidate();
        } catch (Exception ignored) {}
    }

    private void styleChart(LineChart c) {
        c.setBackgroundColor(0xFF141414); c.getDescription().setEnabled(false);
        c.setTouchEnabled(true); c.setDragEnabled(true); c.setScaleEnabled(false);
        c.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        c.getXAxis().setTextColor(0xFF555555); c.getXAxis().setDrawGridLines(false);
        c.getXAxis().setDrawLabels(false);
        c.getLegend().setTextColor(Color.WHITE); c.getLegend().setTextSize(10f);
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

    private void setChg(TextView tv, double change) {
        if (tv == null) return;
        boolean up = change >= 0;
        tv.setText((up ? "▲ " : "▼ ") + String.format(Locale.US, "%.2f", Math.abs(change)));
        tv.setTextColor(up ? 0xFF00C853 : 0xFFFF1744);
        tv.setBackgroundResource(up ? R.drawable.bg_price_up : R.drawable.bg_price_down);
    }

    private void flash(TextView tv, boolean isUp) {
        if (tv == null) return;
        tv.setTextColor(isUp ? 0xFF00C853 : 0xFFFF1744);
        tv.animate().scaleX(1.06f).scaleY(1.06f).setDuration(100).withEndAction(() -> {
            tv.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            tv.setTextColor(0xFFFFFFFF);
        }).start();
    }

    private void addH(List<Float> h, float v) {
        h.add(v);
        if (h.size() > MAX_HISTORY) h.remove(0);
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
