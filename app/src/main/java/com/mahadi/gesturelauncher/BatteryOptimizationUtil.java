package com.mahadi.gesturelauncher;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class BatteryOptimizationUtil {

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
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + context.getPackageName()));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } catch (Exception e) {
                try {
                    Intent intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public static void showBatteryOptimizationDialog(Context context) {
        if (isIgnoringBatteryOptimizations(context)) {
            return;
        }

        new MaterialAlertDialogBuilder(context)
               .setTitle("Background Keep-Alive")
               .setMessage("Gesture Launcher requires exemption from Battery Optimizations to prevent the OS from sleeping/killing the gesture sensing engine over time (especially after hours of inactivity).")
               .setPositiveButton("Configure Exemption", (dialog, which) -> {
                   requestIgnoreBatteryOptimizations(context);
               })
               .setNegativeButton("Maybe Later", null)
               .show();
    }
}
