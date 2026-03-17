package com.financeapp.activities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.financeapp.R;
import com.financeapp.database.AppDatabase;
import com.financeapp.models.User;
import com.financeapp.receivers.ReminderReceiver;
import com.financeapp.utils.SessionManager;

import java.util.Calendar;
import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchReminder;
    private TextView tvReminderTime;
    private Button btnPickTime;
    private TextView tvProfile, tvUsername;

    private AppDatabase db;
    private SessionManager session;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Settings");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        switchReminder  = findViewById(R.id.switchReminder);
        tvReminderTime  = findViewById(R.id.tvReminderTime);
        btnPickTime     = findViewById(R.id.btnPickTime);
        tvProfile       = findViewById(R.id.tvProfile);
        tvUsername      = findViewById(R.id.tvUsername);

        currentUser = db.userDao().findById(session.getUserId());

        if (currentUser != null) {
            tvUsername.setText("User: " + currentUser.getUsername());
            tvProfile.setText("Profile: " + currentUser.getProfile());
            switchReminder.setChecked(currentUser.isReminderEnabled());
            tvReminderTime.setText("Reminder Time: " + currentUser.getReminderTime());
        }

        switchReminder.setOnCheckedChangeListener((btn, isChecked) -> {
            currentUser.setReminderEnabled(isChecked);
            db.userDao().update(currentUser);
            if (isChecked) {
                scheduleReminder(currentUser.getReminderTime());
                Toast.makeText(this, "Daily reminder enabled", Toast.LENGTH_SHORT).show();
            } else {
                cancelReminder();
                Toast.makeText(this, "Daily reminder disabled", Toast.LENGTH_SHORT).show();
            }
        });

        btnPickTime.setOnClickListener(v -> showTimePicker());
    }

    private void showTimePicker() {
        String[] parts = currentUser.getReminderTime().split(":");
        int hour   = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        new TimePickerDialog(this, (view, h, m) -> {
            String time = String.format(Locale.getDefault(), "%02d:%02d", h, m);
            currentUser.setReminderTime(time);
            db.userDao().update(currentUser);
            tvReminderTime.setText("Reminder Time: " + time);
            if (currentUser.isReminderEnabled()) scheduleReminder(time);
            Toast.makeText(this, "Reminder set for " + time, Toast.LENGTH_SHORT).show();
        }, hour, minute, true).show();
    }

    private void scheduleReminder(String time) {
        String[] parts = time.split(":");
        int hour   = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // If time has passed today, schedule for tomorrow
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("userId", session.getUserId());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, session.getUserId(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent);
        }
    }

    private void cancelReminder() {
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, session.getUserId(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) alarmManager.cancel(pendingIntent);
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
