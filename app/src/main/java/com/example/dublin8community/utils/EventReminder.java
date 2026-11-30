package com.example.dublin8community.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class EventReminder {

    private static final long ONE_HOUR = 60 * 60 * 1000;

    public static void scheduleReminder(Context context, String eventId, String eventName, String location, long startTime) {

        long reminderTime = startTime - ONE_HOUR;

        if (reminderTime <= System.currentTimeMillis()) {
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, EventReminderReceiver.class);
        intent.setAction("com.example.dublin8community.EVENT_REMINDER_" + eventId);
        intent.putExtra("eventId", eventId);
        intent.putExtra("eventName", eventName);
        intent.putExtra("location", location);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, eventId.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (alarmManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);
            }
        }
    }

    public static void cancelReminder(Context context, String evenId) {

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, EventReminderReceiver.class);
        intent.setAction("com.example.dublin8community.EVENT_REMINDER_" + evenId);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, evenId.hashCode(), intent, PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);

        if (alarmManager != null && pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }
}
