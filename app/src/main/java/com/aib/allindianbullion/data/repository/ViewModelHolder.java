package com.aib.allindianbullion.data.repository;

import android.content.Context;

public class ViewModelHolder {

    private static MetalPriceViewModel instance;

    public static MetalPriceViewModel getInstance(Context context) {
        if (instance == null) {
            instance = new MetalPriceViewModel();
            instance.init(context.getApplicationContext());
            instance.startAutoRefresh();
        }
        return instance;
    }

    public static void clear() {
        if (instance != null) {
            instance.onCleared();
            instance = null;
        }
    }
}
