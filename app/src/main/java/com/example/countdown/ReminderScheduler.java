package com.example.countdown;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;
import java.util.List;

public final class ReminderScheduler {
    private ReminderScheduler() {
    }

    public static void scheduleEvent(Context context, Event event) {
        Calendar triggerTime = DateUtils.reminderTime(event.date);
        if (triggerTime == null || triggerTime.getTimeInMillis() <= System.currentTimeMillis()) {
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent pendingIntent = pendingIntentFor(context, event, PendingIntent.FLAG_UPDATE_CURRENT);
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime.getTimeInMillis(), pendingIntent);
    }

    public static void cancelEvent(Context context, Event event) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        alarmManager.cancel(pendingIntentFor(context, event, PendingIntent.FLAG_UPDATE_CURRENT));
    }

    public static void rescheduleAll(Context context) {
        List<Event> events = EventStore.getEvents(context);
        for (Event event : events) {
            scheduleEvent(context, event);
        }
    }

    private static PendingIntent pendingIntentFor(Context context, Event event, int flag) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra(NotificationReceiver.EXTRA_EVENT_ID, event.id);
        intent.putExtra(NotificationReceiver.EXTRA_EVENT_NAME, event.name);
        intent.putExtra(NotificationReceiver.EXTRA_EVENT_DATE, event.date);

        int flags = flag;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        return PendingIntent.getBroadcast(context, event.id.hashCode(), intent, flags);
    }
}
