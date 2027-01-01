package com.mahadi.gesturelauncher;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class KeepAliveReceiver extends BroadcastReceiver {

    private static final String TAG = "KeepAliveReceiver";
    public static final String ACTION_KEEP_ALIVE = "com.mahadi.gesturelauncher.KEEP_ALIVE";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Heartbeat alarm received.");
        
        // Force service to remain active or let the OS re-bind it
        if (NavbarAccessibilityService.isRunning) {
            Log.d(TAG, "Gesture Accessibility Service is running fine.");
        } else {
            Log.d(TAG, "Gesture Accessibility Service is not running. Resurrecting process...");
            // Just running this broadcast receiver resurrected the process.
            // Let's send a config broadcast to see if it can wake up any bindings.
            Intent configChanged = new Intent("com.mahadi.gesturelauncher.CONFIG_CHANGED");
            configChanged.setPackage(context.getPackageName());
            context.sendBroadcast(configChanged);
        }

        // Re-schedule the alarm to keep it repeating under Doze / Standby limits
        scheduleKeepAlive(context);
    }

    public static void scheduleKeepAlive(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, KeepAliveReceiver.class);
        intent.setAction(ACTION_KEEP_ALIVE);

        PendingIntent pendingIntent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingIntent = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
        } else {
            pendingIntent = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
            );
        }

        // 15-minute intervals for low battery impact but strong OS background retention
        long intervalMillis = 15 * 60 * 1000;
        long triggerTime = System.currentTimeMillis() + intervalMillis;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
    }
}
