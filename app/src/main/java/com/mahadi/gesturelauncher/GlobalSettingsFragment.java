package com.mahadi.gesturelauncher;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;

import rikka.shizuku.Shizuku;

public class GlobalSettingsFragment extends Fragment {

    private static final String PREFS_NAME = "GestureLauncherPrefs";
    private static final int REQUEST_CODE_SHIZUKU = 2001;

    private SharedPreferences sharedPreferences;

    private MaterialSwitch switchThemeAuto;
    private MaterialSwitch switchThemeDark;

    private TextView tvAccessibilityStatus;
    private MaterialButton btnAccessibility;
    private TextView tvOverlayStatus;
    private MaterialButton btnOverlay;

    private TextView tvBatteryStatus;
    private MaterialButton btnBattery;

    private View rowShizukuFamily;
    private LinearLayout statusShizukuBadge;
    private View statusShizukuDot;
    private TextView statusShizukuText;

    private final Shizuku.OnRequestPermissionResultListener shizukuPermissionListener =
            (requestCode, grantResult) -> {
                if (requestCode == REQUEST_CODE_SHIZUKU && isAdded()) {
                    boolean granted = grantResult == PackageManager.PERMISSION_GRANTED;
                    requireActivity().runOnUiThread(() -> {
                        updateShizukuStatusUi(granted);
                        if (granted) {
                            Toast.makeText(
                                    requireContext(),
                                    "Permission Granted",
                                    Toast.LENGTH_SHORT
                            ).show();
                        } else {
                            Toast.makeText(
                                    requireContext(),
                                    "Shizuku permission denied",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
                }
            };

    private final Shizuku.OnBinderReceivedListener shizukuBinderReceivedListener = () -> {
        if (isAdded()) {
            requireActivity().runOnUiThread(this::refreshShizukuStatus);
        }
    };

    private final Shizuku.OnBinderDeadListener shizukuBinderDeadListener = () -> {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> updateShizukuStatusUi(false));
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_global_settings, container, false);

        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        switchThemeAuto = view.findViewById(R.id.switch_theme_auto);
        switchThemeDark = view.findViewById(R.id.switch_theme_dark);

        tvAccessibilityStatus = view.findViewById(R.id.status_accessibility);
        btnAccessibility = view.findViewById(R.id.btn_enable_accessibility);

        tvOverlayStatus = view.findViewById(R.id.status_overlay);
        btnOverlay = view.findViewById(R.id.btn_enable_overlay);

        tvBatteryStatus = view.findViewById(R.id.status_battery);
        btnBattery = view.findViewById(R.id.btn_disable_battery_optimization);

        rowShizukuFamily = view.findViewById(R.id.row_shizuku_family);
        statusShizukuBadge = view.findViewById(R.id.status_shizuku_badge);
        statusShizukuDot = view.findViewById(R.id.status_shizuku_dot);
        statusShizukuText = view.findViewById(R.id.status_shizuku_text);

        // Attach Shizuku binder and permission listeners so it does not stay stuck on not bound
        Shizuku.addRequestPermissionResultListener(shizukuPermissionListener);
        Shizuku.addBinderReceivedListenerSticky(shizukuBinderReceivedListener);
        Shizuku.addBinderDeadListener(shizukuBinderDeadListener);

        loadThemePreferences();
        setupThemeListeners();
        setupPermissionListeners();
        setupShizukuFamilyListener();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updatePermissionStatus();
        refreshShizukuStatus();
    }

    @Override
    public void onDestroyView() {
        Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener);
        Shizuku.removeBinderReceivedListener(shizukuBinderReceivedListener);
        Shizuku.removeBinderDeadListener(shizukuBinderDeadListener);
        super.onDestroyView();
    }

    private void setupShizukuFamilyListener() {
        if (rowShizukuFamily != null) {
            rowShizukuFamily.setOnClickListener(v -> {
                // Strictly NO package check beforehand:
                // Directly invoke Shizuku.requestPermission on click.
                try {
                    if (Shizuku.isPreV11()) {
                        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                            updateShizukuStatusUi(true);
                            Toast.makeText(requireContext(), "Permission Granted", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } else if (Shizuku.pingBinder()) {
                        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                            updateShizukuStatusUi(true);
                            Toast.makeText(requireContext(), "Permission Granted", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                } catch (Throwable ignored) {
                }

                try {
                    Shizuku.requestPermission(REQUEST_CODE_SHIZUKU);
                } catch (Throwable t) {
                    Toast.makeText(
                            requireContext(),
                            "Shizuku: " + (t.getMessage() != null ? t.getMessage() : "Unable to request permission"),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }
    }

    private void refreshShizukuStatus() {
        boolean granted = false;
        try {
            if (Shizuku.isPreV11()) {
                granted = Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
            } else if (Shizuku.pingBinder()) {
                granted = Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
            }
        } catch (Throwable ignored) {
        }
        updateShizukuStatusUi(granted);
    }

    private void updateShizukuStatusUi(boolean granted) {
        if (!isAdded() || statusShizukuText == null || statusShizukuDot == null || statusShizukuBadge == null) {
            return;
        }
        float density = getResources().getDisplayMetrics().density;

        GradientDrawable dotDrawable = new GradientDrawable();
        dotDrawable.setShape(GradientDrawable.OVAL);

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(999f * density);

        if (granted) {
            int green = 0xFF10B981;
            int greenTintBg = 0x1F10B981;
            dotDrawable.setColor(green);
            badgeBg.setColor(greenTintBg);
            badgeBg.setStroke(Math.max(1, Math.round(1f * density)), 0x5510B981);

            statusShizukuText.setText(R.string.shizuku_permission_granted);
            statusShizukuText.setTextColor(green);
        } else {
            int muted = resolveThemeColor(com.google.android.material.R.attr.colorOnSurfaceVariant);
            int outline = resolveThemeColor(com.google.android.material.R.attr.colorOutlineVariant);
            dotDrawable.setColor(muted);
            badgeBg.setColor(0x00000000);
            badgeBg.setStroke(Math.max(1, Math.round(0.8f * density)), outline);

            statusShizukuText.setText(R.string.shizuku_permission_not_granted);
            statusShizukuText.setTextColor(muted);
        }

        statusShizukuDot.setBackground(dotDrawable);
        statusShizukuBadge.setBackground(badgeBg);
    }

    private int resolveThemeColor(int attrResId) {
        TypedValue tv = new TypedValue();
        if (requireContext().getTheme().resolveAttribute(attrResId, tv, true)) {
            return tv.data;
        }
        return 0xFF64748B;
    }

    private void loadThemePreferences() {
        boolean autoMode = sharedPreferences.getBoolean("theme_auto", false);
        boolean darkTheme = sharedPreferences.getBoolean("dark_theme", true);

        if (switchThemeAuto != null) {
            switchThemeAuto.setChecked(autoMode);
        }
        if (switchThemeDark != null) {
            switchThemeDark.setChecked(darkTheme);
            switchThemeDark.setEnabled(!autoMode);
        }

        updateAppNightMode(autoMode, darkTheme);
    }

    private void setupThemeListeners() {
        if (switchThemeAuto != null) {
            switchThemeAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
                sharedPreferences.edit().putBoolean("theme_auto", isChecked).apply();
                if (switchThemeDark != null) {
                    switchThemeDark.setEnabled(!isChecked);
                }
                boolean currentDark = sharedPreferences.getBoolean("dark_theme", true);
                updateAppNightMode(isChecked, currentDark);
            });
        }

        if (switchThemeDark != null) {
            switchThemeDark.setOnCheckedChangeListener((buttonView, isChecked) -> {
                sharedPreferences.edit().putBoolean("dark_theme", isChecked).apply();
                updateAppNightMode(false, isChecked);
            });
        }
    }

    private void setupPermissionListeners() {
        if (btnAccessibility != null) {
            btnAccessibility.setOnClickListener(v -> {
                Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                startActivity(intent);
            });
        }

        if (btnOverlay != null) {
            btnOverlay.setOnClickListener(v -> {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + requireContext().getPackageName()));
                    startActivity(intent);
                } else {
                    Toast.makeText(requireContext(), "Overlay permission allowed already", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnBattery != null) {
            btnBattery.setOnClickListener(v -> {
                BatteryOptimizationUtil.requestIgnoreBatteryOptimizations(requireContext());
            });
        }
    }

    private void updatePermissionStatus() {
        if (tvAccessibilityStatus != null && btnAccessibility != null) {
            boolean active = isAccessibilityServiceEnabled();
            if (active) {
                tvAccessibilityStatus.setText("Enabled");
                tvAccessibilityStatus.setTextColor(0xFF10B981);
                btnAccessibility.setEnabled(false);
                btnAccessibility.setText("Active");
            } else {
                tvAccessibilityStatus.setText("Disabled");
                tvAccessibilityStatus.setTextColor(0xFFEF4444);
                btnAccessibility.setEnabled(true);
                btnAccessibility.setText("Enable Accessibility Service");
            }
        }

        if (tvOverlayStatus != null && btnOverlay != null) {
            boolean active = isOverlayPermissionEnabled();
            if (active) {
                tvOverlayStatus.setText("Enabled");
                tvOverlayStatus.setTextColor(0xFF10B981);
                btnOverlay.setEnabled(false);
                btnOverlay.setText("Permission Allowed");
            } else {
                tvOverlayStatus.setText("Disabled");
                tvOverlayStatus.setTextColor(0xFFEF4444);
                btnOverlay.setEnabled(true);
                btnOverlay.setText("Allow Overlay Permission");
            }
        }

        if (tvBatteryStatus != null && btnBattery != null) {
            boolean active = BatteryOptimizationUtil.isIgnoringBatteryOptimizations(requireContext());
            if (active) {
                tvBatteryStatus.setText("Exempted");
                tvBatteryStatus.setTextColor(0xFF10B981);
                btnBattery.setEnabled(false);
                btnBattery.setText("Optimization Disabled");
            } else {
                tvBatteryStatus.setText("Optimized");
                tvBatteryStatus.setTextColor(0xFFEF4444);
                btnBattery.setEnabled(true);
                btnBattery.setText("Request Battery Exemption");
            }
        }
    }

    private boolean isAccessibilityServiceEnabled() {
        String expectedComponentName = requireContext().getPackageName() + "/" + NavbarAccessibilityService.class.getName();
        String settingValue = Settings.Secure.getString(
                requireContext().getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );
        if (settingValue != null) {
            String[] services = settingValue.split(":");
            for (String service : services) {
                if (service.equalsIgnoreCase(expectedComponentName) || service.contains(NavbarAccessibilityService.class.getSimpleName())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isOverlayPermissionEnabled() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(requireContext());
        }
        return true;
    }

    private void updateAppNightMode(boolean autoMode, boolean darkTheme) {
        if (autoMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        } else {
            if (darkTheme) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        }
    }
}
