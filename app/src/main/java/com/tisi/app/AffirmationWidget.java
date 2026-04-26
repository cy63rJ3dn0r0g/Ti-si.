package com.tisi.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.provider.Settings;
import android.widget.RemoteViews;
import java.util.Random;

public class AffirmationWidget extends AppWidgetProvider {

    private static final String[] FEMALE_DEFAULTS = {
        "Vredna ljubavi", "Dovoljna baš takva kakva jesi", "Snažna i nepokolebljiva", 
        "Izvor mira", "Kreatorka svoje sreće", "Puna potencijala", "Slobodna da budeš svoja"
    };

    private static final String[] MALE_DEFAULTS = {
        "Vredan ljubavi", "Dovoljan baš takav kakav jesi", "Snažan i nepokolebljiv", 
        "Izvor mira", "Kreator svoje sreće", "Pun potencijala", "Slobodan da budeš svoj"
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    private void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.affirmation_widget);
        
        // Try multiple storage names used by Capacitor Preferences
        String[] prefsNames = {"CapacitorStorage", "_capacitor_preferences"};
        String genderRaw = null;
        for (String name : prefsNames) {
            SharedPreferences p = context.getSharedPreferences(name, Context.MODE_PRIVATE);
            genderRaw = p.getString("user_gender", null);
            if (genderRaw != null) break;
        }
        
        // Clean up the value
        String gender = "f";
        if (genderRaw != null) {
            gender = genderRaw.replace("\"", "").trim().toLowerCase();
        }

        Random random = new Random();
        String affirmation;
        if ("m".equals(gender)) {
            affirmation = "Ti si " + MALE_DEFAULTS[random.nextInt(MALE_DEFAULTS.length)].toLowerCase();
        } else {
            affirmation = "Ti si " + FEMALE_DEFAULTS[random.nextInt(FEMALE_DEFAULTS.length)].toLowerCase();
        }

        views.setTextViewText(R.id.widget_text, affirmation);

        // Click on background refreshes affirmation
        Intent updateIntent = new Intent(context, AffirmationWidget.class);
        updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, new int[]{appWidgetId});
        PendingIntent pendingUpdate = PendingIntent.getBroadcast(context, appWidgetId * 10, updateIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_container, pendingUpdate);

        // Click on text opens the app
        Intent configIntent = new Intent(context, MainActivity.class);
        PendingIntent configPendingIntent = PendingIntent.getActivity(context, appWidgetId * 10 + 1, configIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_text, configPendingIntent);

        // Click on gear opens system settings
        Intent settingsIntent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        settingsIntent.setData(Uri.parse("package:" + context.getPackageName()));
        settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent settingsPendingIntent = PendingIntent.getActivity(context, appWidgetId * 10 + 2, settingsIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_settings, settingsPendingIntent);

        appWidgetManager.updateAppWidget(appWidgetId, views);
    }
}
