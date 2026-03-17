package com.financeapp.receivers;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.financeapp.R;
import com.financeapp.activities.AddTransactionActivity;
import com.financeapp.database.AppDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID   = "finance_reminder_channel";
    private static final int    NOTIFICATION_ID = 1001;

    @Override
    public void onReceive(Context context, Intent intent) {
        int userId = intent.getIntExtra("userId", -1);
        if (userId == -1) return;

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        AppDatabase db = AppDatabase.getInstance(context);

        int count = db.transactionDao().countTodayTransactions(userId, today);

        // Only notify if no transaction logged today
        if (count == 0) {
            sendNotification(context);
        }
    }

    private void sendNotification(Context context) {
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Create channel for Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Finance Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Daily financial logging reminder");
            manager.createNotificationChannel(channel);
        }

        Intent tapIntent = new Intent(context, AddTransactionActivity.class);
        tapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("💰 Daily Finance Reminder")
                .setContentText("You haven't logged today's income or expense. Tap to log now!")
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("You haven't logged today's income or expense yet. Keep up your financial discipline — it only takes a moment!"))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        manager.notify(NOTIFICATION_ID, builder.build());
    }
}
