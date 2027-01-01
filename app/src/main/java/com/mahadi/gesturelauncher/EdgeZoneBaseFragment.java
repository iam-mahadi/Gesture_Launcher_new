package com.mahadi.gesturelauncher;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.R;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

import java.util.List;
import java.util.Locale;

public abstract class EdgeZoneBaseFragment extends Fragment {

    private SharedPreferences sharedPreferences;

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

    private final String[] actionsDisplay = {
        "None (Disabled)",
        "Launch App",
        "Take Screenshot",
        "Expand Notifications",
        "Lock Screen",
        "Increase Volume",
        "Decrease Volume",
        "Increase Brightness",
        "Decrease Brightness",
        "Toggle Auto-Rotation",
        "Quick Note Pop-up",
        "Circle to Search",
        "Additional Runner"
    };

    private final String[] actionValues = {
        "none_disabled",
        "launch_app",
        "screenshot",
        "notifications",
        "lock_screen",
        "volume_up",
        "volume_down",
        "brightness_up",
        "brightness_down",
        "screen_rotation_toggle",
        "quick_notes",
        "circle_to_search",
        ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER
    };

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

        sharedPreferences = requireContext().getSharedPreferences("GestureLauncherPrefs", Context.MODE_PRIVATE);

        String upper = getZoneDisplayName().toUpperCase(Locale.US);
        TextView tvInterceptionTitle = view.findViewById(R.id.tv_edge_interception_title);
        TextView tvRoutingTitle = view.findViewById(R.id.tv_edge_routing_title);
        TextView tvTimingTitle = view.findViewById(R.id.tv_edge_timing_title);
        if (tvInterceptionTitle != null) tvInterceptionTitle.setText(upper + " INTERCEPTION");
        if (tvRoutingTitle != null) tvRoutingTitle.setText(upper + " GESTURE ROUTING");
        if (tvTimingTitle != null) tvTimingTitle.setText(upper + " RECOGNITION TIMINGS");

        switchEdgeEnabled = view.findViewById(R.id.switch_edge_enabled);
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

        btnEditSingleTapRunner.setOnClickListener(v -> openRunnerDialog("single_tap", "Single Tap"));
        btnEditDoubleTapRunner.setOnClickListener(v -> openRunnerDialog("double_tap", "Double Tap"));
        btnEditLongPressRunner.setOnClickListener(v -> openRunnerDialog("long_press", "Long Press"));
        btnEditSwipeLeftRunner.setOnClickListener(v -> openRunnerDialog("swipe_left", "Swipe Left"));
        btnEditSwipeRightRunner.setOnClickListener(v -> openRunnerDialog("swipe_right", "Swipe Right"));
        btnEditSwipeUpRunner.setOnClickListener(v -> openRunnerDialog("swipe_up", "Swipe Up"));
        btnEditSwipeDownRunner.setOnClickListener(v -> openRunnerDialog("swipe_down", "Swipe Down"));

        return view;
    }

    private void setupSpinners() {
        android.widget.ArrayAdapter<String> spinnerAdapter = new android.widget.ArrayAdapter<>(
                requireContext(),
                R.layout.dropdown_item,
                actionsDisplay
        );

        spinEdgeSingleTap.setAdapter(spinnerAdapter);
        spinEdgeDoubleTap.setAdapter(spinnerAdapter);
        spinEdgeLongPress.setAdapter(spinnerAdapter);
        spinEdgeSwipeLeft.setAdapter(spinnerAdapter);
        spinEdgeSwipeRight.setAdapter(spinnerAdapter);
        spinEdgeSwipeUp.setAdapter(spinnerAdapter);
        spinEdgeSwipeDown.setAdapter(spinnerAdapter);
    }

    private void loadSettings() {
        switchEdgeEnabled.setChecked(sharedPreferences.getBoolean(getKeyEnabled(), false));

        setSpinnerSelection(spinEdgeSingleTap, sharedPreferences.getString(getKeyActionSingleTap(), "none_disabled"), layoutEdgeSingleTapApp, layoutEdgeSingleTapRunner);
        setSpinnerSelection(spinEdgeDoubleTap, sharedPreferences.getString(getKeyActionDoubleTap(), "none_disabled"), layoutEdgeDoubleTapApp, layoutEdgeDoubleTapRunner);
        setSpinnerSelection(spinEdgeLongPress, sharedPreferences.getString(getKeyActionLongPress(), "none_disabled"), layoutEdgeLongPressApp, layoutEdgeLongPressRunner);
        setSpinnerSelection(spinEdgeSwipeLeft, sharedPreferences.getString(getKeyActionSwipeLeft(), "none_disabled"), null, layoutEdgeSwipeLeftRunner);
        setSpinnerSelection(spinEdgeSwipeRight, sharedPreferences.getString(getKeyActionSwipeRight(), "none_disabled"), null, layoutEdgeSwipeRightRunner);
        setSpinnerSelection(spinEdgeSwipeUp, sharedPreferences.getString(getKeyActionSwipeUp(), "none_disabled"), null, layoutEdgeSwipeUpRunner);
        setSpinnerSelection(spinEdgeSwipeDown, sharedPreferences.getString(getKeyActionSwipeDown(), "none_disabled"), null, layoutEdgeSwipeDownRunner);

        sbEdgeWidth.setValue(clampFloat(sharedPreferences.getInt(getKeyWidth(), 20), 1f, 50f));
        sbEdgeVerticalOffset.setValue(clampFloat(sharedPreferences.getInt(getKeyVerticalOffset(), 0), -40f, 40f));
        sbEdgeTopInset.setValue(clampFloat(sharedPreferences.getInt(getKeyTopInset(), 15), 0f, 45f));
        sbEdgeBottomInset.setValue(clampFloat(sharedPreferences.getInt(getKeyBottomInset(), 15), 0f, 45f));

        int delaySingleTapValue = sharedPreferences.getInt(getKeyDelaySingleTap(), 250);
        int delayDoubleTapWindowValue = sharedPreferences.getInt(getKeyDelayDoubleTapWindow(), 300);
        int delayLongPressValue = sharedPreferences.getInt(getKeyDelayLongPress(), 500);

        sbEdgeDelaySingleTap.setValue((float) clampProgress(delaySingleTapValue - 50, 350));
        sbEdgeDelayDoubleTapWindow.setValue((float) clampProgress(delayDoubleTapWindowValue - 150, 350));
        sbEdgeDelayLongPress.setValue((float) clampProgress(delayLongPressValue - 200, 1300));

        tvEdgeDelaySingleTapLabel.setText(delaySingleTapValue + "ms");
        tvEdgeDelayDoubleTapWindowLabel.setText(delayDoubleTapWindowValue + "ms");
        tvEdgeDelayLongPressLabel.setText(delayLongPressValue + "ms");

        updateAllAppLabels();
        updateAllRunnerLabels();
        updateLabelTexts();
    }

    private void setSpinnerSelection(AutoCompleteTextView view, String value, LinearLayout appLayout, LinearLayout runnerLayout) {
        int index = getIndexInList(actionValues, value);
        view.setText(actionsDisplay[index], false);
        if (appLayout != null) {
            appLayout.setVisibility("launch_app".equals(value) ? View.VISIBLE : View.GONE);
        }
        if (runnerLayout != null) {
            runnerLayout.setVisibility(ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER.equals(value) ? View.VISIBLE : View.GONE);
        }
    }

    private float clampFloat(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    private int clampProgress(int progress, int max) {
        if (progress < 0) return 0;
        if (progress > max) return max;
        return progress;
    }

    private int getIndexInList(String[] arr, String val) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].equals(val)) return i;
        }
        return 0;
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
                sharedPreferences.edit()
                        .putInt(getKeyWidth(), (int) sbEdgeWidth.getValue())
                        .putInt(getKeyVerticalOffset(), (int) sbEdgeVerticalOffset.getValue())
                        .putInt(getKeyTopInset(), (int) sbEdgeTopInset.getValue())
                        .putInt(getKeyBottomInset(), (int) sbEdgeBottomInset.getValue())
                        .apply();
                notifyConfigChanged();
            }
        };

        sbEdgeWidth.addOnSliderTouchListener(geometryTouchListener);
        sbEdgeVerticalOffset.addOnSliderTouchListener(geometryTouchListener);
        sbEdgeTopInset.addOnSliderTouchListener(geometryTouchListener);
        sbEdgeBottomInset.addOnSliderTouchListener(geometryTouchListener);

        sbEdgeWidth.addOnChangeListener((slider, value, fromUser) -> {
            if (value < 1.0f) {
                slider.setValue(1.0f);
            }
            sharedPreferences.edit().putInt(getKeyWidth(), (int) slider.getValue()).apply();
            updateLabelTexts();
            triggerPreviewUpdateInActivity();
        });
        sbEdgeVerticalOffset.addOnChangeListener((slider, value, fromUser) -> {
            sharedPreferences.edit().putInt(getKeyVerticalOffset(), (int) value).apply();
            updateLabelTexts();
            triggerPreviewUpdateInActivity();
        });
        sbEdgeTopInset.addOnChangeListener((slider, value, fromUser) -> {
            sharedPreferences.edit().putInt(getKeyTopInset(), (int) value).apply();
            updateLabelTexts();
            triggerPreviewUpdateInActivity();
        });
        sbEdgeBottomInset.addOnChangeListener((slider, value, fromUser) -> {
            sharedPreferences.edit().putInt(getKeyBottomInset(), (int) value).apply();
            updateLabelTexts();
            triggerPreviewUpdateInActivity();
        });

        bindSpinnerListener(spinEdgeSingleTap, getKeyActionSingleTap(), layoutEdgeSingleTapApp, layoutEdgeSingleTapRunner, "single_tap", "Single Tap");
        bindSpinnerListener(spinEdgeDoubleTap, getKeyActionDoubleTap(), layoutEdgeDoubleTapApp, layoutEdgeDoubleTapRunner, "double_tap", "Double Tap");
        bindSpinnerListener(spinEdgeLongPress, getKeyActionLongPress(), layoutEdgeLongPressApp, layoutEdgeLongPressRunner, "long_press", "Long Press");
        bindSpinnerListener(spinEdgeSwipeLeft, getKeyActionSwipeLeft(), null, layoutEdgeSwipeLeftRunner, "swipe_left", "Swipe Left");
        bindSpinnerListener(spinEdgeSwipeRight, getKeyActionSwipeRight(), null, layoutEdgeSwipeRightRunner, "swipe_right", "Swipe Right");
        bindSpinnerListener(spinEdgeSwipeUp, getKeyActionSwipeUp(), null, layoutEdgeSwipeUpRunner, "swipe_up", "Swipe Up");
        bindSpinnerListener(spinEdgeSwipeDown, getKeyActionSwipeDown(), null, layoutEdgeSwipeDownRunner, "swipe_down", "Swipe Down");

        sbEdgeDelaySingleTap.addOnChangeListener((slider, value, fromUser) ->
                tvEdgeDelaySingleTapLabel.setText(((int) value + 50) + "ms"));
        sbEdgeDelaySingleTap.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {}
            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                sharedPreferences.edit().putInt(getKeyDelaySingleTap(), (int) sbEdgeDelaySingleTap.getValue() + 50).apply();
                notifyConfigChanged();
            }
        });

        sbEdgeDelayDoubleTapWindow.addOnChangeListener((slider, value, fromUser) ->
                tvEdgeDelayDoubleTapWindowLabel.setText(((int) value + 150) + "ms"));
        sbEdgeDelayDoubleTapWindow.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {}
            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                sharedPreferences.edit().putInt(getKeyDelayDoubleTapWindow(), (int) sbEdgeDelayDoubleTapWindow.getValue() + 150).apply();
                notifyConfigChanged();
            }
        });

        sbEdgeDelayLongPress.addOnChangeListener((slider, value, fromUser) ->
                tvEdgeDelayLongPressLabel.setText(((int) value + 200) + "ms"));
        sbEdgeDelayLongPress.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {}
            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                sharedPreferences.edit().putInt(getKeyDelayLongPress(), (int) sbEdgeDelayLongPress.getValue() + 200).apply();
                notifyConfigChanged();
            }
        });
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
            String val = actionValues[pos];
            sharedPreferences.edit().putString(prefKey, val).apply();
            if (appLayout != null) {
                appLayout.setVisibility("launch_app".equals(val) ? View.VISIBLE : View.GONE);
            }
            if (runnerLayout != null) {
                runnerLayout.setVisibility(ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER.equals(val) ? View.VISIBLE : View.GONE);
            }
            notifyConfigChanged();
            if ("brightness_up".equals(val) || "brightness_down".equals(val)) {
                checkAndRequestWriteSettingsPermission();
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
                getZoneDisplayName() + " • " + gestureLabel,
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
        tv.setText(cmd.isEmpty() ? "No command configured" : cmd);
    }

    private void checkCircleToSearchRequirements() {
        Context ctx = requireContext();
        if (!CircleToSearchHelper.isGoogleAppInstalled(ctx)) {
            Toast.makeText(ctx, "Google app is required for Circle to Search.", Toast.LENGTH_LONG).show();
        } else if (!CircleToSearchHelper.isGoogleDefaultAssistant(ctx)) {
            Toast.makeText(ctx, "Set Google as Default Digital Assistant for Circle to Search.", Toast.LENGTH_LONG).show();
            CircleToSearchHelper.openAssistantSettings(ctx);
        }
    }

    private void checkAndRequestWriteSettingsPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            if (!Settings.System.canWrite(requireContext())) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                intent.setData(android.net.Uri.parse("package:" + requireContext().getPackageName()));
                startActivity(intent);
                Toast.makeText(requireContext(), "Please grant System Write Settings permission to adjust brightness.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateLabelTexts() {
        int edgeWidth = (int) sbEdgeWidth.getValue();
        int edgeOffset = (int) sbEdgeVerticalOffset.getValue();
        int edgeTopInset = (int) sbEdgeTopInset.getValue();
        int edgeBottomInset = (int) sbEdgeBottomInset.getValue();

        tvEdgeWidthLabel.setText(String.format(Locale.US, "%.1f%%", edgeWidth / 10.0));
        tvEdgeVerticalOffsetLabel.setText((edgeOffset > 0 ? "+" : "") + edgeOffset + "%");
        tvEdgeTopInsetLabel.setText(edgeTopInset + "%");
        tvEdgeBottomInsetLabel.setText(edgeBottomInset + "%");
    }

    private void triggerPreviewUpdateInActivity() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateAllPreviews();
        }
    }

    private void notifyConfigChanged() {
        triggerPreviewUpdateInActivity();
        Intent intent = new Intent("com.mahadi.gesturelauncher.CONFIG_CHANGED");
        intent.setPackage(requireContext().getPackageName());
        requireContext().sendBroadcast(intent);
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
            tv.setText(pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)) + "\n(" + packageName + ")");
        } catch (Exception e) {
            tv.setText("App: " + packageName);
        }
    }

    private void openAppPickerDialog(final String preferenceKey) {
        final Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout rootLayout = new LinearLayout(requireContext());
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor("#121824"));
        rootLayout.setPadding(32, 40, 32, 40);

        TextView titleTv = new TextView(requireContext());
        titleTv.setText("Choose Application Target");
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(18);
        titleTv.setPadding(0, 0, 0, 24);
        titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
        rootLayout.addView(titleTv);

        final ProgressBar progressBar = new ProgressBar(requireContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setIndeterminate(true);
        rootLayout.addView(progressBar);

        final ListView listView = new ListView(requireContext());
        listView.setDivider(new ColorDrawable(Color.parseColor("#243146")));
        listView.setDividerHeight(1);
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        rootLayout.addView(listView);

        dialog.setContentView(rootLayout);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, (int) (getResources().getDisplayMetrics().heightPixels * 0.72));
        dialog.getWindow().setGravity(Gravity.BOTTOM);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#121824")));
        dialog.show();

        new Thread(() -> {
            final java.util.ArrayList<MainActivity.AppInfo> apps = new java.util.ArrayList<>();
            PackageManager pm = requireContext().getPackageManager();
            Intent queryIntent = new Intent(Intent.ACTION_MAIN, null);
            queryIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> resolves = pm.queryIntentActivities(queryIntent, 0);

            resolves.sort((r1, r2) -> r1.loadLabel(pm).toString().compareToIgnoreCase(r2.loadLabel(pm).toString()));

            for (ResolveInfo ri : resolves) {
                String name = ri.loadLabel(pm).toString();
                String pkg = ri.activityInfo.packageName;
                android.graphics.drawable.Drawable icon = ri.loadIcon(pm);
                apps.add(new MainActivity.AppInfo(name, pkg, icon));
            }

            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                listView.setAdapter(new android.widget.BaseAdapter() {
                    @Override
                    public int getCount() {
                        return apps.size();
                    }
                    @Override
                    public Object getItem(int position) {
                        return apps.get(position);
                    }
                    @Override
                    public long getItemId(int position) {
                        return position;
                    }
                    @Override
                    public View getView(int position, View convertView, ViewGroup parent) {
                        if (convertView == null) {
                            LinearLayout row = new LinearLayout(requireContext());
                            row.setOrientation(LinearLayout.HORIZONTAL);
                            row.setPadding(20, 24, 20, 24);
                            row.setGravity(Gravity.CENTER_VERTICAL);

                            android.widget.ImageView iv = new android.widget.ImageView(requireContext());
                            LinearLayout.LayoutParams ivParams = new LinearLayout.LayoutParams(96, 96);
                            ivParams.rightMargin = 28;
                            iv.setLayoutParams(ivParams);
                            row.addView(iv);

                            LinearLayout txts = new LinearLayout(requireContext());
                            txts.setOrientation(LinearLayout.VERTICAL);

                            TextView nameTv = new TextView(requireContext());
                            nameTv.setTextColor(Color.WHITE);
                            nameTv.setTextSize(14);
                            nameTv.setTypeface(null, android.graphics.Typeface.BOLD);
                            txts.addView(nameTv);

                            TextView pkgTv = new TextView(requireContext());
                            pkgTv.setTextColor(Color.parseColor("#94A3B8"));
                            pkgTv.setTextSize(11);
                            txts.addView(pkgTv);

                            row.addView(txts);
                            convertView = row;
                        }

                        MainActivity.AppInfo info = apps.get(position);
                        android.widget.ImageView iv = (android.widget.ImageView) ((ViewGroup) convertView).getChildAt(0);
                        LinearLayout txts = (LinearLayout) ((ViewGroup) convertView).getChildAt(1);
                        TextView nameTv = (TextView) txts.getChildAt(0);
                        TextView pkgTv = (TextView) txts.getChildAt(1);

                        iv.setImageDrawable(info.icon);
                        nameTv.setText(info.label);
                        pkgTv.setText(info.packageName);

                        return convertView;
                    }
                });

                listView.setOnItemClickListener((parent2, view2, position, id) -> {
                    MainActivity.AppInfo select = apps.get(position);
                    sharedPreferences.edit()
                            .putString(preferenceKey, select.packageName)
                            .apply();
                    updateAllAppLabels();
                    notifyConfigChanged();
                    dialog.dismiss();
                    Toast.makeText(requireContext(), "Assigned: " + select.label, Toast.LENGTH_SHORT).show();
                });
            });
        }).start();
    }
}
