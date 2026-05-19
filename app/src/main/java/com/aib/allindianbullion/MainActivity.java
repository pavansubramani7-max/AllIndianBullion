package com.aib.allindianbullion;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.aib.allindianbullion.databinding.ActivityMainBinding;
import com.aib.allindianbullion.data.repository.ViewModelHolder;
import com.aib.allindianbullion.ui.calculator.CalculatorFragment;
import com.aib.allindianbullion.ui.chat.AiChatFragment;
import com.aib.allindianbullion.ui.cityrates.CityRatesFragment;
import com.aib.allindianbullion.ui.home.HomeFragment;
import com.aib.allindianbullion.ui.liverates.LiveRatesFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private final Fragment[] fragments = new Fragment[4];
    private int currentIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewModelHolder.getInstance(this).startAutoRefresh();

        fragments[0] = new HomeFragment();
        fragments[1] = new LiveRatesFragment();
        fragments[2] = new CalculatorFragment();
        fragments[3] = new CityRatesFragment();

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        for (int i = 0; i < fragments.length; i++) {
            ft.add(R.id.fragment_container, fragments[i], "tab_" + i);
            if (i != 0) ft.hide(fragments[i]);
        }
        ft.commitAllowingStateLoss();

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            int index = 0;
            if      (id == R.id.nav_home)       index = 0;
            else if (id == R.id.nav_live_rates)  index = 1;
            else if (id == R.id.nav_calculator)  index = 2;
            else if (id == R.id.nav_city_rates)  index = 3;
            switchTab(index);
            return true;
        });

        binding.fabAiChat.setOnClickListener(v -> {
            AiChatFragment chat = new AiChatFragment();
            chat.show(getSupportFragmentManager(), "ai_chat");
        });
    }

    public void switchTab(int index) {
        if (index == currentIndex) return;
        getSupportFragmentManager().beginTransaction()
                .hide(fragments[currentIndex])
                .show(fragments[index])
                .commitAllowingStateLoss();
        currentIndex = index;
    }

    public void navigateTo(int index) {
        int[] ids = {R.id.nav_home, R.id.nav_live_rates, R.id.nav_calculator, R.id.nav_city_rates};
        if (index < ids.length) binding.bottomNav.setSelectedItemId(ids[index]);
    }
}
