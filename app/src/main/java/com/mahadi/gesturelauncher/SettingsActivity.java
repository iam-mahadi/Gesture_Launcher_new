package com.mahadi.gesturelauncher;

import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        boolean isLightTheme = !isNightModeActive();
        SystemBarStyle barStyle = isLightTheme
                ? SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                : SystemBarStyle.dark(Color.TRANSPARENT);
        EdgeToEdge.enable(this, barStyle, barStyle);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        updateSystemBarAppearance(isLightTheme);

        View rootLayout = findViewById(R.id.settings_root_layout);
        View settingsHeader = findViewById(R.id.settings_header);
        View fragmentContainer = findViewById(R.id.settings_fragment_container);

        if (rootLayout != null) {
            final int headerInitLeft = settingsHeader != null ? settingsHeader.getPaddingLeft() : 0;
            final int headerInitTop = settingsHeader != null ? settingsHeader.getPaddingTop() : 0;
            final int headerInitRight = settingsHeader != null ? settingsHeader.getPaddingRight() : 0;
            final int headerInitBottom = settingsHeader != null ? settingsHeader.getPaddingBottom() : 0;

            ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
                Insets bars = insets.getInsets(
                        WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                );

                if (settingsHeader != null) {
                    settingsHeader.setPadding(
                            headerInitLeft + bars.left,
                            headerInitTop + bars.top,
                            headerInitRight + bars.right,
                            headerInitBottom
                    );
                }

                // Forward only unconsumed side/bottom insets to the scrollable fragment container
                if (fragmentContainer != null) {
                    return new WindowInsetsCompat.Builder(insets)
                            .setInsets(
                                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout(),
                                    Insets.of(bars.left, 0, bars.right, bars.bottom)
                            )
                            .build();
                }
                return WindowInsetsCompat.CONSUMED;
            });
            ViewCompat.requestApplyInsets(rootLayout);
        }

        View btnBack = findViewById(R.id.btn_settings_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.settings_fragment_container, new GlobalSettingsFragment())
                    .commit();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSystemBarAppearance(!isNightModeActive());
    }

    private boolean isNightModeActive() {
        int uiMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private void updateSystemBarAppearance(boolean isLight) {
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(isLight);
        controller.setAppearanceLightNavigationBars(isLight);
    }
}
