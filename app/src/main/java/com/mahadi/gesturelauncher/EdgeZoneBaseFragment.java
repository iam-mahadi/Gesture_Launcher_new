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
import androidx.fragment.app.Fragment;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

import java.util.Locale;

public abstract class EdgeZoneBaseFragment extends Fragment {

    private static final long DEBOUNCE_SAVE_MS = 200L;

    private SharedPreferences sharedPreferences;
    private final Handler saveHandler = new Handler(Looper.getMainLooper());
    private final Runnable pendingGeometrySave = this::saveGeometryAndNotify;
    private final Runnable pendingTimingSave = this::saveTimingAndNotify;

    private MaterialSwitch switchEdgeEnabled;
    private Slider sbEdgeWidth;
    private Slider sbEdgeVerticalOffset;
    private Slider sbEdgeTopInset;
    private Slider sbEdgeBottomInset;
    private TextView tvEdgeWidthLabel;
    private TextView tvEdgeVerticalOffsetLabel;
    private TextView tvEdgeTopInsetLabel;
    private TextView tvEdgeBottomInsetLabel;

    private AutoCompleteTextView spinEdgeSingleTap;
    private AutoCompleteTextView spinEdgeDoubleTap;
    private AutoCompleteTextView spinEdgeLongPress;
    private AutoCompleteTextView spinEdgeSwipeLeft;
    private AutoCompleteTextView spinEdgeSwipeRight;
    private AutoCompleteTextView spinEdgeSwipeUp;
    private AutoCompleteTextView spinEdgeSwipeDown;

    private LinearLayout layoutEdgeSingleTapApp;
    private LinearLayout layoutEdgeDoubleTapApp;
    private LinearLayout layoutEdgeLongPressApp;
    private TextView tvEdgeSingleTapApp;
    private TextView tvEdgeDoubleTapApp;
    private TextView tvEdgeLongPressApp;

    private LinearLayout layoutEdgeSingleTapRunner;
    private LinearLayout layoutEdgeDoubleTapRunner;
    private LinearLayout layoutEdgeLongPressRunner;
    private LinearLayout layoutEdgeSwipeLeftRunner;
    private LinearLayout layoutEdgeSwipeRightRunner;
    private LinearLayout layoutEdgeSwipeUpRunner;
    private LinearLayout layoutEdgeSwipeDownRunner;

    private TextView tvEdgeSingleTapRunnerCmd;
    private TextView tvEdgeDoubleTapRunnerCmd;
    private TextView tvEdgeLongPressRunnerCmd;
    private TextView tvEdgeSwipeLeftRunnerCmd;
    private TextView tvEdgeSwipeRightRunnerCmd;
    private TextView tvEdgeSwipeUpRunnerCmd;
    private TextView tvEdgeSwipeDownRunnerCmd;

    private TextView tvEdgeDelaySingleTapLabel;
    private TextView tvEdgeDelayDoubleTapWindowLabel;
    private TextView tvEdgeDelayLongPressLabel;
    private Slider sbEdgeDelaySingleTap;
    private Slider sbEdgeDelayDoubleTapWindow;
    private Slider sbEdgeDelayLongPress;

    private String[] actionsDisplay;

    protected abstract String getZoneId();
    protected abstract String getZoneDisplayName();
    protected abstract String getKeyEnabled();
    protected abstract String getKeyWidth();
    protected abstract String getKeyVerticalOffset();
    protected abstract String getKeyTopInset();
    protected abstract String getKeyBottomInset();
    protected abstract String getKeyDelaySingleTap();
    protected abstract String getKeyDelayDoubleTapWindow();
    protected abstract String getKeyDelayLongPress();
    protected abstract String getKeyActionSingleTap();
    protected abstract String getKeyActionDoubleTap();
    protected abstract String getKeyActionLongPress();
    protected abstract String getKeyActionSwipeLeft();
    protected abstract String getKeyActionSwipeRight();
    protected abstract String getKeyActionSwipeUp();
    protected abstract String getKeyActionSwipeDown();
    protected abstract String getKeyPackageSingleTap();
    protected abstract String getKeyPackageDoubleTap();
    protected abstract String getKeyPackageLongPress();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_edge_zone, container, false);

        sharedPreferences = requireContext().getSharedPreferences(PrefsKeys.PREFS_NAME, Context.MODE_PRIVATE);
        actionsDisplay = GestureActions.getDisplayNames(requireContext());

        String displayName = getZoneDisplayName();
        String upper = displayName.toUpperCase(Locale.getDefault());
        TextView tvInterceptionTitle = view.findViewById(R.id.tv_edge_interception_title);
        TextView tvRoutingTitle = view.findViewById(R.id.tv_edge_routing_title);
        TextView tvTimingTitle = view.findViewById(R.id.tv_edge_timing_title);
        if (tvInterceptionTitle != null) tvInterceptionTitle.setText(getString(R.string.zone_interception_title_format, upper));
        if (tvRoutingTitle != null) tvRoutingTitle.setText(getString(R.string.zone_routing_title_format, upper));
        if (tvTimingTitle != null) tvTimingTitle.setText(getString(R.string.zone_timings_title_format, upper));

        switchEdgeEnabled = view.findViewById(R.id.switch_edge_enabled);
        if (switchEdgeEnabled != null) {
            switchEdgeEnabled.setContentDescription(getString(R.string.cd_enable_zone_interception_format, displayName));
        }
        sbEdgeWidth = view.findViewById(R.id.sb_edge_width);
        sbEdgeVerticalOffset = view.findViewById(R.id.sb_edge_vertical_offset);
        sbEdgeTopInset = view.findViewById(R.id.sb_edge_top_inset);
        sbEdgeBottomInset = view.findViewById(R.id.sb_edge_bottom_inset);
        tvEdgeWidthLabel = view.findViewById(R.id.tv_edge_width_label);
        tvEdgeVerticalOffsetLabel = view.findViewById(R.id.tv_edge_vertical_offset_label);
        tvEdgeTopInsetLabel = view.findViewById(R.id.tv_edge_top_inset_label);
        tvEdgeBottomInsetLabel = view.findViewById(R.id.tv_edge_bottom_inset_label);

        spinEdgeSingleTap = view.findViewById(R.id.spin_edge_single_tap);
        spinEdgeDoubleTap = view.findViewById(R.id.spin_edge_double_tap);
        spinEdgeLongPress = view.findViewById(R.id.spin_edge_long_press);
        spinEdgeSwipeLeft = view.findViewById(R.id.spin_edge_swipe_left);
        spinEdgeSwipeRight = view.findViewById(R.id.spin_edge_swipe_right);
        spinEdgeSwipeUp = view.findViewById(R.id.spin_edge_swipe_up);
        spinEdgeSwipeDown = view.findViewById(R.id.spin_edge_swipe_down);

        layoutEdgeSingleTapApp = view.findViewById(R.id.layout_edge_single_tap_app);
        layoutEdgeDoubleTapApp = view.findViewById(R.id.layout_edge_double_tap_app);
        layoutEdgeLongPressApp = view.findViewById(R.id.layout_edge_long_press_app);
        tvEdgeSingleTapApp = view.findViewById(R.id.tv_edge_single_tap_app);
        tvEdgeDoubleTapApp = view.findViewById(R.id.tv_edge_double_tap_app);
        tvEdgeLongPressApp = view.findViewById(R.id.tv_edge_long_press_app);

        Button btnSelectSingleTap = view.findViewById(R.id.btn_select_edge_single_tap);
        Button btnSelectDoubleTap = view.findViewById(R.id.btn_select_edge_double_tap);
        Button btnSelectLongPress = view.findViewById(R.id.btn_select_edge_long_press);

        layoutEdgeSingleTapRunner = view.findViewById(R.id.layout_edge_single_tap_runner);
        layoutEdgeDoubleTapRunner = view.findViewById(R.id.layout_edge_double_tap_runner);
        layoutEdgeLongPressRunner = view.findViewById(R.id.layout_edge_long_press_runner);
        layoutEdgeSwipeLeftRunner = view.findViewById(R.id.layout_edge_swipe_left_runner);
        layoutEdgeSwipeRightRunner = view.findViewById(R.id.layout_edge_swipe_right_runner);
        layoutEdgeSwipeUpRunner = view.findViewById(R.id.layout_edge_swipe_up_runner);
        layoutEdgeSwipeDownRunner = view.findViewById(R.id.layout_edge_swipe_down_runner);

        tvEdgeSingleTapRunnerCmd = view.findViewById(R.id.tv_edge_single_tap_runner_cmd);
        tvEdgeDoubleTapRunnerCmd = view.findViewById(R.id.tv_edge_double_tap_runner_cmd);
        tvEdgeLongPressRunnerCmd = view.findViewById(R.id.tv_edge_long_press_runner_cmd);
        tvEdgeSwipeLeftRunnerCmd = view.findViewById(R.id.tv_edge_swipe_left_runner_cmd);
        tvEdgeSwipeRightRunnerCmd = view.findViewById(R.id.tv_edge_swipe_right_runner_cmd);
        tvEdgeSwipeUpRunnerCmd = view.findViewById(R.id.tv_edge_swipe_up_runner_cmd);
        tvEdgeSwipeDownRunnerCmd = view.findViewById(R.id.tv_edge_swipe_down_runner_cmd);

        Button btnEditSingleTapRunner = view.findViewById(R.id.btn_edit_edge_single_tap_runner);
        Button btnEditDoubleTapRunner = view.findViewById(R.id.btn_edit_edge_double_tap_runner);
        Button btnEditLongPressRunner = view.findViewById(R.id.btn_edit_edge_long_press_runner);
        Button btnEditSwipeLeftRunner = view.findViewById(R.id.btn_edit_edge_swipe_left_runner);
        Button btnEditSwipeRightRunner = view.findViewById(R.id.btn_edit_edge_swipe_right_runner);
        Button btnEditSwipeUpRunner = view.findViewById(R.id.btn_edit_edge_swipe_up_runner);
        Button btnEditSwipeDownRunner = view.findViewById(R.id.btn_edit_edge_swipe_down_runner);

        tvEdgeDelaySingleTapLabel = view.findViewById(R.id.tv_edge_delay_single_tap_label);
        tvEdgeDelayDoubleTapWindowLabel = view.findViewById(R.id.tv_edge_delay_double_tap_window_label);
        tvEdgeDelayLongPressLabel = view.findViewById(R.id.tv_edge_delay_long_press_label);

        sbEdgeDelaySingleTap = view.findViewById(R.id.sb_edge_delay_single_tap);
        sbEdgeDelayDoubleTapWindow = view.findViewById(R.id.sb_edge_delay_double_tap_window);
        sbEdgeDelayLongPress = view.findViewById(R.id.sb_edge_delay_long_press);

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
        btnEditSwipeUpRunner.setOnClickListener(v -> openRunnerDialog("swipe_up", getString(R.string.gesture_swipe_up)));
        btnEditSwipeDownRunner.setOnClickListener(v -> openRunnerDialog("swipe_down", getString(R.string.gesture_swipe_down)));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (spinEdgeSingleTap != null && sharedPreferences != null) {
            setupSpinners();
            applyAllSpinnerSelections();
        }
    }

    private void setupSpinners() {
        Context ctx = getContext();
        if (ctx == null) return;
        actionsDisplay = GestureActions.getDisplayNames(ctx);
        ArrayAdapter<String> spinnerAdapter = GestureActions.createDropdownAdapter(ctx);

        spinEdgeSingleTap.setAdapter(spinnerAdapter);
        spinEdgeDoubleTap.setAdapter(spinnerAdapter);
        spinEdgeLongPress.setAdapter(spinnerAdapter);
        spinEdgeSwipeLeft.setAdapter(spinnerAdapter);
        spinEdgeSwipeRight.setAdapter(spinnerAdapter);
        spinEdgeSwipeUp.setAdapter(spinnerAdapter);
        spinEdgeSwipeDown.setAdapter(spinnerAdapter);
    }

    private void applyAllSpinnerSelections() {
        setSpinnerSelection(spinEdgeSingleTap, sharedPreferences.getString(getKeyActionSingleTap(), "none_disabled"), layoutEdgeSingleTapApp, layoutEdgeSingleTapRunner);
        setSpinnerSelection(spinEdgeDoubleTap, sharedPreferences.getString(getKeyActionDoubleTap(), "none_disabled"), layoutEdgeDoubleTapApp, layoutEdgeDoubleTapRunner);
        setSpinnerSelection(spinEdgeLongPress, sharedPreferences.getString(getKeyActionLongPress(), "none_disabled"), layoutEdgeLongPressApp, layoutEdgeLongPressRunner);
        setSpinnerSelection(spinEdgeSwipeLeft, sharedPreferences.getString(getKeyActionSwipeLeft(), "none_disabled"), null, layoutEdgeSwipeLeftRunner);
        setSpinnerSelection(spinEdgeSwipeRight, sharedPreferences.getString(getKeyActionSwipeRight(), "none_disabled"), null, layoutEdgeSwipeRightRunner);
        setSpinnerSelection(spinEdgeSwipeUp, sharedPreferences.getString(getKeyActionSwipeUp(), "none_disabled"), null, layoutEdgeSwipeUpRunner);
        setSpinnerSelection(spinEdgeSwipeDown, sharedPreferences.getString(getKeyActionSwipeDown(), "none_disabled"), null, layoutEdgeSwipeDownRunner);
    }

    private void loadSettings() {
        switchEdgeEnabled.setChecked(sharedPreferences.getBoolean(getKeyEnabled(), false));
        applyAllSpinnerSelections();

        sbEdgeWidth.setValue(SliderUtils.clampFloat(sharedPreferences.getInt(getKeyWidth(), 20), 1f, 50f));
        sbEdgeVerticalOffset.setValue(SliderUtils.clampFloat(sharedPreferences.getInt(getKeyVerticalOffset(), 0), -40f, 40f));
        sbEdgeTopInset.setValue(SliderUtils.clampFloat(sharedPreferences.getInt(getKeyTopInset(), 15), 0f, 45f));
        sbEdgeBottomInset.setValue(SliderUtils.clampFloat(sharedPreferences.getInt(getKeyBottomInset(), 15), 0f, 45f));

        int delaySingleTapValue = sharedPreferences.getInt(getKeyDelaySingleTap(), 250);
        int delayDoubleTapWindowValue = sharedPreferences.getInt(getKeyDelayDoubleTapWindow(), 300);
        int delayLongPressValue = sharedPreferences.getInt(getKeyDelayLongPress(), 500);

        sbEdgeDelaySingleTap.setValue((float) SliderUtils.delayMsToProgress(delaySingleTapValue, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS));
        sbEdgeDelayDoubleTapWindow.setValue((float) SliderUtils.delayMsToProgress(delayDoubleTapWindowValue, SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS));
        sbEdgeDelayLongPress.setValue((float) SliderUtils.delayMsToProgress(delayLongPressValue, SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS));

        tvEdgeDelaySingleTapLabel.setText(getString(R.string.format_delay_ms, delaySingleTapValue));
        tvEdgeDelayDoubleTapWindowLabel.setText(getString(R.string.format_delay_ms, delayDoubleTapWindowValue));
        tvEdgeDelayLongPressLabel.setText(getString(R.string.format_delay_ms, delayLongPressValue));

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
        switchEdgeEnabled.setOnCheckedChangeListener((btn, isChecked) -> {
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

        sbEdgeWidth.addOnSliderTouchListener(geometryTouchListener);
        sbEdgeVerticalOffset.addOnSliderTouchListener(geometryTouchListener);
        sbEdgeTopInset.addOnSliderTouchListener(geometryTouchListener);
        sbEdgeBottomInset.addOnSliderTouchListener(geometryTouchListener);

        sbEdgeWidth.addOnChangeListener((slider, value, fromUser) -> {
            updateLabelTexts();
            triggerPreviewUpdateInActivity();
            if (fromUser) {
                scheduleGeometrySave();
            }
        });
        sbEdgeVerticalOffset.addOnChangeListener((slider, value, fromUser) -> {
            updateLabelTexts();
            triggerPreviewUpdateInActivity();
            if (fromUser) {
                scheduleGeometrySave();
            }
        });
        sbEdgeTopInset.addOnChangeListener((slider, value, fromUser) -> {
            updateLabelTexts();
            triggerPreviewUpdateInActivity();
            if (fromUser) {
                scheduleGeometrySave();
            }
        });
        sbEdgeBottomInset.addOnChangeListener((slider, value, fromUser) -> {
            updateLabelTexts();
            triggerPreviewUpdateInActivity();
            if (fromUser) {
                scheduleGeometrySave();
            }
        });

        bindSpinnerListener(spinEdgeSingleTap, getKeyActionSingleTap(), layoutEdgeSingleTapApp, layoutEdgeSingleTapRunner, "single_tap", getString(R.string.gesture_single_tap));
        bindSpinnerListener(spinEdgeDoubleTap, getKeyActionDoubleTap(), layoutEdgeDoubleTapApp, layoutEdgeDoubleTapRunner, "double_tap", getString(R.string.gesture_double_tap));
        bindSpinnerListener(spinEdgeLongPress, getKeyActionLongPress(), layoutEdgeLongPressApp, layoutEdgeLongPressRunner, "long_press", getString(R.string.gesture_long_press));
        bindSpinnerListener(spinEdgeSwipeLeft, getKeyActionSwipeLeft(), null, layoutEdgeSwipeLeftRunner, "swipe_left", getString(R.string.gesture_swipe_left));
        bindSpinnerListener(spinEdgeSwipeRight, getKeyActionSwipeRight(), null, layoutEdgeSwipeRightRunner, "swipe_right", getString(R.string.gesture_swipe_right));
        bindSpinnerListener(spinEdgeSwipeUp, getKeyActionSwipeUp(), null, layoutEdgeSwipeUpRunner, "swipe_up", getString(R.string.gesture_swipe_up));
        bindSpinnerListener(spinEdgeSwipeDown, getKeyActionSwipeDown(), null, layoutEdgeSwipeDownRunner, "swipe_down", getString(R.string.gesture_swipe_down));

        sbEdgeDelaySingleTap.addOnChangeListener((slider, value, fromUser) -> {
            int ms = SliderUtils.progressToDelayMs((int) value, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS);
            tvEdgeDelaySingleTapLabel.setText(getString(R.string.format_delay_ms, ms));
            if (fromUser) {
                scheduleTimingSave();
            }
        });
        sbEdgeDelaySingleTap.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {}
            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                saveHandler.removeCallbacks(pendingTimingSave);
                saveTimingAndNotify();
            }
        });

        sbEdgeDelayDoubleTapWindow.addOnChangeListener((slider, value, fromUser) -> {
            int ms = SliderUtils.progressToDelayMs((int) value, SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS);
            tvEdgeDelayDoubleTapWindowLabel.setText(getString(R.string.format_delay_ms, ms));
            if (fromUser) {
                scheduleTimingSave();
            }
        });
        sbEdgeDelayDoubleTapWindow.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {}
            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                saveHandler.removeCallbacks(pendingTimingSave);
                saveTimingAndNotify();
            }
        });

        sbEdgeDelayLongPress.addOnChangeListener((slider, value, fromUser) -> {
            int ms = SliderUtils.progressToDelayMs((int) value, SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS);
            tvEdgeDelayLongPressLabel.setText(getString(R.string.format_delay_ms, ms));
            if (fromUser) {
                scheduleTimingSave();
            }
        });
        sbEdgeDelayLongPress.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {}
            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                saveHandler.removeCallbacks(pendingTimingSave);
                saveTimingAndNotify();
            }
        });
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
        if (!isAdded() || sharedPreferences == null || sbEdgeWidth == null) return;
        sharedPreferences.edit()
                .putInt(getKeyWidth(), (int) sbEdgeWidth.getValue())
                .putInt(getKeyVerticalOffset(), (int) sbEdgeVerticalOffset.getValue())
                .putInt(getKeyTopInset(), (int) sbEdgeTopInset.getValue())
                .putInt(getKeyBottomInset(), (int) sbEdgeBottomInset.getValue())
                .apply();
        notifyConfigChanged();
    }

    private void saveTimingAndNotify() {
        if (!isAdded() || sharedPreferences == null || sbEdgeDelaySingleTap == null) return;
        sharedPreferences.edit()
                .putInt(getKeyDelaySingleTap(), SliderUtils.progressToDelayMs((int) sbEdgeDelaySingleTap.getValue(), SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS))
                .putInt(getKeyDelayDoubleTapWindow(), SliderUtils.progressToDelayMs((int) sbEdgeDelayDoubleTapWindow.getValue(), SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS))
                .putInt(getKeyDelayLongPress(), SliderUtils.progressToDelayMs((int) sbEdgeDelayLongPress.getValue(), SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS))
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
                getString(R.string.zone_gesture_label_format, getZoneDisplayName(), gestureLabel),
                this::updateAllRunnerLabels
        );
    }

    private void updateAllRunnerLabels() {
        setRunnerLabel(tvEdgeSingleTapRunnerCmd, "single_tap");
        setRunnerLabel(tvEdgeDoubleTapRunnerCmd, "double_tap");
        setRunnerLabel(tvEdgeLongPressRunnerCmd, "long_press");
        setRunnerLabel(tvEdgeSwipeLeftRunnerCmd, "swipe_left");
        setRunnerLabel(tvEdgeSwipeRightRunnerCmd, "swipe_right");
        setRunnerLabel(tvEdgeSwipeUpRunnerCmd, "swipe_up");
        setRunnerLabel(tvEdgeSwipeDownRunnerCmd, "swipe_down");
    }

    private void setRunnerLabel(TextView tv, String gestureKey) {
        if (tv == null) return;
        String cmd = ShizukuRunnerManager.getSavedCommand(requireContext(), getZoneId(), gestureKey).trim();
        tv.setText(cmd.isEmpty() ? getString(R.string.no_command_configured) : cmd);
    }

    private void checkCircleToSearchRequirements() {
        Context ctx = requireContext();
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
        int edgeWidth = (int) sbEdgeWidth.getValue();
        int edgeOffset = (int) sbEdgeVerticalOffset.getValue();
        int edgeTopInset = (int) sbEdgeTopInset.getValue();
        int edgeBottomInset = (int) sbEdgeBottomInset.getValue();

        tvEdgeWidthLabel.setText(getString(R.string.format_percent_decimal, edgeWidth / 10.0));
        tvEdgeVerticalOffsetLabel.setText(getString(
                edgeOffset > 0 ? R.string.format_percent_signed_int : R.string.format_percent_int,
                edgeOffset
        ));
        tvEdgeTopInsetLabel.setText(getString(R.string.format_percent_int, edgeTopInset));
        tvEdgeBottomInsetLabel.setText(getString(R.string.format_percent_int, edgeBottomInset));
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
        PackageManager pm = requireContext().getPackageManager();
        String fallback = "com.android.chrome";

        setAppLabel(pm, tvEdgeSingleTapApp, sharedPreferences.getString(getKeyPackageSingleTap(), fallback));
        setAppLabel(pm, tvEdgeDoubleTapApp, sharedPreferences.getString(getKeyPackageDoubleTap(), fallback));
        setAppLabel(pm, tvEdgeLongPressApp, sharedPreferences.getString(getKeyPackageLongPress(), fallback));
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
