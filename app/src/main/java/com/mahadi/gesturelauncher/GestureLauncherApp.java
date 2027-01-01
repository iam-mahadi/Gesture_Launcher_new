package com.mahadi.gesturelauncher;

import android.app.Application;
import android.content.Context;
import android.os.Build;
import com.google.android.material.color.DynamicColors;
import org.lsposed.hiddenapibypass.HiddenApiBypass;

public class GestureLauncherApp extends Application {
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                HiddenApiBypass.addHiddenApiExemptions("");
            } catch (Throwable ignored) {
                // Safe fallback if runtime already exempts or restricts bypass
            }
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // Dynamic Material You Themes
        DynamicColors.applyToActivitiesIfAvailable(this);
    }
}
