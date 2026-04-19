package com.aib.allindianbullion.ui.cityrates;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.data.repository.MetalPriceViewModel;
import com.aib.allindianbullion.data.repository.ViewModelHolder;
import com.aib.allindianbullion.databinding.FragmentCityRatesBinding;
import com.aib.allindianbullion.utils.AppConstants;
import java.util.ArrayList;
import java.util.List;

public class CityRatesFragment extends Fragment {

    private FragmentCityRatesBinding binding;
    private MetalPriceViewModel viewModel;
    private CityRatesAdapter adapter;
    private MetalPrice currentPrice;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCityRatesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = ViewModelHolder.getInstance(requireContext());

        adapter = new CityRatesAdapter(new ArrayList<>());
        binding.recyclerCities.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCities.setAdapter(adapter);

        viewModel.priceLiveData.observe(getViewLifecycleOwner(), price -> {
            currentPrice = price;
            filterAndUpdate(binding.etSearch.getText().toString());
        });

        binding.btnSearch.setOnClickListener(v -> {
            boolean visible = binding.etSearch.getVisibility() == View.VISIBLE;
            binding.etSearch.setVisibility(visible ? View.GONE : View.VISIBLE);
            if (!visible) binding.etSearch.requestFocus();
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                filterAndUpdate(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        String[] quickCities = {"Mumbai","Delhi","Bangalore","Chennai","Kolkata","Jaipur"};
        for (String city : quickCities) {
            View pill = LayoutInflater.from(requireContext())
                    .inflate(com.aib.allindianbullion.R.layout.item_city_pill,
                            binding.quickCityPills, false);
            ((android.widget.TextView) pill.findViewById(
                    com.aib.allindianbullion.R.id.tv_pill_city)).setText(city);
            pill.setOnClickListener(v -> scrollToCity(city));
            binding.quickCityPills.addView(pill);
        }
    }

    private void filterAndUpdate(String query) {
        if (currentPrice == null) return;
        List<String[]> filtered = new ArrayList<>();
        for (String[] state : AppConstants.INDIAN_STATES) {
            if (query.isEmpty()
                    || state[0].toLowerCase().contains(query.toLowerCase())
                    || state[1].toLowerCase().contains(query.toLowerCase())) {
                filtered.add(state);
            }
        }
        adapter.updateData(filtered, currentPrice);
    }

    private void scrollToCity(String city) {
        if (currentPrice == null) return;
        List<String[]> states = adapter.getCurrentStates();
        for (int i = 0; i < states.size(); i++) {
            if (states.get(i)[1].equalsIgnoreCase(city)
                    || states.get(i)[0].toLowerCase().contains(city.toLowerCase())) {
                binding.recyclerCities.smoothScrollToPosition(i);
                return;
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
