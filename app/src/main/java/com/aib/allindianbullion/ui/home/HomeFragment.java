package com.aib.allindianbullion.ui.home;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.aib.allindianbullion.MainActivity;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.data.repository.MetalPriceViewModel;
import com.aib.allindianbullion.data.repository.ViewModelHolder;
import com.aib.allindianbullion.databinding.FragmentHomeBinding;
import com.aib.allindianbullion.utils.NumberFormatter;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private MetalPriceViewModel viewModel;
    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private final Handler blinkHandler = new Handler(Looper.getMainLooper());
    private boolean blinkState = true;
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.US);

    // Track previous values for flash animation
    private double prevGold = 0, prevSilver = 0;

    private static final String[] KARATS   = {"24K","23K","22K","20K","18K","14K"};
    private static final String[] PURITIES = {"100% Pure","95.8%","91.6%","83.3%","75.0%","58.3%"};
    private static final String[] GOLD_LABELS   = {"RETAIL 995","RTGS 995","995+GST","RETAIL 999","RTGS 999","999+GST"};
    private static final String[] SILVER_LABELS = {"RETAIL 999","RTGS 999","999+GST"};

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            binding = FragmentHomeBinding.inflate(inflater, container, false);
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
            timeFmt.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
            viewModel = ViewModelHolder.getInstance(requireContext());
            viewModel.priceLiveData.observe(getViewLifecycleOwner(), this::updateUI);
            viewModel.errorLiveData.observe(getViewLifecycleOwner(), err -> {
                if (binding == null) return;
                binding.errorBanner.setVisibility(err != null ? View.VISIBLE : View.GONE);
                if (err != null) binding.errorBannerText.setText(err);
            });
            viewModel.countdownLiveData.observe(getViewLifecycleOwner(), secs -> {
                if (binding == null) return;
                try { binding.tvClock.setText(timeFmt.format(
                        Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).getTime())
                        + " IST  ↻" + secs + "s"); } catch (Exception ignored) {}
            });
            startClock();
            startBlink();
            setupQuickNav();
            setupShareButton();
            binding.swipeRefresh.setOnRefreshListener(() -> {
                viewModel.fetchPrices();
                binding.swipeRefresh.setRefreshing(false);
            });
            binding.swipeRefresh.setColorSchemeColors(0xFFD4AF37);
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", e.getMessage());
        }
    }

    private void startClock() {
        clockHandler.post(new Runnable() {
            @Override public void run() {
                if (binding == null) return;
                try {
                    String t = timeFmt.format(Calendar.getInstance(
                            TimeZone.getTimeZone("Asia/Kolkata")).getTime()) + " IST";
                    binding.tvClock.setText(t);
                    binding.tvLiveBannerTime.setText("LIVE  " + t);
                } catch (Exception ignored) {}
                clockHandler.postDelayed(this, 1000);
            }
        });
    }

    private void startBlink() {
        blinkHandler.post(new Runnable() {
            @Override public void run() {
                if (binding == null) return;
                try {
                    binding.liveDot.setAlpha(blinkState ? 1f : 0f);
                    binding.liveDotBanner.setAlpha(blinkState ? 1f : 0f);
                    blinkState = !blinkState;
                } catch (Exception ignored) {}
                blinkHandler.postDelayed(this, 600);
            }
        });
    }

    private void updateUI(MetalPrice p) {
        if (p == null || binding == null) return;
        try {
            // Use GST-inclusive prices for hero display (what customer pays)
            double heroGold   = p.getIbjaGold999WithGst();
            double heroSilver = p.getIbjaSilverWithGst();
            double goldChg    = p.mcxGoldChange   != 0 ? p.mcxGoldChange   : p.getGoldChangeInr();
            double silvChg    = p.mcxSilverChange != 0 ? p.mcxSilverChange : p.getSilverChangeInr();

            // Flash on change
            if (prevGold != 0 && heroGold != prevGold)
                flashText(binding.tvHeroGold, heroGold > prevGold);
            if (prevSilver != 0 && heroSilver != prevSilver)
                flashText(binding.tvHeroSilver, heroSilver > prevSilver);

            binding.tvHeroGold.setText(NumberFormatter.formatINR(heroGold));
            binding.tvHeroSilver.setText(NumberFormatter.formatINR(heroSilver));
            setChangeText(binding.tvHeroGoldChange,   goldChg);
            setChangeText(binding.tvHeroSilverChange, silvChg);

            prevGold   = heroGold;
            prevSilver = heroSilver;

            // Forex strip
            binding.tvUsdInr.setText("₹" + String.format(Locale.US, "%.4f", p.usdInr));
            binding.tvXauUsd.setText("$" + String.format(Locale.US, "%.2f", p.xauUsd));

            // Spot cards
            setSpotCard(binding.cardSpotGoldUsd.getRoot(),
                    "GLD $", "$" + String.format(Locale.US, "%.2f", p.xauUsd), p.getGoldChangeUsd());
            setSpotCard(binding.cardSpotSilverUsd.getRoot(),
                    "SLR $", "$" + String.format(Locale.US, "%.3f", p.xagUsd), p.getSilverChangeUsd());
            setSpotCard(binding.cardSpotUsdInr.getRoot(),
                    "₹ vs $", "₹" + String.format(Locale.US, "%.4f", p.usdInr), p.getUsdInrChange());
            setSpotCard(binding.cardSpotGoldInr.getRoot(),
                    "GLD ₹/oz", NumberFormatter.formatINR(p.getSpotGoldInr()), p.getGoldChangeUsd() * p.usdInr);
            setSpotCard(binding.cardSpotSilverInr.getRoot(),
                    "SLR ₹/oz", NumberFormatter.formatINR(p.getSpotSilverInr()), p.getSilverChangeUsd() * p.usdInr);

            // Gold products (GST-inclusive retail prices)
            double g999    = p.getIbjaGold999WithGst();
            double g995    = p.getIbjaGold995WithGst();
            double[] gp = {g995, g995+15, g995, g999, g999+15, g999};
            double[] gc = {goldChg*0.995, goldChg*0.995, goldChg*0.995,
                           goldChg, goldChg, goldChg};
            fillTable(binding.goldProductsTable, GOLD_LABELS, "GOLD", gp, gc);

            // Silver products (GST-inclusive)
            double s999 = p.getIbjaSilverWithGst();
            double[] sp = {s999, s999+110, s999};
            double[] sc = {silvChg, silvChg, silvChg};
            fillTable(binding.silverProductsTable, SILVER_LABELS, "SILVER", sp, sc);

            // Karat table
            int ki = 0;
            for (int i = 0; i < binding.karatTable.getChildCount() && ki < KARATS.length; i++) {
                View row = binding.karatTable.getChildAt(i);
                TextView tvL  = row.findViewById(R.id.tv_karat_label);
                TextView tvPu = row.findViewById(R.id.tv_karat_purity);
                TextView tvP  = row.findViewById(R.id.tv_karat_price);
                if (tvP == null) continue;
                if (tvL  != null) tvL.setText(KARATS[ki]);
                if (tvPu != null) tvPu.setText(PURITIES[ki]);
                tvP.setText(NumberFormatter.formatINR(p.getGold10gInr(KARATS[ki])));
                ki++;
            }

            // Coin rates
            binding.tvGoldCoin1g.setText(NumberFormatter.formatINR(p.getGoldCoin1g()));
            binding.tvGoldCoin5g.setText(NumberFormatter.formatINR(p.getGoldCoin5g()));
            binding.tvGoldCoin8g.setText(NumberFormatter.formatINR(p.getGoldCoin8g()));
            binding.tvGoldCoin10g.setText(NumberFormatter.formatINR(p.getGoldCoin10g()));
            binding.tvSilverCoin10g.setText(NumberFormatter.formatINR(p.getSilverCoin10g()));
            binding.tvSilverCoin100g.setText(NumberFormatter.formatINR(p.getSilverCoin100g()));

        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "updateUI: " + e.getMessage());
        }
    }

    private void flashText(TextView tv, boolean isUp) {
        if (tv == null) return;
        tv.setTextColor(isUp ? 0xFF00C853 : 0xFFFF1744);
        tv.animate().scaleX(1.05f).scaleY(1.05f).setDuration(100)
                .withEndAction(() -> {
                    tv.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                    tv.setTextColor(0xFFFFFFFF);
                }).start();
    }

    private void setSpotCard(View card, String label, String price, double change) {
        if (card == null) return;
        TextView tvL = card.findViewById(R.id.tv_spot_label);
        TextView tvP = card.findViewById(R.id.tv_spot_price);
        TextView tvC = card.findViewById(R.id.tv_spot_change);
        if (tvL != null) tvL.setText(label);
        if (tvP != null) tvP.setText(price);
        if (tvC != null) {
            boolean up = change >= 0;
            tvC.setText((up ? "▲ " : "▼ ") + String.format(Locale.US, "%.2f", Math.abs(change)));
            tvC.setTextColor(up ? 0xFF00C853 : 0xFFFF1744);
        }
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

    private void setChangeText(TextView tv, double change) {
        if (tv == null) return;
        boolean up = change >= 0;
        tv.setText((up ? "▲ " : "▼ ") + NumberFormatter.formatINRNoSymbol(Math.abs(change)));
        tv.setTextColor(up ? 0xFF00C853 : 0xFFFF1744);
    }

    private void setupQuickNav() {
        try {
            binding.tileCalculator.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateTo(2));
            binding.tileCityRates.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateTo(3));
            binding.tileDealers.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateTo(3));
            binding.tileContact.setOnClickListener(v -> {
                try {
                    new com.aib.allindianbullion.ui.contact.ContactFragment()
                            .show(getParentFragmentManager(), "contact");
                } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    private void setupShareButton() {
        try {
            binding.btnShareWhatsapp.setOnClickListener(v -> {
                MetalPrice p = viewModel.priceLiveData.getValue();
                if (p == null) return;
                String text = "All India Bullion - Live Rates\n"
                        + "Gold 24K (10g): " + NumberFormatter.formatINR(p.getIbjaGold999()) + "\n"
                        + "Silver (1kg): "   + NumberFormatter.formatINR(p.getIbjaSilver())  + "\n"
                        + "USD/INR: ₹"       + String.format(Locale.US, "%.4f", p.usdInr)   + "\n"
                        + "Source: IBJA/MCX Live\nhttps://allindiabullion.com";
                try {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("text/plain");
                    i.setPackage("com.whatsapp");
                    i.putExtra(Intent.EXTRA_TEXT, text);
                    startActivity(i);
                } catch (Exception e) {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://wa.me/?text=" + Uri.encode(text))));
                }
            });
        } catch (Exception ignored) {}
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        clockHandler.removeCallbacksAndMessages(null);
        blinkHandler.removeCallbacksAndMessages(null);
        binding = null;
    }
}
