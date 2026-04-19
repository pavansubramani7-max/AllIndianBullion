package com.aib.allindianbullion.data.network;

import com.aib.allindianbullion.data.model.Enquiry;

public class FirebaseService {

    public interface ResultCallback {
        void onResult(boolean success);
    }

    public void submitEnquiry(Enquiry enquiry, ResultCallback callback) {
        // Firebase not configured — returns false gracefully
        // Add real Firebase when google-services.json is set up
        callback.onResult(false);
    }

    public void savePriceAlert(String userId, String metal,
                                double targetPrice, ResultCallback callback) {
        callback.onResult(false);
    }
}
