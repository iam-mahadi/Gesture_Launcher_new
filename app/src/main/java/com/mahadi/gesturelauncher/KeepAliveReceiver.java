package com.mahadi.gesturelauncher;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;

public class KeepAliveReceiver extends BroadcastReceiver {

    private static final String TAG = "KeepAliveReceiver";
    private static final int REQUEST_CODE_KEEP_ALIVE = 1001;
    private static final long INTERVAL_MILLIS = 15L * 60L * 1000L;
    public static final String ACTION_KEEP_ALIVE = "com.mahadi.gesturelauncher.KEEP_ALIVE";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null || !ACTION_KEEP_ALIVE.equals(intent.getAction())) {
            Log.d(TAG, "Ignoring unexpected broadcast intent.");
            return;
        }

        if (!shouldKeepAlive(context)) {
            Log.d(TAG, "Master trigger or accessibility service disabled; canceling keep-alive alarm.");
            cancelKeepAlive(context);
            return;
        }

        Log.d(TAG, "Heartbeat alarm received.");

        if (NavbarAccessibilityService.isRunning) {
            Log.d(TAG, "Gesture Accessibility Service is running fine.");
        } else {
            Log.d(TAG, "Gesture Accessibility Service is not running. Sending config ping...");
            Intent configChanged = new Intent(PrefsKeys.ACTION_CONFIG_CHANGED);
            configChanged.setPackage(context.getPackageName());
            context.sendBroadcast(configChanged);
        }

        scheduleKeepAlive(context);
    }

    public static void scheduleKeepAlive(Context context) {
        if (context == null || !shouldKeepAlive(context)) {
            if (context != null) {
                cancelKeepAlive(context);
            }
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        PendingIntent pendingIntent = createPendingIntent(context);
        long triggerTime = SystemClock.elapsedRealtime() + INTERVAL_MILLIS;

        // Use non-wakeup ELAPSED_REALTIME to avoid waking the CPU during sleep
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME, triggerTime, pendingIntent);
        } else {
            alarmManager.set(AlarmManager.ELAPSED_REALTIME, triggerTime, pendingIntent);
        }
    }

    public static void cancelKeepAlive(Context context) {
        if (context == null) return;
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;
        alarmManager.cancel(createPendingIntent(context));
    }

    private static boolean shouldKeepAlive(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PrefsKeys.PREFS_NAME, Context.MODE_PRIVATE);
        boolean masterEnabled = prefs.getBoolean(PrefsKeys.KEY_MASTER_ENABLED, true);
        return masterEnabled && isAccessibilityServiceEnabled(context);
    }

    public static boolean isAccessibilityServiceEnabled(Context context) {
        if (context == null) return false;
        String expectedPackage = context.getPackageName();
        String expectedClass = NavbarAccessibilityService.class.getName();
        String settingValue = Settings.Secure.getString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );
        if (settingValue != null && !settingValue.isEmpty()) {
            String[] services = settingValue.split(":");
            for (String service : services) {
                ComponentName componentName = ComponentName.unflattenFromString(service.trim());
                if (componentName != null
                        && expectedPackage.equals(componentName.getPackageName())
                        && expectedClass.equals(componentName.getClassName())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static PendingIntent createPendingIntent(Context context) {
        Intent intent = new Intent(context, KeepAliveReceiver.class);
        intent.setAction(ACTION_KEEP_ALIVE);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(context, REQUEST_CODE_KEEP_ALIVE, intent, flags);
    }
}
