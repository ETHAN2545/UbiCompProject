package com.example.dublin8community.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class EventReminder {

    private static final long ONE_HOUR = 60 * 60 * 1000;

    private static PendingIntent getReminderPendingIntent(Context context, String eventId, String eventName, String location, boolean create) {

        Intent intent = new Intent(context, EventReminderReceiver.class);

        intent.setAction("com.example.dublin8community.EVENT_REMINDER_" + eventId);

        intent.putExtra("eventId", eventId);
        intent.putExtra("eventName", eventName);
        intent.putExtra("location", location);

        int flags = PendingIntent.FLAG_IMMUTABLE;

        if (create) {
            flags |= PendingIntent.FLAG_UPDATE_CURRENT;
        } else {
            flags |= PendingIntent.FLAG_NO_CREATE;
        }

        return PendingIntent.getBroadcast(context, eventId.hashCode(), intent, flags);
    }

    public static void scheduleReminder(Context context, String eventId, String eventName, String location, long startTime) {

        long reminderTime = startTime - ONE_HOUR;

        if (reminderTime <= System.currentTimeMillis()) {
            cancelReminder(context, eventId);
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        PendingIntent pendingIntent = getReminderPendingIntent(context, eventId, eventName, location, true);

        if (alarmManager != null) {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);

            } else {

                alarmManager.set(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);
            }
        }
    }

    public static void cancelReminder(Context context, String eventId) {

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        PendingIntent pendingIntent = getReminderPendingIntent(context, eventId, null, null, false);

        if (alarmManager != null && pendingIntent != null) {

            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    public static boolean isReminderScheduled(Context context, String eventId) {

        PendingIntent pendingIntent = getReminderPendingIntent(context, eventId, null, null, false);

        return pendingIntent != null;
    }
}
