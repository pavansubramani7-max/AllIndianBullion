package com.aib.allindianbullion.services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.aib.allindianbullion.MainActivity;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.MetalPrice;

public class PriceAlertService {
    private static final String CHANNEL_ID = "aib_price_alerts";
    private final Context context;
    private final SharedPreferences prefs;
    private final NotificationManager notificationManager;

    public PriceAlertService(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences("price_alerts", Context.MODE_PRIVATE);
        this.notificationManager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "AIB Price Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Live gold, silver & forex price alerts");
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 300, 150, 300});
            channel.enableLights(true);
            channel.setLightColor(0xFFD4AF37);
            notificationManager.createNotificationChannel(channel);
        }
    }

    public void checkAndNotify(MetalPrice price) {
        if (price == null || !prefs.getBoolean("alerts_enabled", true)) return;

        // Gold alert
        if (prefs.getBoolean("gold_alert_on", false)) {
            int goldTarget = prefs.getInt("alert_gold_target", 0);
            double goldPrice = price.getIbjaGold999WithGst();
            double lastGold = prefs.getFloat("last_notified_gold", 0);
            if (goldTarget > 0 && lastGold > 0) {
                boolean crossedUp   = lastGold < goldTarget && goldPrice >= goldTarget;
                boolean crossedDown = lastGold > goldTarget && goldPrice <= goldTarget;
                if (crossedUp || crossedDown) {
                    String dir = crossedUp ? "reached ▲" : "dropped to ▼";
                    sendNotification(1001, "🥇 Gold Alert",
                            String.format("Gold %s ₹%,d! Current: ₹%,.0f /10g", dir, goldTarget, goldPrice),
                            0xFFD4AF37);
                }
            }
            prefs.edit().putFloat("last_notified_gold", (float) goldPrice).apply();
        }

        // Silver alert
        if (prefs.getBoolean("silver_alert_on", false)) {
            int silvTarget = prefs.getInt("alert_silver_target", 0);
            double silvPrice = price.getIbjaSilverWithGst();
            double lastSilv = prefs.getFloat("last_notified_silver", 0);
            if (silvTarget > 0 && lastSilv > 0) {
                boolean crossedUp   = lastSilv < silvTarget && silvPrice >= silvTarget;
                boolean crossedDown = lastSilv > silvTarget && silvPrice <= silvTarget;
                if (crossedUp || crossedDown) {
                    String dir = crossedUp ? "reached ▲" : "dropped to ▼";
                    sendNotification(1002, "🥈 Silver Alert",
                            String.format("Silver %s ₹%,d! Current: ₹%,.0f /kg", dir, silvTarget, silvPrice),
                            0xFFC0C0C0);
                }
            }
            prefs.edit().putFloat("last_notified_silver", (float) silvPrice).apply();
        }

        // USD/INR alert
        if (prefs.getBoolean("usdinr_alert_on", false)) {
            float usdTarget = prefs.getFloat("alert_usdinr_target", 0);
            double usdInr = price.usdInr;
            double lastUsd = prefs.getFloat("last_notified_usdinr", 0);
            if (usdTarget > 0 && lastUsd > 0) {
                boolean crossedUp   = lastUsd < usdTarget && usdInr >= usdTarget;
                boolean crossedDown = lastUsd > usdTarget && usdInr <= usdTarget;
                if (crossedUp || crossedDown) {
                    String dir = crossedUp ? "crossed ▲" : "dropped ▼";
                    sendNotification(1003, "💱 USD/INR Alert",
                            String.format("USD/INR %s ₹%.2f! Current: ₹%.4f", dir, usdTarget, usdInr),
                            0xFF1DA1F2);
                }
            }
            prefs.edit().putFloat("last_notified_usdinr", (float) usdInr).apply();
        }
    }

    private void sendNotification(int id, String title, String message, int color) {
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_trending_up)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setColor(color)
                .setVibrate(new long[]{0, 300, 150, 300});

        notificationManager.notify(id, builder.build());
    }
}
