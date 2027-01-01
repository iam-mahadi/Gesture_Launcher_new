package com.mahadi.gesturelauncher;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class BatteryOptimizationUtil {

    private static final String TAG = "BatteryOptimizationUtil";

    public static boolean isIgnoringBatteryOptimizations(Context context) {
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        if (pm == null) return true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return pm.isIgnoringBatteryOptimizations(context.getPackageName());
        }
        return true;
    }

    public static void requestIgnoreBatteryOptimizations(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                Intent intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } catch (ActivityNotFoundException | SecurityException e) {
                Log.w(TAG, "Battery optimization settings screen unavailable", e);
                Toast.makeText(context, R.string.toast_unable_to_open_settings, Toast.LENGTH_SHORT).show();
            }
        }
    }

    public static void showBatteryOptimizationDialog(Context context) {
        if (!(context instanceof Activity)) {
            Log.w(TAG, "Skipping battery optimization dialog: context is not an Activity");
            return;
        }
        Activity activity = (Activity) context;
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (isIgnoringBatteryOptimizations(activity)) {
            return;
        }

        SharedPreferences prefs = activity.getSharedPreferences(PrefsKeys.PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(PrefsKeys.KEY_BATTERY_PROMPT_SHOWN, false)) {
            return;
        }
        prefs.edit().putBoolean(PrefsKeys.KEY_BATTERY_PROMPT_SHOWN, true).apply();

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.battery_dialog_title)
                .setMessage(R.string.battery_dialog_message)
                .setPositiveButton(R.string.battery_dialog_positive, (dialog, which) ->
                        requestIgnoreBatteryOptimizations(activity))
                .setNegativeButton(R.string.battery_dialog_negative, null)
                .show();
    }
}
