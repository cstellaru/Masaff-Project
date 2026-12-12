package com.masaff.app.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.masaff.app.data.MasaffRepository;
import com.masaff.app.util.PreferencesHelper;

public class ReminderReceiver extends BroadcastReceiver {
    public static final String EXTRA_AREA_NAME = "area_name";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!PreferencesHelper.notificationsEnabled(context)) return;
        if (MasaffRepository.getInstance(context).getActiveSession() == null) return;
        String area = intent.getStringExtra(EXTRA_AREA_NAME);
        NotificationHelper.showParkingReminder(context, area == null ? "your saved location" : area);
    }
}
