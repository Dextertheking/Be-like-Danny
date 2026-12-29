package com.example.belikedanny;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import java.util.Calendar;

public class HydrationReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences("hydration", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("enabled", false)) return;

        int start = prefs.getInt("startMinutes", 8 * 60);
        int end = prefs.getInt("endMinutes", 22 * 60);
        Calendar now = Calendar.getInstance();
        int current = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);

        // Only show reminders inside the user's selected daily window.
        boolean inWindow = start < end ? (current >= start && current < end)
                                      : (current >= start || current < end);
        if (!inWindow) return;

        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent content = PendingIntent.getActivity(context, 101, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Bitmap photo = BitmapFactory.decodeResource(context.getResources(), R.drawable.danny_photo);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, "danny_hydration")
                : new Notification.Builder(context);

        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("BE LIKE DANNY!")
                .setContentText("DRINK SOME FUCKING WATER. REMEMBER!")
                .setStyle(new Notification.BigPictureStyle().bigPicture(photo).setSummaryText("Hydrate, you beautiful idiot."))
                .setPriority(Notification.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(content);

        NotificationManager nm = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(200, builder.build());
    }
}
