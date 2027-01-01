package com.mahadi.gesturelauncher;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

public abstract class HorizontalBarBaseFragment extends Fragment {

    private static final long DEBOUNCE_SAVE_MS = 200L;

    private SharedPreferences sharedPreferences;
    private final Handler saveHandler = new Handler(Looper.getMainLooper());
    private final Runnable pendingGeometrySave = this::saveGeometryAndNotify;
    private final Runnable pendingTimingSave = this::saveTimingAndNotify;

    private MaterialSwitch switchEnabled;
    private Slider sbThresholdHeight;
    private Slider sbThresholdLeft;
    private Slider sbThresholdRight;
    private TextView tvThresholdHeightLabel;
    private TextView tvThresholdLeftLabel;
    private TextView tvThresholdRightLabel;

    private AutoCompleteTextView spinSingleTap;
    private AutoCompleteTextView spinDoubleTap;
    private AutoCompleteTextView spinLongPress;
    private AutoCompleteTextView spinSwipeLeft;
    private AutoCompleteTextView spinSwipeRight;

    private LinearLayout layoutSingleTapApp;
    private LinearLayout layoutDoubleTapApp;
    private LinearLayout layoutLongPressApp;
    private TextView tvSingleTapApp;
    private TextView tvDoubleTapApp;
    private TextView tvLongPressApp;

    private LinearLayout layoutSingleTapRunner;
    private LinearLayout layoutDoubleTapRunner;
    private LinearLayout layoutLongPressRunner;
    private LinearLayout layoutSwipeLeftRunner;
    private LinearLayout layoutSwipeRightRunner;
    private TextView tvSingleTapRunnerCmd;
    private TextView tvDoubleTapRunnerCmd;
    private TextView tvLongPressRunnerCmd;
    private TextView tvSwipeLeftRunnerCmd;
    private TextView tvSwipeRightRunnerCmd;

    private TextView tvDelaySingleTapLabel;
    private TextView tvDelayDoubleTapWindowLabel;
    private TextView tvDelayLongPressLabel;
    private Slider sbDelaySingleTap;
    private Slider sbDelayDoubleTapWindow;
    private Slider sbDelayLongPress;

    private String[] actionsDisplay;

    protected abstract String getZoneId();
    @StringRes protected abstract int getZoneDisplayNameRes();
    @StringRes protected abstract int getInterceptionTitleRes();
    @StringRes protected abstract int getRoutingTitleRes();
    @StringRes protected abstract int getTimingTitleRes();
    @StringRes protected abstract int getSwitchContentDescriptionRes();

    protected abstract String getKeyEnabled();
    protected abstract String getKeyThresholdHeight();
    protected abstract String getKeyThresholdLeft();
    protected abstract String getKeyThresholdRight();
    protected abstract String getKeyDelaySingleTap();
    protected abstract String getKeyDelayDoubleTapWindow();
    protected abstract String getKeyDelayLongPress();

    protected abstract String getKeyActionSingleTap();
    protected abstract String getKeyActionDoubleTap();
    protected abstract String getKeyActionLongPress();
    protected abstract String getKeyActionSwipeLeft();
    protected abstract String getKeyActionSwipeRight();

    protected abstract String getDefaultActionSingleTap();
    protected abstract String getDefaultActionDoubleTap();
    protected abstract String getDefaultActionLongPress();
    protected abstract String getDefaultActionSwipeLeft();
    protected abstract String getDefaultActionSwipeRight();

    protected abstract String getKeyPackageSingleTap();
    protected abstract String getKeyPackageDoubleTap();
    protected abstract String getKeyPackageLongPress();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_horizontal_bar, container, false);

        sharedPreferences = requireContext().getSharedPreferences(PrefsKeys.PREFS_NAME, Context.MODE_PRIVATE);
        actionsDisplay = GestureActions.getDisplayNames(requireContext());

        TextView tvInterceptionTitle = view.findViewById(R.id.tv_horizontal_interception_title);
        if (tvInterceptionTitle != null) tvInterceptionTitle.setText(getInterceptionTitleRes());
        TextView tvRoutingTitle = view.findViewById(R.id.tv_horizontal_routing_title);
        if (tvRoutingTitle != null) tvRoutingTitle.setText(getRoutingTitleRes());
        TextView tvTimingTitle = view.findViewById(R.id.tv_horizontal_timing_title);
        if (tvTimingTitle != null) tvTimingTitle.setText(getTimingTitleRes());

        switchEnabled = view.findViewById(R.id.switch_horizontal_enabled);
        if (switchEnabled != null) {
            switchEnabled.setContentDescription(getString(getSwitchContentDescriptionRes()));
        }
        sbThresholdHeight = view.findViewById(R.id.sb_horizontal_threshold_height);
        sbThresholdLeft = view.findViewById(R.id.sb_horizontal_threshold_left);
        sbThresholdRight = view.findViewById(R.id.sb_horizontal_threshold_right);
        tvThresholdHeightLabel = view.findViewById(R.id.tv_horizontal_threshold_height_label);
        tvThresholdLeftLabel = view.findViewById(R.id.tv_horizontal_threshold_left_label);
        tvThresholdRightLabel = view.findViewById(R.id.tv_horizontal_threshold_right_label);

        spinSingleTap = view.findViewById(R.id.spin_horizontal_single_tap);
        spinDoubleTap = view.findViewById(R.id.spin_horizontal_double_tap);
        spinLongPress = view.findViewById(R.id.spin_horizontal_long_press);
        spinSwipeLeft = view.findViewById(R.id.spin_horizontal_swipe_left);
        spinSwipeRight = view.findViewById(R.id.spin_horizontal_swipe_right);

        layoutSingleTapApp = view.findViewById(R.id.layout_horizontal_single_tap_app);
        layoutDoubleTapApp = view.findViewById(R.id.layout_horizontal_double_tap_app);
        layoutLongPressApp = view.findViewById(R.id.layout_horizontal_long_press_app);
        tvSingleTapApp = view.findViewById(R.id.tv_horizontal_single_tap_app);
        tvDoubleTapApp = view.findViewById(R.id.tv_horizontal_double_tap_app);
        tvLongPressApp = view.findViewById(R.id.tv_horizontal_long_press_app);

        Button btnSelectSingleTap = view.findViewById(R.id.btn_select_horizontal_single_tap);
        Button btnSelectDoubleTap = view.findViewById(R.id.btn_select_horizontal_double_tap);
        Button btnSelectLongPress = view.findViewById(R.id.btn_select_horizontal_long_press);

        layoutSingleTapRunner = view.findViewById(R.id.layout_horizontal_single_tap_runner);
        layoutDoubleTapRunner = view.findViewById(R.id.layout_horizontal_double_tap_runner);
        layoutLongPressRunner = view.findViewById(R.id.layout_horizontal_long_press_runner);
        layoutSwipeLeftRunner = view.findViewById(R.id.layout_horizontal_swipe_left_runner);
        layoutSwipeRightRunner = view.findViewById(R.id.layout_horizontal_swipe_right_runner);

        tvSingleTapRunnerCmd = view.findViewById(R.id.tv_horizontal_single_tap_runner_cmd);
        tvDoubleTapRunnerCmd = view.findViewById(R.id.tv_horizontal_double_tap_runner_cmd);
        tvLongPressRunnerCmd = view.findViewById(R.id.tv_horizontal_long_press_runner_cmd);
        tvSwipeLeftRunnerCmd = view.findViewById(R.id.tv_horizontal_swipe_left_runner_cmd);
        tvSwipeRightRunnerCmd = view.findViewById(R.id.tv_horizontal_swipe_right_runner_cmd);

        Button btnEditSingleTapRunner = view.findViewById(R.id.btn_edit_horizontal_single_tap_runner);
        Button btnEditDoubleTapRunner = view.findViewById(R.id.btn_edit_horizontal_double_tap_runner);
        Button btnEditLongPressRunner = view.findViewById(R.id.btn_edit_horizontal_long_press_runner);
        Button btnEditSwipeLeftRunner = view.findViewById(R.id.btn_edit_horizontal_swipe_left_runner);
        Button btnEditSwipeRightRunner = view.findViewById(R.id.btn_edit_horizontal_swipe_right_runner);

        tvDelaySingleTapLabel = view.findViewById(R.id.tv_horizontal_delay_single_tap_label);
        tvDelayDoubleTapWindowLabel = view.findViewById(R.id.tv_horizontal_delay_double_tap_window_label);
        tvDelayLongPressLabel = view.findViewById(R.id.tv_horizontal_delay_long_press_label);

        sbDelaySingleTap = view.findViewById(R.id.sb_horizontal_delay_single_tap);
        sbDelayDoubleTapWindow = view.findViewById(R.id.sb_horizontal_delay_double_tap_window);
        sbDelayLongPress = view.findViewById(R.id.sb_horizontal_delay_long_press);

        setupSpinners();
        loadSettings();
        setupListeners();

        btnSelectSingleTap.setOnClickListener(v -> openAppPickerDialog(getKeyPackageSingleTap()));
        btnSelectDoubleTap.setOnClickListener(v -> openAppPickerDialog(getKeyPackageDoubleTap()));
        btnSelectLongPress.setOnClickListener(v -> openAppPickerDialog(getKeyPackageLongPress()));

        btnEditSingleTapRunner.setOnClickListener(v -> openRunnerDialog("single_tap", getString(R.string.gesture_single_tap)));
        btnEditDoubleTapRunner.setOnClickListener(v -> openRunnerDialog("double_tap", getString(R.string.gesture_double_tap)));
        btnEditLongPressRunner.setOnClickListener(v -> openRunnerDialog("long_press", getString(R.string.gesture_long_press)));
        btnEditSwipeLeftRunner.setOnClickListener(v -> openRunnerDialog("swipe_left", getString(R.string.gesture_swipe_left)));
        btnEditSwipeRightRunner.setOnClickListener(v -> openRunnerDialog("swipe_right", getString(R.string.gesture_swipe_right)));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (spinSingleTap != null && sharedPreferences != null) {
            setupSpinners();
            applyAllSpinnerSelections();
        }
    }

    private void setupSpinners() {
        Context ctx = getContext();
        if (ctx == null) return;
        actionsDisplay = GestureActions.getDisplayNames(ctx);
        ArrayAdapter<String> spinnerAdapter = GestureActions.createDropdownAdapter(ctx);

        spinSingleTap.setAdapter(spinnerAdapter);
        spinDoubleTap.setAdapter(spinnerAdapter);
        spinLongPress.setAdapter(spinnerAdapter);
        spinSwipeLeft.setAdapter(spinnerAdapter);
        spinSwipeRight.setAdapter(spinnerAdapter);
    }

    private void applyAllSpinnerSelections() {
        setSpinnerSelection(spinSingleTap, sharedPreferences.getString(getKeyActionSingleTap(), getDefaultActionSingleTap()), layoutSingleTapApp, layoutSingleTapRunner);
        setSpinnerSelection(spinDoubleTap, sharedPreferences.getString(getKeyActionDoubleTap(), getDefaultActionDoubleTap()), layoutDoubleTapApp, layoutDoubleTapRunner);
        setSpinnerSelection(spinLongPress, sharedPreferences.getString(getKeyActionLongPress(), getDefaultActionLongPress()), layoutLongPressApp, layoutLongPressRunner);
        setSpinnerSelection(spinSwipeLeft, sharedPreferences.getString(getKeyActionSwipeLeft(), getDefaultActionSwipeLeft()), null, layoutSwipeLeftRunner);
        setSpinnerSelection(spinSwipeRight, sharedPreferences.getString(getKeyActionSwipeRight(), getDefaultActionSwipeRight()), null, layoutSwipeRightRunner);
    }

    private void loadSettings() {
        switchEnabled.setChecked(sharedPreferences.getBoolean(getKeyEnabled(), true));
        applyAllSpinnerSelections();

        sbThresholdHeight.setValue(SliderUtils.clampFloat(sharedPreferences.getInt(getKeyThresholdHeight(), 20), 1f, 50f));
        sbThresholdLeft.setValue(SliderUtils.clampFloat(sharedPreferences.getInt(getKeyThresholdLeft(), 0), 0f, 49f));
        sbThresholdRight.setValue(SliderUtils.clampFloat(sharedPreferences.getInt(getKeyThresholdRight(), 0), 0f, 49f));

        int delaySingleTapValue = sharedPreferences.getInt(getKeyDelaySingleTap(), 250);
        int delayDoubleTapWindowValue = sharedPreferences.getInt(getKeyDelayDoubleTapWindow(), 300);
        int delayLongPressValue = sharedPreferences.getInt(getKeyDelayLongPress(), 500);

        sbDelaySingleTap.setValue((float) SliderUtils.delayMsToProgress(delaySingleTapValue, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS));
        sbDelayDoubleTapWindow.setValue((float) SliderUtils.delayMsToProgress(delayDoubleTapWindowValue, SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS));
        sbDelayLongPress.setValue((float) SliderUtils.delayMsToProgress(delayLongPressValue, SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS));

        tvDelaySingleTapLabel.setText(getString(R.string.format_delay_ms, delaySingleTapValue));
        tvDelayDoubleTapWindowLabel.setText(getString(R.string.format_delay_ms, delayDoubleTapWindowValue));
        tvDelayLongPressLabel.setText(getString(R.string.format_delay_ms, delayLongPressValue));

        updateAllAppLabels();
        updateAllRunnerLabels();
        updateLabelTexts();
    }

    private void setSpinnerSelection(AutoCompleteTextView view, String value, LinearLayout appLayout, LinearLayout runnerLayout) {
        int index = GestureActions.indexOf(value);
        view.setText(actionsDisplay[index], false);
        if (appLayout != null) {
            appLayout.setVisibility("launch_app".equals(value) ? View.VISIBLE : View.GONE);
        }
        if (runnerLayout != null) {
            runnerLayout.setVisibility(ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER.equals(value) ? View.VISIBLE : View.GONE);
        }
    }

    private void setupListeners() {
        switchEnabled.setOnCheckedChangeListener((btn, isChecked) -> {
            sharedPreferences.edit().putBoolean(getKeyEnabled(), isChecked).apply();
            notifyConfigChanged();
        });

        Slider.OnSliderTouchListener geometryTouchListener = new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {}

            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                saveHandler.removeCallbacks(pendingGeometrySave);
                saveGeometryAndNotify();
            }
        };

        sbThresholdHeight.addOnSliderTouchListener(geometryTouchListener);
        sbThresholdLeft.addOnSliderTouchListener(geometryTouchListener);
        sbThresholdRight.addOnSliderTouchListener(geometryTouchListener);

        Slider.OnChangeListener geometryChangeListener = (slider, value, fromUser) -> {
            updateLabelTexts();
            triggerPreviewUpdateInActivity();
            if (fromUser) {
                scheduleGeometrySave();
            }
        };
        sbThresholdHeight.addOnChangeListener(geometryChangeListener);
        sbThresholdLeft.addOnChangeListener(geometryChangeListener);
        sbThresholdRight.addOnChangeListener(geometryChangeListener);

        bindSpinnerListener(spinSingleTap, getKeyActionSingleTap(), layoutSingleTapApp, layoutSingleTapRunner, "single_tap", getString(R.string.gesture_single_tap));
        bindSpinnerListener(spinDoubleTap, getKeyActionDoubleTap(), layoutDoubleTapApp, layoutDoubleTapRunner, "double_tap", getString(R.string.gesture_double_tap));
        bindSpinnerListener(spinLongPress, getKeyActionLongPress(), layoutLongPressApp, layoutLongPressRunner, "long_press", getString(R.string.gesture_long_press));
        bindSpinnerListener(spinSwipeLeft, getKeyActionSwipeLeft(), null, layoutSwipeLeftRunner, "swipe_left", getString(R.string.gesture_swipe_left));
        bindSpinnerListener(spinSwipeRight, getKeyActionSwipeRight(), null, layoutSwipeRightRunner, "swipe_right", getString(R.string.gesture_swipe_right));

        Slider.OnSliderTouchListener timingTouchListener = new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {}

            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                saveHandler.removeCallbacks(pendingTimingSave);
                saveTimingAndNotify();
            }
        };

        sbDelaySingleTap.addOnChangeListener((slider, value, fromUser) -> {
            int ms = SliderUtils.progressToDelayMs((int) value, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS);
            tvDelaySingleTapLabel.setText(getString(R.string.format_delay_ms, ms));
            if (fromUser) scheduleTimingSave();
        });
        sbDelaySingleTap.addOnSliderTouchListener(timingTouchListener);

        sbDelayDoubleTapWindow.addOnChangeListener((slider, value, fromUser) -> {
            int ms = SliderUtils.progressToDelayMs((int) value, SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS);
            tvDelayDoubleTapWindowLabel.setText(getString(R.string.format_delay_ms, ms));
            if (fromUser) scheduleTimingSave();
        });
        sbDelayDoubleTapWindow.addOnSliderTouchListener(timingTouchListener);

        sbDelayLongPress.addOnChangeListener((slider, value, fromUser) -> {
            int ms = SliderUtils.progressToDelayMs((int) value, SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS);
            tvDelayLongPressLabel.setText(getString(R.string.format_delay_ms, ms));
            if (fromUser) scheduleTimingSave();
        });
        sbDelayLongPress.addOnSliderTouchListener(timingTouchListener);
    }

    @Override
    public void onDestroyView() {
        saveHandler.removeCallbacks(pendingGeometrySave);
        saveHandler.removeCallbacks(pendingTimingSave);
        super.onDestroyView();
    }

    private void scheduleGeometrySave() {
        saveHandler.removeCallbacks(pendingGeometrySave);
        saveHandler.postDelayed(pendingGeometrySave, DEBOUNCE_SAVE_MS);
    }

    private void scheduleTimingSave() {
        saveHandler.removeCallbacks(pendingTimingSave);
        saveHandler.postDelayed(pendingTimingSave, DEBOUNCE_SAVE_MS);
    }

    private void saveGeometryAndNotify() {
        if (!isAdded() || sharedPreferences == null || sbThresholdHeight == null) return;
        sharedPreferences.edit()
                .putInt(getKeyThresholdHeight(), (int) sbThresholdHeight.getValue())
                .putInt(getKeyThresholdLeft(), (int) sbThresholdLeft.getValue())
                .putInt(getKeyThresholdRight(), (int) sbThresholdRight.getValue())
                .apply();
        notifyConfigChanged();
    }

    private void saveTimingAndNotify() {
        if (!isAdded() || sharedPreferences == null || sbDelaySingleTap == null) return;
        sharedPreferences.edit()
                .putInt(getKeyDelaySingleTap(), SliderUtils.progressToDelayMs((int) sbDelaySingleTap.getValue(), SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS))
                .putInt(getKeyDelayDoubleTapWindow(), SliderUtils.progressToDelayMs((int) sbDelayDoubleTapWindow.getValue(), SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS))
                .putInt(getKeyDelayLongPress(), SliderUtils.progressToDelayMs((int) sbDelayLongPress.getValue(), SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS))
                .apply();
        notifyConfigChanged();
    }

    private void bindSpinnerListener(
            AutoCompleteTextView view,
            String prefKey,
            LinearLayout appLayout,
            LinearLayout runnerLayout,
            String gestureKey,
            String gestureLabel
    ) {
        view.setOnItemClickListener((parent, v, pos, id) -> {
            String val = GestureActions.valueAt(pos);
            sharedPreferences.edit().putString(prefKey, val).apply();
            if (appLayout != null) {
                appLayout.setVisibility("launch_app".equals(val) ? View.VISIBLE : View.GONE);
            }
            if (runnerLayout != null) {
                runnerLayout.setVisibility(ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER.equals(val) ? View.VISIBLE : View.GONE);
            }
            notifyConfigChanged();
            if ("brightness_up".equals(val) || "brightness_down".equals(val)) {
                checkAndRequestWriteSettingsPermission(R.string.toast_write_settings_brightness);
            } else if ("screen_rotation_toggle".equals(val)) {
                checkAndRequestWriteSettingsPermission(R.string.toast_write_settings_rotation);
            } else if ("circle_to_search".equals(val)) {
                checkCircleToSearchRequirements();
            } else if (ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER.equals(val)) {
                openRunnerDialog(gestureKey, gestureLabel);
            }
        });
    }

    private void openRunnerDialog(String gestureKey, String gestureLabel) {
        ShizukuRunnerManager.showCommandDialog(
                requireContext(),
                getZoneId(),
                gestureKey,
                getString(R.string.zone_gesture_label_format, getString(getZoneDisplayNameRes()), gestureLabel),
                this::updateAllRunnerLabels
        );
    }

    private void updateAllRunnerLabels() {
        setRunnerLabel(tvSingleTapRunnerCmd, "single_tap");
        setRunnerLabel(tvDoubleTapRunnerCmd, "double_tap");
        setRunnerLabel(tvLongPressRunnerCmd, "long_press");
        setRunnerLabel(tvSwipeLeftRunnerCmd, "swipe_left");
        setRunnerLabel(tvSwipeRightRunnerCmd, "swipe_right");
    }

    private void setRunnerLabel(TextView tv, String gestureKey) {
        if (tv == null || !isAdded()) return;
        String cmd = ShizukuRunnerManager.getSavedCommand(requireContext(), getZoneId(), gestureKey).trim();
        tv.setText(cmd.isEmpty() ? getString(R.string.no_command_configured) : cmd);
    }

    private void checkCircleToSearchRequirements() {
        Context ctx = getContext();
        if (ctx == null) return;
        if (!CircleToSearchHelper.isGoogleAppInstalled(ctx)) {
            Toast.makeText(ctx, R.string.toast_cts_google_required, Toast.LENGTH_LONG).show();
        } else if (!CircleToSearchHelper.isGoogleDefaultAssistant(ctx)) {
            Toast.makeText(ctx, R.string.toast_cts_set_default_assistant, Toast.LENGTH_LONG).show();
            CircleToSearchHelper.openAssistantSettings(ctx);
        }
    }

    private void checkAndRequestWriteSettingsPermission(int messageRes) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            Context ctx = getContext();
            if (ctx == null) return;
            if (!Settings.System.canWrite(ctx)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                intent.setData(android.net.Uri.parse("package:" + ctx.getPackageName()));
                try {
                    startActivity(intent);
                    Toast.makeText(ctx, messageRes, Toast.LENGTH_LONG).show();
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(ctx, R.string.toast_unable_to_open_settings, Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void updateLabelTexts() {
        int height = (int) sbThresholdHeight.getValue();
        int left = (int) sbThresholdLeft.getValue();
        int right = (int) sbThresholdRight.getValue();

        tvThresholdHeightLabel.setText(getString(R.string.format_percent_decimal, height / 10.0));
        tvThresholdLeftLabel.setText(getString(R.string.format_percent_int, left));
        tvThresholdRightLabel.setText(getString(R.string.format_percent_int, right));
    }

    private void triggerPreviewUpdateInActivity() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateAllPreviews();
        }
    }

    private void notifyConfigChanged() {
        triggerPreviewUpdateInActivity();
        Context ctx = getContext();
        if (ctx == null) return;
        Intent intent = new Intent(PrefsKeys.ACTION_CONFIG_CHANGED);
        intent.setPackage(ctx.getPackageName());
        ctx.sendBroadcast(intent);
    }

    private void updateAllAppLabels() {
        Context ctx = getContext();
        if (ctx == null) return;
        PackageManager pm = ctx.getPackageManager();
        String fallback = "com.android.chrome";

        setAppLabel(pm, tvSingleTapApp, sharedPreferences.getString(getKeyPackageSingleTap(), fallback));
        setAppLabel(pm, tvDoubleTapApp, sharedPreferences.getString(getKeyPackageDoubleTap(), fallback));
        setAppLabel(pm, tvLongPressApp, sharedPreferences.getString(getKeyPackageLongPress(), fallback));
    }

    private void setAppLabel(PackageManager pm, TextView tv, String packageName) {
        if (tv == null) return;
        try {
            CharSequence label = pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0));
            tv.setText(getString(R.string.app_label_with_package_format, label, packageName));
        } catch (Exception e) {
            tv.setText(getString(R.string.app_label_fallback_format, packageName));
        }
    }

    private void openAppPickerDialog(final String preferenceKey) {
        AppPickerDialogHelper.show(this, select -> {
            if (!isAdded()) return;
            sharedPreferences.edit()
                    .putString(preferenceKey, select.packageName)
                    .apply();
            updateAllAppLabels();
            notifyConfigChanged();
            Toast.makeText(requireContext(), getString(R.string.toast_app_assigned, select.label), Toast.LENGTH_SHORT).show();
        });
    }
}
