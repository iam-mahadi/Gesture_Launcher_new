package com.mahadi.gesturelauncher;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.color.DynamicColors;
import org.lsposed.hiddenapibypass.HiddenApiBypass;

public class GestureLauncherApp extends Application {
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                HiddenApiBypass.addHiddenApiExemptions(
                        "Landroid/os/ServiceManager;",
                        "Lcom/android/internal/app/"
                );
            } catch (Throwable ignored) {
                // Safe fallback if runtime already exempts or restricts bypass
            }
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        applySavedNightMode();
        // Dynamic Material You Themes
        DynamicColors.applyToActivitiesIfAvailable(this);
    }

    private void applySavedNightMode() {
        SharedPreferences prefs = getSharedPreferences(PrefsKeys.PREFS_NAME, Context.MODE_PRIVATE);
        boolean autoMode = prefs.getBoolean(PrefsKeys.KEY_THEME_AUTO, false);
        int targetMode;
        if (autoMode) {
            targetMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        } else {
            boolean darkTheme = prefs.getBoolean(PrefsKeys.KEY_DARK_THEME, true);
            targetMode = darkTheme ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
        }
        if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
            AppCompatDelegate.setDefaultNightMode(targetMode);
        }
    }
}
