package com.aib.allindianbullion.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.utils.AppConstants;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class MetalPriceViewModel extends ViewModel {

    public final MutableLiveData<MetalPrice> priceLiveData      = new MutableLiveData<>();
    public final MutableLiveData<Boolean>    loadingLiveData    = new MutableLiveData<>(false);
    public final MutableLiveData<String>     errorLiveData      = new MutableLiveData<>();
    public final MutableLiveData<String>     lastUpdatedLiveData = new MutableLiveData<>("--");

    private MetalPriceRepository repository;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean autoRefreshStarted = false;

    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            fetchPrices();
            mainHandler.postDelayed(this, AppConstants.REFRESH_INTERVAL_MS);
        }
    };

    // Call this once from Fragment/Activity before using the ViewModel
    public void init(@NonNull Context context) {
        if (repository == null) {
            repository = new MetalPriceRepository(context.getApplicationContext());
        }
    }

    public void startAutoRefresh() {
        if (autoRefreshStarted || repository == null) return;
        autoRefreshStarted = true;

        // Show cached price immediately while live fetch runs
        MetalPrice cached = repository.getCachedPrice();
        if (cached != null) {
            priceLiveData.postValue(cached);
            updateLastFetchedLabel(repository.getLastFetchTime());
        }

        mainHandler.post(refreshRunnable);
    }

    public void fetchPrices() {
        if (repository == null) return;
        loadingLiveData.postValue(true);

        repository.fetchLivePrices(new MetalPriceRepository.PriceCallback() {
            @Override
            public void onSuccess(MetalPrice price) {
                priceLiveData.postValue(price);
                errorLiveData.postValue(null);
                loadingLiveData.postValue(false);
                updateLastFetchedLabel(System.currentTimeMillis());
            }

            @Override
            public void onError(MetalPrice fallback, String message) {
                priceLiveData.postValue(fallback);
                errorLiveData.postValue(message);
                loadingLiveData.postValue(false);
                updateLastFetchedLabel(repository.getLastFetchTime());
            }
        });
    }

    private void updateLastFetchedLabel(long timeMs) {
        if (timeMs <= 0) {
            lastUpdatedLiveData.postValue("Never updated");
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm:ss a", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        lastUpdatedLiveData.postValue("Updated: " + sdf.format(new Date(timeMs)) + " IST");
    }

    @Override
    protected void onCleared() {
        mainHandler.removeCallbacks(refreshRunnable);
        super.onCleared();
    }
}
