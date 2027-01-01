package com.mahadi.gesturelauncher;

import android.content.ActivityNotFoundException;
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
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

import rikka.shizuku.Shizuku;

public class GlobalSettingsFragment extends Fragment {

    private static final String PREFS_NAME = PrefsKeys.PREFS_NAME;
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
                if (requestCode == REQUEST_CODE_SHIZUKU) {
                    FragmentActivity act = getActivity();
                    if (act != null && isAdded()) {
                        boolean granted = grantResult == PackageManager.PERMISSION_GRANTED;
                        act.runOnUiThread(() -> {
                            if (!isAdded()) return;
                            updateShizukuStatusUi(granted);
                            Toast.makeText(
                                    act,
                                    granted ? R.string.shizuku_permission_granted : R.string.shizuku_permission_denied,
                                    Toast.LENGTH_SHORT
                            ).show();
                        });
                    }
                }
            };

    private final Shizuku.OnBinderReceivedListener shizukuBinderReceivedListener = () -> {
        FragmentActivity act = getActivity();
        if (act != null && isAdded()) {
            act.runOnUiThread(() -> {
                if (isAdded()) {
                    refreshShizukuStatus();
                }
            });
        }
    };

    private final Shizuku.OnBinderDeadListener shizukuBinderDeadListener = () -> {
        FragmentActivity act = getActivity();
        if (act != null && isAdded()) {
            act.runOnUiThread(() -> {
                if (isAdded()) {
                    updateShizukuStatusUi(false);
                }
            });
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_global_settings, container, false);

        View scrollView = view.findViewById(R.id.global_settings_scroll_view);
        if (scrollView != null) {
            final int initLeft = scrollView.getPaddingLeft();
            final int initTop = scrollView.getPaddingTop();
            final int initRight = scrollView.getPaddingRight();
            final int initBottom = scrollView.getPaddingBottom();

            ViewCompat.setOnApplyWindowInsetsListener(scrollView, (v, insets) -> {
                Insets bars = insets.getInsets(
                        WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                );
                v.setPadding(
                        initLeft + bars.left,
                        initTop,
                        initRight + bars.right,
                        initBottom + bars.bottom
                );
                return WindowInsetsCompat.CONSUMED;
            });
            ViewCompat.requestApplyInsets(scrollView);
        }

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
                    if (!ShizukuRunnerManager.isShizukuAvailable()) {
                        updateShizukuStatusUi(false);
                        Toast.makeText(
                                requireContext(),
                                R.string.toast_runner_service_not_running,
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }
                    if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                        updateShizukuStatusUi(true);
                        Toast.makeText(requireContext(), R.string.shizuku_permission_granted, Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (Throwable t) {
                    updateShizukuStatusUi(false);
                    Toast.makeText(
                            requireContext(),
                            R.string.toast_runner_service_not_running,
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                try {
                    Shizuku.requestPermission(REQUEST_CODE_SHIZUKU);
                } catch (Throwable t) {
                    String err = t.getMessage() != null ? t.getMessage() : getString(R.string.shizuku_unable_to_request);
                    Toast.makeText(
                            requireContext(),
                            getString(R.string.toast_shizuku_error_format, err),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }
    }

    private void refreshShizukuStatus() {
        boolean granted = false;
        try {
            if (ShizukuRunnerManager.isShizukuAvailable()) {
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
            int activeColor = ContextCompat.getColor(requireContext(), R.color.status_active);
            int activeBg = ContextCompat.getColor(requireContext(), R.color.status_active_bg);
            int activeStroke = ContextCompat.getColor(requireContext(), R.color.status_active_stroke);
            dotDrawable.setColor(activeColor);
            badgeBg.setColor(activeBg);
            badgeBg.setStroke(Math.max(1, Math.round(1f * density)), activeStroke);

            statusShizukuText.setText(R.string.shizuku_permission_granted);
            statusShizukuText.setTextColor(activeColor);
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
        boolean autoMode = sharedPreferences.getBoolean(PrefsKeys.KEY_THEME_AUTO, false);
        boolean darkTheme = sharedPreferences.getBoolean(PrefsKeys.KEY_DARK_THEME, true);

        if (switchThemeAuto != null) {
            switchThemeAuto.setChecked(autoMode);
        }
        if (switchThemeDark != null) {
            switchThemeDark.setChecked(darkTheme);
            switchThemeDark.setEnabled(!autoMode);
        }
    }

    private void setupThemeListeners() {
        if (switchThemeAuto != null) {
            switchThemeAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
                sharedPreferences.edit().putBoolean(PrefsKeys.KEY_THEME_AUTO, isChecked).apply();
                if (switchThemeDark != null) {
                    switchThemeDark.setEnabled(!isChecked);
                }
                boolean currentDark = sharedPreferences.getBoolean(PrefsKeys.KEY_DARK_THEME, true);
                updateAppNightMode(isChecked, currentDark);
            });
        }

        if (switchThemeDark != null) {
            switchThemeDark.setOnCheckedChangeListener((buttonView, isChecked) -> {
                sharedPreferences.edit().putBoolean(PrefsKeys.KEY_DARK_THEME, isChecked).apply();
                updateAppNightMode(false, isChecked);
            });
        }
    }

    private void setupPermissionListeners() {
        if (btnAccessibility != null) {
            btnAccessibility.setOnClickListener(v -> showAccessibilityDisclosureDialog());
        }

        if (btnOverlay != null) {
            btnOverlay.setOnClickListener(v -> {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + requireContext().getPackageName()));
                    safeStartActivity(intent);
                } else {
                    Toast.makeText(requireContext(), R.string.toast_overlay_already_allowed, Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnBattery != null) {
            btnBattery.setOnClickListener(v -> {
                Context ctx = requireContext();
                if (BatteryOptimizationUtil.isIgnoringBatteryOptimizations(ctx)) {
                    safeStartActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                } else {
                    BatteryOptimizationUtil.requestIgnoreBatteryOptimizations(ctx);
                }
            });
        }
    }

    private void showAccessibilityDisclosureDialog() {
        Context ctx = getContext();
        if (ctx == null || !isAdded()) return;
        new MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.accessibility_disclosure_title)
                .setMessage(R.string.accessibility_disclosure_message)
                .setPositiveButton(R.string.accessibility_disclosure_agree, (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                    safeStartActivity(intent);
                })
                .setNegativeButton(R.string.accessibility_disclosure_decline, null)
                .show();
    }

    private void safeStartActivity(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            if (isAdded()) {
                Toast.makeText(requireContext(), R.string.toast_unable_to_open_settings, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updatePermissionStatus() {
        int activeColor = ContextCompat.getColor(requireContext(), R.color.status_active);
        int inactiveColor = ContextCompat.getColor(requireContext(), R.color.status_inactive);

        if (tvAccessibilityStatus != null && btnAccessibility != null) {
            boolean active = isAccessibilityServiceEnabled();
            if (active) {
                tvAccessibilityStatus.setText(R.string.status_enabled);
                tvAccessibilityStatus.setTextColor(activeColor);
                btnAccessibility.setEnabled(true);
                btnAccessibility.setText(R.string.perm_manage_btn);
            } else {
                tvAccessibilityStatus.setText(R.string.status_disabled);
                tvAccessibilityStatus.setTextColor(inactiveColor);
                btnAccessibility.setEnabled(true);
                btnAccessibility.setText(R.string.perm_accessibility_enable_btn);
            }
        }

        if (tvOverlayStatus != null && btnOverlay != null) {
            boolean active = isOverlayPermissionEnabled();
            if (active) {
                tvOverlayStatus.setText(R.string.status_enabled);
                tvOverlayStatus.setTextColor(activeColor);
                btnOverlay.setEnabled(true);
                btnOverlay.setText(R.string.perm_manage_btn);
            } else {
                tvOverlayStatus.setText(R.string.status_disabled);
                tvOverlayStatus.setTextColor(inactiveColor);
                btnOverlay.setEnabled(true);
                btnOverlay.setText(R.string.perm_overlay_allow_btn);
            }
        }

        if (tvBatteryStatus != null && btnBattery != null) {
            boolean active = BatteryOptimizationUtil.isIgnoringBatteryOptimizations(requireContext());
            if (active) {
                tvBatteryStatus.setText(R.string.status_exempted);
                tvBatteryStatus.setTextColor(activeColor);
                btnBattery.setEnabled(true);
                btnBattery.setText(R.string.perm_manage_btn);
            } else {
                tvBatteryStatus.setText(R.string.status_optimized);
                tvBatteryStatus.setTextColor(inactiveColor);
                btnBattery.setEnabled(true);
                btnBattery.setText(R.string.perm_battery_request_btn);
            }
        }
    }

    private boolean isAccessibilityServiceEnabled() {
        return KeepAliveReceiver.isAccessibilityServiceEnabled(getContext());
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
