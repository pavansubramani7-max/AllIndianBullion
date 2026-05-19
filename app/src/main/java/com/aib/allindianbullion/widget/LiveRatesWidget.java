package com.aib.allindianbullion.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import com.aib.allindianbullion.MainActivity;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.data.repository.MetalPriceRepository;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LiveRatesWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_live_rates);
        
        MetalPriceRepository repo = new MetalPriceRepository(context);
        MetalPrice price = repo.getCachedPrice();
        
        if (price != null) {
            views.setTextViewText(R.id.widget_gold_price,
                String.format(Locale.US, "₹%,.0f", price.getIbjaGold999WithGst()));
            views.setTextViewText(R.id.widget_silver_price,
                String.format(Locale.US, "₹%,.0f", price.getIbjaSilverWithGst()));
            views.setTextViewText(R.id.widget_usd_inr,
                String.format(Locale.US, "₹%.2f", price.usdInr));
            String time = new SimpleDateFormat("hh:mm a", Locale.US).format(new Date());
            views.setTextViewText(R.id.widget_time, time + (price.ambicaLive ? " • Ambica" : " • Live"));
        }
        
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent);
        
        appWidgetManager.updateAppWidget(appWidgetId, views);
    }
}
