package com.example.countdown;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class NotificationReceiver extends BroadcastReceiver {
    public static final String EXTRA_EVENT_ID = "extra_event_id";
    public static final String EXTRA_EVENT_NAME = "extra_event_name";
    public static final String EXTRA_EVENT_DATE = "extra_event_date";

    @Override
    public void onReceive(Context context, Intent intent) {
        String name = intent.getStringExtra(EXTRA_EVENT_NAME);
        String date = intent.getStringExtra(EXTRA_EVENT_DATE);
        if (name == null || date == null) {
            return;
        }
        NotificationHelper.showEventNotification(context, name, date);
    }
}
