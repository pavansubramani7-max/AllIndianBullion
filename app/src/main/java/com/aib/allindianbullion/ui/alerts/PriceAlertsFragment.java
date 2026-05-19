package com.aib.allindianbullion.ui.alerts;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.data.repository.ViewModelHolder;
import com.aib.allindianbullion.databinding.FragmentPriceAlertsBinding;
import com.aib.allindianbullion.utils.NumberFormatter;
import com.google.android.material.snackbar.Snackbar;

public class PriceAlertsFragment extends Fragment {

    private FragmentPriceAlertsBinding binding;
    private SharedPreferences prefs;
    private MetalPrice currentPrice;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPriceAlertsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefs = requireContext().getSharedPreferences("price_alerts", android.content.Context.MODE_PRIVATE);

        ViewModelHolder.getInstance(requireContext())
                .priceLiveData.observe(getViewLifecycleOwner(), price -> {
                    currentPrice = price;
                    updateCurrentPriceDisplay(price);
                    initSeekBars(price);
                });

        loadSavedAlerts();
        setupSaveButton();
        setupToggle();
    }

    private void updateCurrentPriceDisplay(MetalPrice p) {
        if (p == null || binding == null) return;
        binding.tvCurrentGold.setText("Current: " + NumberFormatter.formatINR(p.getIbjaGold999WithGst()) + " /10g (incl. GST)");
        binding.tvCurrentSilver.setText("Current: " + NumberFormatter.formatINR(p.getIbjaSilverWithGst()) + " /kg (incl. GST)");
        binding.tvCurrentUsdInr.setText("Current: ₹" + String.format("%.4f", p.usdInr));
    }

    private void initSeekBars(MetalPrice p) {
        if (p == null || binding == null) return;

        // Gold alert seekbar: range ±10% around current price
        double goldBase = p.getIbjaGold999WithGst();
        int goldMin = (int)(goldBase * 0.90);
        int goldMax = (int)(goldBase * 1.10);
        int savedGold = prefs.getInt("alert_gold_target", (int) goldBase);

        binding.seekGold.setMax(goldMax - goldMin);
        int goldProgress = Math.max(0, Math.min(savedGold - goldMin, goldMax - goldMin));
        binding.seekGold.setProgress(goldProgress);
        binding.tvGoldAlertValue.setText(NumberFormatter.formatINR(goldMin + goldProgress));

        binding.seekGold.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p2, boolean fromUser) {
                binding.tvGoldAlertValue.setText(NumberFormatter.formatINR(goldMin + p2));
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        // Silver alert seekbar
        double silvBase = p.getIbjaSilverWithGst();
        int silvMin = (int)(silvBase * 0.90);
        int silvMax = (int)(silvBase * 1.10);
        int savedSilv = prefs.getInt("alert_silver_target", (int) silvBase);

        binding.seekSilver.setMax(silvMax - silvMin);
        int silvProgress = Math.max(0, Math.min(savedSilv - silvMin, silvMax - silvMin));
        binding.seekSilver.setProgress(silvProgress);
        binding.tvSilverAlertValue.setText(NumberFormatter.formatINR(silvMin + silvProgress));

        binding.seekSilver.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p2, boolean fromUser) {
                binding.tvSilverAlertValue.setText(NumberFormatter.formatINR(silvMin + p2));
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
    }

    private void loadSavedAlerts() {
        binding.switchAlerts.setChecked(prefs.getBoolean("alerts_enabled", true));
        binding.switchGoldAlert.setChecked(prefs.getBoolean("gold_alert_on", false));
        binding.switchSilverAlert.setChecked(prefs.getBoolean("silver_alert_on", false));
        binding.switchUsdInrAlert.setChecked(prefs.getBoolean("usdinr_alert_on", false));
        binding.etUsdInrTarget.setText(String.valueOf(prefs.getFloat("alert_usdinr_target", 85f)));
    }

    private void setupSaveButton() {
        binding.btnSaveAlerts.setOnClickListener(v -> {
            if (currentPrice == null) return;
            double goldBase2 = currentPrice.getIbjaGold999WithGst();
            int goldMin2 = (int)(goldBase2 * 0.90);
            int goldTarget = goldMin2 + binding.seekGold.getProgress();

            double silvBase2 = currentPrice.getIbjaSilverWithGst();
            int silvMin2 = (int)(silvBase2 * 0.90);
            int silvTarget = silvMin2 + binding.seekSilver.getProgress();

            float usdInrTarget = 85f;
            try { usdInrTarget = Float.parseFloat(binding.etUsdInrTarget.getText().toString()); }
            catch (Exception ignored) {}

            prefs.edit()
                    .putBoolean("alerts_enabled", binding.switchAlerts.isChecked())
                    .putBoolean("gold_alert_on", binding.switchGoldAlert.isChecked())
                    .putBoolean("silver_alert_on", binding.switchSilverAlert.isChecked())
                    .putBoolean("usdinr_alert_on", binding.switchUsdInrAlert.isChecked())
                    .putInt("alert_gold_target", goldTarget)
                    .putInt("alert_silver_target", silvTarget)
                    .putFloat("alert_usdinr_target", usdInrTarget)
                    .apply();

            Snackbar.make(binding.getRoot(), "✓ Alerts saved successfully!", Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(0xFF26A65B)
                    .show();
        });
    }

    private void setupToggle() {
        binding.switchAlerts.setOnCheckedChangeListener((btn, checked) -> {
            binding.alertsContent.setAlpha(checked ? 1f : 0.4f);
            binding.alertsContent.setEnabled(checked);
        });
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
