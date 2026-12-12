package com.masaff.app.reminder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.masaff.app.R;
import com.masaff.app.ui.LoginActivity;

public final class NotificationHelper {
    public static final String CHANNEL_ID = "parking_reminders";

    private NotificationHelper() {}

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Parking reminders", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Reminders for active Masaff parking sessions");
            context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    public static void showParkingReminder(Context context, String areaName) {
        Intent openIntent = new Intent(context, LoginActivity.class);
        PendingIntent contentIntent = PendingIntent.getActivity(context, 22, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle("Masaff parking reminder")
                .setContentText("Your parking session at " + areaName + " is still active.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);
        try {
            NotificationManagerCompat.from(context).notify(1001, builder.build());
        } catch (SecurityException ignored) {
        }
    }
}
