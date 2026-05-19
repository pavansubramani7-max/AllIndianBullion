package com.aib.allindianbullion.ui.calculator;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.data.repository.MetalPriceViewModel;
import com.aib.allindianbullion.data.repository.ViewModelHolder;
import com.aib.allindianbullion.databinding.FragmentCalculatorBinding;
import com.aib.allindianbullion.utils.AppConstants;
import com.aib.allindianbullion.utils.NumberFormatter;
import com.aib.allindianbullion.utils.PriceCalculator;
import com.google.android.material.tabs.TabLayout;
import java.util.Locale;

public class CalculatorFragment extends Fragment {

    private FragmentCalculatorBinding binding;
    private MetalPriceViewModel viewModel;
    private MetalPrice currentPrice;
    private boolean userEditingRate = false;

    // Track last rate pushed so we don't overwrite user edits mid-session
    private double lastPushedRate = 0;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCalculatorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = ViewModelHolder.getInstance(requireContext());

        // ── Live price observer — updates every 60s from real fetch ───────
        viewModel.priceLiveData.observe(getViewLifecycleOwner(), price -> {
            currentPrice = price;
            updateLiveBanner(price);
            // Only auto-push rate if user hasn't manually edited it
            if (!userEditingRate) {
                resetRates();
            }
            recalcAll();
        });

        // ── Countdown shows seconds until next live rate update ───────────
        viewModel.countdownLiveData.observe(getViewLifecycleOwner(), secs -> {
            if (binding == null) return;
            binding.tvCalcCountdown.setText("Live rate updates in " + secs + "s");
        });

        setupTabs();
        setupUnitConverter();
        setupMakingCharges();
        setupBuySell();
        setupTcsTds();

        binding.tab1Content.setVisibility(View.VISIBLE);
        binding.tab2Content.setVisibility(View.GONE);
        binding.tab3Content.setVisibility(View.GONE);
        binding.tab4Content.setVisibility(View.GONE);
    }

    // ── Live rate banner ──────────────────────────────────────────────────
    private void updateLiveBanner(MetalPrice p) {
        if (p == null || binding == null) return;
        binding.tvCalcGold24k.setText("24K: " + NumberFormatter.formatINR(p.getGoldPerGramInrGst()) + "/g+GST");
        binding.tvCalcGold22k.setText("22K: " + NumberFormatter.formatINR(p.getGold10gInrGst("22K") / 10.0) + "/g");
        binding.tvCalcSilver.setText("Ag: " + NumberFormatter.formatINR(p.getSilverPerGramInrGst()) + "/g+GST");
        binding.tvCalcUsdInr.setText("₹" + String.format(Locale.US, "%.2f", p.usdInr));
        binding.tvCalcGsRatio.setText("Au:Ag = " + String.format(Locale.US, "%.1f", p.getGoldSilverRatio()));
    }

    // ── Tabs ──────────────────────────────────────────────────────────────
    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                int p = tab.getPosition();
                binding.tab1Content.setVisibility(p == 0 ? View.VISIBLE : View.GONE);
                binding.tab2Content.setVisibility(p == 1 ? View.VISIBLE : View.GONE);
                binding.tab3Content.setVisibility(p == 2 ? View.VISIBLE : View.GONE);
                binding.tab4Content.setVisibility(p == 3 ? View.VISIBLE : View.GONE);
                recalcAll();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) { recalcAll(); }
        });
    }

    // ── Tab 1: Unit Converter ─────────────────────────────────────────────
    private void setupUnitConverter() {
        final String[] units = {"gram", "10g", "kg", "tola", "ounce"};
        ArrayAdapter<String> ua = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Gram", "10g", "Kg", "Tola", "Ounce"});
        ua.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerUnit.setAdapter(ua);

        ArrayAdapter<String> ma = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Gold 24K", "Gold 22K", "Gold 18K", "Silver"});
        ma.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerMetal.setAdapter(ma);

        binding.etAmount.addTextChangedListener(new TW(() -> calcUnit(units)));
        binding.etRatePerGram.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                // Mark as user-edited only if value differs from last auto-pushed rate
                try {
                    double typed = Double.parseDouble(s.toString().trim());
                    if (Math.abs(typed - lastPushedRate) > 1.0) userEditingRate = true;
                } catch (Exception ignored) {}
            }
            @Override public void afterTextChanged(Editable s) { calcUnit(units); }
        });
        binding.spinnerUnit.setOnItemSelectedListener(new IS(() -> calcUnit(units)));
        binding.spinnerMetal.setOnItemSelectedListener(new IS(() -> {
            userEditingRate = false; resetRates(); calcUnit(units);
        }));
        binding.btnResetRate.setOnClickListener(v -> {
            userEditingRate = false; resetRates(); calcUnit(units);
        });
    }

    private void calcUnit(String[] units) {
        try {
            double amount   = pd(binding.etAmount.getText().toString(), 10);
            double rate     = pd(binding.etRatePerGram.getText().toString(), 0);
            String fromUnit = units[binding.spinnerUnit.getSelectedItemPosition()];
            double grams    = PriceCalculator.convertUnit(amount, fromUnit, "gram");
            double value    = grams * rate;
            // Value with 3% GST
            double valueGst = value * 1.03;

            binding.tvResultGram.setText(String.format(Locale.US, "%.4f g", grams));
            binding.tvResult10g.setText(String.format(Locale.US, "%.4f", grams / 10));
            binding.tvResultKg.setText(String.format(Locale.US, "%.6f", grams / 1000));
            binding.tvResultTola.setText(String.format(Locale.US, "%.4f", grams / AppConstants.TOLA_GRAMS));
            binding.tvResultOunce.setText(String.format(Locale.US, "%.4f", grams / AppConstants.OUNCE_GRAMS));
            binding.tvResultValue.setText(value > 0 ? NumberFormatter.formatINR(value) : "₹0");
            // Show GST-inclusive value
            binding.tvResultValueGst.setText(valueGst > 0
                    ? "With 3% GST: " + NumberFormatter.formatINR(valueGst) : "");
        } catch (Exception e) {
            android.util.Log.e("Calc", "unit: " + e.getMessage());
        }
    }

    // ── Tab 2: Making Charges ─────────────────────────────────────────────
    private void setupMakingCharges() {
        ArrayAdapter<String> ga = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new String[]{"GST 3%", "GST 5%", "GST 18%"});
        ga.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerGst.setAdapter(ga);

        TW w = new TW(this::calcMaking);
        binding.etMakingRate.addTextChangedListener(w);
        binding.etMakingWeight.addTextChangedListener(w);
        binding.etMakingCharge.addTextChangedListener(w);
        binding.spinnerGst.setOnItemSelectedListener(new IS(this::calcMaking));
        binding.toggleMakingType.addOnButtonCheckedListener((g, id, checked) -> { if (checked) calcMaking(); });
    }

    private void calcMaking() {
        try {
            double rate    = pd(binding.etMakingRate.getText().toString(), 0);
            double weight  = pd(binding.etMakingWeight.getText().toString(), 0);
            double making  = pd(binding.etMakingCharge.getText().toString(), 0);
            double gstPct  = pd(new String[]{"3", "5", "18"}[binding.spinnerGst.getSelectedItemPosition()], 3);
            boolean isPct  = binding.toggleMakingType.getCheckedButtonId() == R.id.btn_pct;
            double base    = rate * weight;
            double makingAmt = isPct ? base * (making / 100.0) : making;
            double gst     = (base + makingAmt) * (gstPct / 100.0);
            double total   = base + makingAmt + gst;
            double perGram = weight > 0 ? total / weight : 0;

            binding.tvMakingBase.setText(NumberFormatter.formatINR(base));
            binding.tvMakingAmount.setText(NumberFormatter.formatINR(makingAmt));
            binding.tvMakingGst.setText(NumberFormatter.formatINR(gst)
                    + " (" + String.format(Locale.US, "%.0f%%", gstPct) + ")");
            binding.tvMakingTotal.setText(NumberFormatter.formatINR(total));
            binding.tvMakingTotal.setTextColor(0xFFD4AF37);
            // Per-gram final cost
            binding.tvMakingPerGramFinal.setText(perGram > 0
                    ? "Final cost: " + NumberFormatter.formatINR(perGram) + "/g" : "");
        } catch (Exception e) {
            android.util.Log.e("Calc", "making: " + e.getMessage());
        }
    }

    // ── Tab 3: Buy-Sell Spread ────────────────────────────────────────────
    private void setupBuySell() {
        TW w = new TW(this::calcSpread);
        binding.etBuyRate.addTextChangedListener(w);
        binding.etSellRate.addTextChangedListener(w);
        binding.etSpreadWeight.addTextChangedListener(w);
    }

    private void calcSpread() {
        try {
            double buy    = pd(binding.etBuyRate.getText().toString(), 0);
            double sell   = pd(binding.etSellRate.getText().toString(), 0);
            double weight = pd(binding.etSpreadWeight.getText().toString(), 0);
            double profit = PriceCalculator.spreadProfit(buy, sell, weight);
            double pct    = buy > 0 ? ((sell - buy) / buy) * 100 : 0;
            boolean isProfit = profit >= 0;
            int color = isProfit ? 0xFF26A65B : 0xFFE74C3C;

            binding.tvSpreadResult.setText(NumberFormatter.formatINR(Math.abs(profit)));
            binding.tvSpreadLabel.setText(isProfit ? "Profit" : "Loss");
            binding.tvSpreadPct.setText(String.format(Locale.US, "%.2f%%", Math.abs(pct)));
            binding.tvSpreadResult.setTextColor(color);
            binding.tvSpreadLabel.setTextColor(color);
            binding.tvSpreadPct.setTextColor(color);
            binding.ivSpreadIcon.setImageResource(isProfit ? R.drawable.ic_trending_up : R.drawable.ic_trending_down);
            binding.ivSpreadIcon.setColorFilter(color);

            // Breakeven = buy + 3% GST
            if (buy > 0) {
                double breakeven = buy * 1.03;
                binding.tvSpreadBreakeven.setText("Breakeven (incl. 3% GST): "
                        + NumberFormatter.formatINR(breakeven) + "/g");
                binding.tvSpreadBreakeven.setVisibility(View.VISIBLE);
            } else {
                binding.tvSpreadBreakeven.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            android.util.Log.e("Calc", "spread: " + e.getMessage());
        }
    }

    // ── Tab 4: TCS & TDS ─────────────────────────────────────────────────
    private void setupTcsTds() {
        TW w = new TW(this::calcTcsTds);
        binding.etTxnAmount.addTextChangedListener(w);
        binding.etTcsPct.addTextChangedListener(w);
        binding.etTdsPct.addTextChangedListener(w);
    }

    private void calcTcsTds() {
        try {
            double amount = pd(binding.etTxnAmount.getText().toString(), 0);
            double tcsPct = pd(binding.etTcsPct.getText().toString(), 1);
            double tdsPct = pd(binding.etTdsPct.getText().toString(), 0.1);
            double tcs    = PriceCalculator.tcsAmount(amount, tcsPct);
            double tds    = PriceCalculator.tdsAmount(amount, tdsPct);
            double gst    = amount * 0.03; // 3% GST on gold/silver

            binding.tvTcsAmount.setText(NumberFormatter.formatINR(tcs));
            binding.tvTdsAmount.setText(NumberFormatter.formatINR(tds));
            binding.tvTcsTotal.setText(NumberFormatter.formatINR(amount + tcs));
            binding.tvNetPayable.setText(NumberFormatter.formatINR(amount + tcs + gst - tds));
            binding.tvNetPayable.setTextColor(0xFFD4AF37);

            // Show GST amount
            binding.tvTcsGst.setText("GST (3%): " + NumberFormatter.formatINR(gst));
            // TCS threshold warning
            binding.tvTcsWarning.setVisibility(amount >= 200000 ? View.VISIBLE : View.GONE);
        } catch (Exception e) {
            android.util.Log.e("Calc", "tcstds: " + e.getMessage());
        }
    }

    // ── Reset rates from live price ───────────────────────────────────────
    private void resetRates() {
        if (currentPrice == null || binding == null) return;
        int metalIdx = binding.spinnerMetal.getSelectedItemPosition();
        double rate;
        switch (metalIdx) {
            case 1:  rate = currentPrice.getGold10gInrGst("22K") / 10.0; break;
            case 2:  rate = currentPrice.getGold10gInrGst("18K") / 10.0; break;
            case 3:  rate = currentPrice.getSilverPerGramInrGst(); break;
            default: rate = currentPrice.getGoldPerGramInrGst(); break;
        }
        lastPushedRate = rate;
        String rs = String.format(Locale.US, "%.2f", rate);
        if (!binding.etRatePerGram.getText().toString().equals(rs))
            binding.etRatePerGram.setText(rs);
        if (!binding.etMakingRate.getText().toString().equals(rs))
            binding.etMakingRate.setText(rs);
        if (binding.etBuyRate.getText().toString().isEmpty())
            binding.etBuyRate.setText(String.format(Locale.US, "%.2f", rate - 50));
        if (binding.etSellRate.getText().toString().isEmpty())
            binding.etSellRate.setText(rs);
    }

    private void recalcAll() {
        calcUnit(new String[]{"gram", "10g", "kg", "tola", "ounce"});
        calcMaking();
        calcSpread();
        calcTcsTds();
    }

    private double pd(String s, double def) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return def; }
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }

    interface Action { void run(); }

    static class TW implements TextWatcher {
        private final Action a;
        TW(Action a) { this.a = a; }
        @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) {}
        @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
        @Override public void afterTextChanged(Editable s) { a.run(); }
    }

    static class IS implements AdapterView.OnItemSelectedListener {
        private final Action a;
        IS(Action a) { this.a = a; }
        @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { a.run(); }
        @Override public void onNothingSelected(AdapterView<?> p) {}
    }
}
