package com.masaff.app.util;

import android.content.Context;
import android.content.SharedPreferences;

public final class PreferencesHelper {
    private static final String FILE = "masaff_preferences";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_REMINDER_MINUTES = "reminder_minutes";

    private PreferencesHelper() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean notificationsEnabled(Context context) {
        return prefs(context).getBoolean(KEY_NOTIFICATIONS, true);
    }

    public static void setNotificationsEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public static int reminderMinutes(Context context) {
        return prefs(context).getInt(KEY_REMINDER_MINUTES, 60);
    }

    public static void setReminderMinutes(Context context, int minutes) {
        prefs(context).edit().putInt(KEY_REMINDER_MINUTES, minutes).apply();
    }
}
