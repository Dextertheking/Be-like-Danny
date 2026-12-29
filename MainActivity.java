package com.example.belikedanny;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.Manifest;
import android.content.pm.PackageManager;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import java.util.Locale;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private Spinner intervalSpinner;
    private Switch remindersSwitch;
    private TextView startTimeText, endTimeText;
    private int startMinutes = 8 * 60, endMinutes = 22 * 60;
    private final String[] intervals = {"Every 30 minutes", "Every 1 hour", "Every 90 minutes", "Every 2 hours", "Every 3 hours", "Every 4 hours"};

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("hydration", MODE_PRIVATE);
        startMinutes = prefs.getInt("startMinutes", 8 * 60);
        endMinutes = prefs.getInt("endMinutes", 22 * 60);
        createChannel();
        buildScreen();
        askNotificationPermission();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(22), dp(18), dp(22), dp(24));
        root.setBackgroundColor(Color.rgb(16,16,16));

        TextView title = new TextView(this);
        title.setText("BE LIKE DANNY!");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(54)));

        TextView subtitle = new TextView(this);
        subtitle.setText("DRINK SOME FUCKING WATER.");
        subtitle.setTextColor(Color.rgb(90,170,255));
        subtitle.setTextSize(16);
        subtitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(34)));

        ImageView photo = new ImageView(this);
        photo.setImageResource(R.drawable.danny_photo);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams photoParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        photoParams.setMargins(0, dp(14), 0, dp(18));
        root.addView(photo, photoParams);

        TextView remember = new TextView(this);
        remember.setText("REMEMBER!");
        remember.setTextColor(Color.WHITE);
        remember.setTextSize(27);
        remember.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        remember.setGravity(Gravity.CENTER);
        root.addView(remember, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView intervalLabel = new TextView(this);
        intervalLabel.setText("How often should Danny remind you?");
        intervalLabel.setTextColor(Color.LTGRAY);
        intervalLabel.setTextSize(15);
        intervalLabel.setGravity(Gravity.CENTER);
        root.addView(intervalLabel, new LinearLayout.LayoutParams(-1, dp(35)));

        intervalSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, intervals);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        intervalSpinner.setAdapter(adapter);
        intervalSpinner.setSelection(prefs.getInt("intervalIndex", 1));
        root.addView(intervalSpinner, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView hoursLabel = new TextView(this);
        hoursLabel.setText("Danny's working hours");
        hoursLabel.setTextColor(Color.LTGRAY);
        hoursLabel.setTextSize(15);
        hoursLabel.setGravity(Gravity.CENTER);
        root.addView(hoursLabel, new LinearLayout.LayoutParams(-1, dp(36)));

        LinearLayout timesRow = new LinearLayout(this);
        timesRow.setOrientation(LinearLayout.HORIZONTAL);
        timesRow.setGravity(Gravity.CENTER);
        startTimeText = new TextView(this);
        endTimeText = new TextView(this);
        styleTimeButton(startTimeText);
        styleTimeButton(endTimeText);
        startTimeText.setText("Start: " + formatTime(startMinutes));
        endTimeText.setText("End: " + formatTime(endMinutes));
        timesRow.addView(startTimeText, new LinearLayout.LayoutParams(0, dp(48), 1f));
        timesRow.addView(endTimeText, new LinearLayout.LayoutParams(0, dp(48), 1f));
        root.addView(timesRow, new LinearLayout.LayoutParams(-1, dp(52)));
        startTimeText.setOnClickListener(v -> showTimePicker(true));
        endTimeText.setOnClickListener(v -> showTimePicker(false));

        remindersSwitch = new Switch(this);
        remindersSwitch.setText("  Hydration reminders");
        remindersSwitch.setTextColor(Color.WHITE);
        remindersSwitch.setTextSize(16);
        remindersSwitch.setChecked(prefs.getBoolean("enabled", false));
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(-1, dp(55));
        switchParams.setMargins(dp(4), dp(8), dp(4), dp(6));
        root.addView(remindersSwitch, switchParams);

        Button save = new Button(this);
        save.setText("LET DANNY HANDLE IT");
        save.setTextSize(15);
        save.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        save.setTextColor(Color.WHITE);
        save.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(20,105,205)));
        root.addView(save, new LinearLayout.LayoutParams(-1, dp(54)));

        TextView foot = new TextView(this);
        foot.setText("A tiny app. A hydrated human. A better 2027.");
        foot.setTextColor(Color.GRAY);
        foot.setTextSize(12);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footParams = new LinearLayout.LayoutParams(-1, dp(35));
        footParams.setMargins(0, dp(8), 0, 0);
        root.addView(foot, footParams);

        setContentView(root);
        save.setOnClickListener(v -> {
            int idx = intervalSpinner.getSelectedItemPosition();
            boolean enabled = remindersSwitch.isChecked();
            prefs.edit().putInt("intervalIndex", idx).putBoolean("enabled", enabled)
                    .putInt("startMinutes", startMinutes).putInt("endMinutes", endMinutes).apply();
            if (enabled) {
                scheduleReminder();
                Toast.makeText(this, "Danny's on duty " + formatTime(startMinutes) + "–" + formatTime(endMinutes) + ". Hydrate!", Toast.LENGTH_LONG).show();
            } else {
                cancelReminder();
                Toast.makeText(this, "Reminders paused. Don't forget to drink.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void styleTimeButton(TextView tv) {
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(16);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(8), 0, dp(8), 0);
        tv.setBackgroundColor(Color.rgb(42,42,42));
    }

    private void showTimePicker(boolean isStart) {
        int value = isStart ? startMinutes : endMinutes;
        new TimePickerDialog(this, (view, hour, minute) -> {
            int picked = hour * 60 + minute;
            if (isStart) {
                startMinutes = picked;
                startTimeText.setText("Start: " + formatTime(startMinutes));
            } else {
                endMinutes = picked;
                endTimeText.setText("End: " + formatTime(endMinutes));
            }
        }, value / 60, value % 60, true).show();
    }

    private String formatTime(int mins) {
        return String.format(Locale.getDefault(), "%02d:%02d", mins / 60, mins % 60);
    }

    private long intervalMillis() {
        long[] values = {30, 60, 90, 120, 180, 240};
        return values[prefs.getInt("intervalIndex", 1)] * 60L * 1000L;
    }

    private void scheduleReminder() {
        AlarmManager am = (AlarmManager)getSystemService(ALARM_SERVICE);
        PendingIntent pi = reminderPendingIntent();
        long first = System.currentTimeMillis() + intervalMillis();
        if (am != null) am.setInexactRepeating(AlarmManager.RTC_WAKEUP, first, intervalMillis(), pi);
    }

    private void cancelReminder() {
        AlarmManager am = (AlarmManager)getSystemService(ALARM_SERVICE);
        if (am != null) am.cancel(reminderPendingIntent());
    }

    private PendingIntent reminderPendingIntent() {
        Intent i = new Intent(this, HydrationReceiver.class);
        return PendingIntent.getBroadcast(this, 100, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel("danny_hydration", "Be Like Danny hydration reminders", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Time to drink some water.");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
}
