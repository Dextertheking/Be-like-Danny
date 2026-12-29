package com.example.belikedanny;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences("hydration", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("enabled", false)) return;
        int idx = prefs.getInt("intervalIndex", 1);
        long[] mins = {30, 60, 90, 120, 180, 240};
        long interval = mins[Math.max(0, Math.min(idx, mins.length - 1))] * 60L * 1000L;
        Intent alarmIntent = new Intent(context, HydrationReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, 100, alarmIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.setInexactRepeating(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + interval, interval, pi);
    }
}
