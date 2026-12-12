package com.masaff.app;

import android.app.Application;

import com.masaff.app.data.MasaffRepository;
import com.masaff.app.reminder.NotificationHelper;

public class MasaffApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.createChannel(this);
        MasaffRepository.getInstance(this).seedDemoParkingAreasIfNeeded();
    }
}
