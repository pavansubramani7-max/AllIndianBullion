package com.aib.allindianbullion.ui.calculator;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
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

public class CalculatorFragment extends Fragment {

    private FragmentCalculatorBinding binding;
    private MetalPriceViewModel viewModel;
    private MetalPrice currentPrice;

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
        viewModel.priceLiveData.observe(getViewLifecycleOwner(), price -> {
            currentPrice = price;
            resetRates();
            recalcAll();
        });

        setupTabs();
        setupUnitConverter();
        setupMakingCharges();
        setupBuySell();
        setupTcsTds();
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                binding.tab1Content.setVisibility(tab.getPosition() == 0 ? View.VISIBLE : View.GONE);
                binding.tab2Content.setVisibility(tab.getPosition() == 1 ? View.VISIBLE : View.GONE);
                binding.tab3Content.setVisibility(tab.getPosition() == 2 ? View.VISIBLE : View.GONE);
                binding.tab4Content.setVisibility(tab.getPosition() == 3 ? View.VISIBLE : View.GONE);
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
        binding.tab1Content.setVisibility(View.VISIBLE);
        binding.tab2Content.setVisibility(View.GONE);
        binding.tab3Content.setVisibility(View.GONE);
        binding.tab4Content.setVisibility(View.GONE);
    }

    private void setupUnitConverter() {
        String[] units  = {"gram","10g","kg","tola","ounce"};
        String[] labels = {"Gram","10g","Kg","Tola","Ounce"};
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, labels);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerUnit.setAdapter(unitAdapter);

        ArrayAdapter<String> metalAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new String[]{"Gold","Silver"});
        metalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerMetal.setAdapter(metalAdapter);

        TextWatcher watcher = new SimpleTextWatcher(() -> calcUnitConverter(units));
        binding.etAmount.addTextChangedListener(watcher);
        binding.etRatePerGram.addTextChangedListener(watcher);
        binding.spinnerUnit.setOnItemSelectedListener(new SimpleItemSelected(() -> calcUnitConverter(units)));
        binding.spinnerMetal.setOnItemSelectedListener(new SimpleItemSelected(() -> {
            resetRates(); calcUnitConverter(units);
        }));
        binding.btnResetRate.setOnClickListener(v -> { resetRates(); calcUnitConverter(units); });
    }

    private void calcUnitConverter(String[] units) {
        try {
            double amount = parseDouble(binding.etAmount.getText().toString(), 10);
            double rate   = parseDouble(binding.etRatePerGram.getText().toString(), 0);
            String fromUnit = units[binding.spinnerUnit.getSelectedItemPosition()];
            double grams = PriceCalculator.convertUnit(amount, fromUnit, "gram");
            double value = grams * rate;
            binding.tvResultGram.setText(String.format("%.4f g", grams));
            binding.tvResult10g.setText(String.format("%.4f", grams / 10));
            binding.tvResultKg.setText(String.format("%.6f", grams / 1000));
            binding.tvResultTola.setText(String.format("%.4f", grams / AppConstants.TOLA_GRAMS));
            binding.tvResultOunce.setText(String.format("%.4f", grams / AppConstants.OUNCE_GRAMS));
            binding.tvResultValue.setText(NumberFormatter.formatINR(value));
        } catch (Exception ignored) {}
    }

    private void setupMakingCharges() {
        ArrayAdapter<String> gstAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new String[]{"3%","5%","18%"});
        gstAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerGst.setAdapter(gstAdapter);

        TextWatcher watcher = new SimpleTextWatcher(this::calcMaking);
        binding.etMakingRate.addTextChangedListener(watcher);
        binding.etMakingWeight.addTextChangedListener(watcher);
        binding.etMakingCharge.addTextChangedListener(watcher);
        binding.spinnerGst.setOnItemSelectedListener(new SimpleItemSelected(this::calcMaking));
        binding.toggleMakingType.addOnButtonCheckedListener((g, id, checked) -> { if (checked) calcMaking(); });
    }

    private void calcMaking() {
        try {
            double rate   = parseDouble(binding.etMakingRate.getText().toString(), 0);
            double weight = parseDouble(binding.etMakingWeight.getText().toString(), 0);
            double making = parseDouble(binding.etMakingCharge.getText().toString(), 0);
            double gstPct = parseDouble(new String[]{"3","5","18"}[binding.spinnerGst.getSelectedItemPosition()], 3);
            boolean isPct = binding.toggleMakingType.getCheckedButtonId() == R.id.btn_pct;
            double base      = rate * weight;
            double makingAmt = isPct ? base * (making / 100.0) : making;
            double gst       = (base + makingAmt) * (gstPct / 100.0);
            double total     = base + makingAmt + gst;
            binding.tvMakingBase.setText(NumberFormatter.formatINR(base));
            binding.tvMakingAmount.setText(NumberFormatter.formatINR(makingAmt));
            binding.tvMakingGst.setText(NumberFormatter.formatINR(gst));
            binding.tvMakingTotal.setText(NumberFormatter.formatINR(total));
        } catch (Exception ignored) {}
    }

    private void setupBuySell() {
        TextWatcher watcher = new SimpleTextWatcher(this::calcSpread);
        binding.etBuyRate.addTextChangedListener(watcher);
        binding.etSellRate.addTextChangedListener(watcher);
        binding.etSpreadWeight.addTextChangedListener(watcher);
    }

    private void calcSpread() {
        try {
            double buy    = parseDouble(binding.etBuyRate.getText().toString(), 0);
            double sell   = parseDouble(binding.etSellRate.getText().toString(), 0);
            double weight = parseDouble(binding.etSpreadWeight.getText().toString(), 0);
            double profit = PriceCalculator.spreadProfit(buy, sell, weight);
            double pct    = buy > 0 ? ((sell - buy) / buy) * 100 : 0;
            boolean isProfit = profit >= 0;
            binding.tvSpreadResult.setText(NumberFormatter.formatINR(Math.abs(profit)));
            binding.tvSpreadLabel.setText(isProfit ? "Profit" : "Loss");
            binding.tvSpreadPct.setText(String.format("%.2f%%", Math.abs(pct)));
            int color = isProfit ? 0xFF26A65B : 0xFFE74C3C;
            binding.tvSpreadResult.setTextColor(color);
            binding.tvSpreadLabel.setTextColor(color);
            binding.tvSpreadPct.setTextColor(color);
            binding.ivSpreadIcon.setImageResource(isProfit ? R.drawable.ic_trending_up : R.drawable.ic_trending_down);
            binding.ivSpreadIcon.setColorFilter(color);
        } catch (Exception ignored) {}
    }

    private void setupTcsTds() {
        TextWatcher watcher = new SimpleTextWatcher(this::calcTcsTds);
        binding.etTxnAmount.addTextChangedListener(watcher);
        binding.etTcsPct.addTextChangedListener(watcher);
        binding.etTdsPct.addTextChangedListener(watcher);
    }

    private void calcTcsTds() {
        try {
            double amount = parseDouble(binding.etTxnAmount.getText().toString(), 0);
            double tcsPct = parseDouble(binding.etTcsPct.getText().toString(), 1);
            double tdsPct = parseDouble(binding.etTdsPct.getText().toString(), 0.1);
            double tcs    = PriceCalculator.tcsAmount(amount, tcsPct);
            double tds    = PriceCalculator.tdsAmount(amount, tdsPct);
            binding.tvTcsAmount.setText(NumberFormatter.formatINR(tcs));
            binding.tvTdsAmount.setText(NumberFormatter.formatINR(tds));
            binding.tvTcsTotal.setText(NumberFormatter.formatINR(amount + tcs));
            binding.tvNetPayable.setText(NumberFormatter.formatINR(amount - tds));
        } catch (Exception ignored) {}
    }

    private void resetRates() {
        if (currentPrice == null || binding == null) return;
        boolean isGold = binding.spinnerMetal.getSelectedItemPosition() == 0;
        double rate = isGold ? currentPrice.getGoldPerGramInr() : currentPrice.getSilverPerGramInr();
        String rateStr = String.format("%.2f", rate);
        if (!binding.etRatePerGram.getText().toString().equals(rateStr))
            binding.etRatePerGram.setText(rateStr);
        if (!binding.etMakingRate.getText().toString().equals(rateStr))
            binding.etMakingRate.setText(rateStr);
        if (binding.etBuyRate.getText().toString().isEmpty())
            binding.etBuyRate.setText(String.format("%.2f", rate - 50));
        if (binding.etSellRate.getText().toString().isEmpty())
            binding.etSellRate.setText(rateStr);
    }

    private void recalcAll() {
        calcUnitConverter(new String[]{"gram","10g","kg","tola","ounce"});
        calcMaking();
        calcSpread();
        calcTcsTds();
    }

    private double parseDouble(String s, double def) {
        try { return Double.parseDouble(s.trim()); }
        catch (Exception e) { return def; }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    interface Action { void run(); }

    static class SimpleTextWatcher implements TextWatcher {
        private final Action action;
        SimpleTextWatcher(Action a) { this.action = a; }
        @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
        @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
        @Override public void afterTextChanged(Editable s) { action.run(); }
    }

    static class SimpleItemSelected implements AdapterView.OnItemSelectedListener {
        private final Action action;
        SimpleItemSelected(Action a) { this.action = a; }
        @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { action.run(); }
        @Override public void onNothingSelected(AdapterView<?> p) {}
    }
}
