package com.mahadi.gesturelauncher;

/**
 * Centralized SharedPreferences name, broadcast actions, and preference keys.
 * String values must remain unchanged to preserve existing user settings.
 */
public final class PrefsKeys {

    public static final String PREFS_NAME = "GestureLauncherPrefs";
    public static final String RUNNER_PREFS_NAME = "ShizukuRunnerPrefs";
    public static final String ACTION_CONFIG_CHANGED = "com.mahadi.gesturelauncher.CONFIG_CHANGED";

    // App-level flags
    public static final String KEY_MASTER_ENABLED = "master_enabled";
    public static final String KEY_THEME_AUTO = "theme_auto";
    public static final String KEY_DARK_THEME = "dark_theme";
    public static final String KEY_BATTERY_PROMPT_SHOWN = "battery_prompt_shown";
    public static final String KEY_QUICK_NOTE_TEXT = "quick_note_text";
    public static final String KEY_ADDITIONAL_RUNNER_PREFIX = "additional_runner_cmd_";

    // Zone master status keys
    public static final String KEY_BOTTOM_ENABLED = "bottom_enabled";
    public static final String KEY_TOP_ENABLED = "top_enabled";
    public static final String KEY_LEFT_ENABLED = "left_enabled";
    public static final String KEY_RIGHT_ENABLED = "right_enabled";

    // Bottom threshold geometry keys
    public static final String KEY_BOTTOM_THRESHOLD_TOP = "bottom_threshold_top";
    public static final String KEY_BOTTOM_THRESHOLD_LEFT = "bottom_threshold_left";
    public static final String KEY_BOTTOM_THRESHOLD_RIGHT = "bottom_threshold_right";

    // Top threshold geometry keys
    public static final String KEY_TOP_THRESHOLD_HEIGHT = "top_threshold_height";
    public static final String KEY_TOP_THRESHOLD_LEFT = "top_threshold_left";
    public static final String KEY_TOP_THRESHOLD_RIGHT = "top_threshold_right";

    // Left Edge geometry keys
    public static final String KEY_LEFT_WIDTH = "left_edge_width";
    public static final String KEY_LEFT_VERTICAL_OFFSET = "left_edge_vertical_offset";
    public static final String KEY_LEFT_TOP_INSET = "left_edge_top_inset";
    public static final String KEY_LEFT_BOTTOM_INSET = "left_edge_bottom_inset";

    // Right Edge geometry keys
    public static final String KEY_RIGHT_WIDTH = "right_edge_width";
    public static final String KEY_RIGHT_VERTICAL_OFFSET = "right_edge_vertical_offset";
    public static final String KEY_RIGHT_TOP_INSET = "right_edge_top_inset";
    public static final String KEY_RIGHT_BOTTOM_INSET = "right_edge_bottom_inset";

    // Bottom Delay configurations
    public static final String KEY_BOTTOM_DELAY_LONG_PRESS = "bottom_delay_long_press";
    public static final String KEY_BOTTOM_DELAY_SINGLE_TAP = "bottom_delay_single_tap";
    public static final String KEY_BOTTOM_DELAY_DOUBLE_TAP_WINDOW = "bottom_delay_double_tap_window";

    // Top Delay configurations
    public static final String KEY_TOP_DELAY_LONG_PRESS = "top_delay_long_press";
    public static final String KEY_TOP_DELAY_SINGLE_TAP = "top_delay_single_tap";
    public static final String KEY_TOP_DELAY_DOUBLE_TAP_WINDOW = "top_delay_double_tap_window";

    // Left Edge Delay configurations
    public static final String KEY_LEFT_DELAY_LONG_PRESS = "left_delay_long_press";
    public static final String KEY_LEFT_DELAY_SINGLE_TAP = "left_delay_single_tap";
    public static final String KEY_LEFT_DELAY_DOUBLE_TAP_WINDOW = "left_delay_double_tap_window";

    // Right Edge Delay configurations
    public static final String KEY_RIGHT_DELAY_LONG_PRESS = "right_delay_long_press";
    public static final String KEY_RIGHT_DELAY_SINGLE_TAP = "right_delay_single_tap";
    public static final String KEY_RIGHT_DELAY_DOUBLE_TAP_WINDOW = "right_delay_double_tap_window";

    // Bottom Action Keys
    public static final String KEY_BOTTOM_ACTION_SINGLE_TAP = "bottom_action_single_tap";
    public static final String KEY_BOTTOM_ACTION_DOUBLE_TAP = "bottom_action_double_tap";
    public static final String KEY_BOTTOM_ACTION_LONG_PRESS = "bottom_action_long_press";
    public static final String KEY_BOTTOM_ACTION_SWIPE_LEFT = "bottom_action_swipe_left";
    public static final String KEY_BOTTOM_ACTION_SWIPE_RIGHT = "bottom_action_swipe_right";

    // Top Action Keys
    public static final String KEY_TOP_ACTION_SINGLE_TAP = "top_action_single_tap";
    public static final String KEY_TOP_ACTION_DOUBLE_TAP = "top_action_double_tap";
    public static final String KEY_TOP_ACTION_LONG_PRESS = "top_action_long_press";
    public static final String KEY_TOP_ACTION_SWIPE_LEFT = "top_action_swipe_left";
    public static final String KEY_TOP_ACTION_SWIPE_RIGHT = "top_action_swipe_right";

    // Left Edge Action Keys
    public static final String KEY_LEFT_ACTION_SINGLE_TAP = "left_action_single_tap";
    public static final String KEY_LEFT_ACTION_DOUBLE_TAP = "left_action_double_tap";
    public static final String KEY_LEFT_ACTION_LONG_PRESS = "left_action_long_press";
    public static final String KEY_LEFT_ACTION_SWIPE_LEFT = "left_action_swipe_left";
    public static final String KEY_LEFT_ACTION_SWIPE_RIGHT = "left_action_swipe_right";
    public static final String KEY_LEFT_ACTION_SWIPE_UP = "left_action_swipe_up";
    public static final String KEY_LEFT_ACTION_SWIPE_DOWN = "left_action_swipe_down";

    // Right Edge Action Keys
    public static final String KEY_RIGHT_ACTION_SINGLE_TAP = "right_action_single_tap";
    public static final String KEY_RIGHT_ACTION_DOUBLE_TAP = "right_action_double_tap";
    public static final String KEY_RIGHT_ACTION_LONG_PRESS = "right_action_long_press";
    public static final String KEY_RIGHT_ACTION_SWIPE_LEFT = "right_action_swipe_left";
    public static final String KEY_RIGHT_ACTION_SWIPE_RIGHT = "right_action_swipe_right";
    public static final String KEY_RIGHT_ACTION_SWIPE_UP = "right_action_swipe_up";
    public static final String KEY_RIGHT_ACTION_SWIPE_DOWN = "right_action_swipe_down";

    // Bottom Target App Package keys
    public static final String KEY_BOTTOM_PACKAGE_SINGLE_TAP = "bottom_package_single_tap";
    public static final String KEY_BOTTOM_PACKAGE_DOUBLE_TAP = "bottom_package_double_tap";
    public static final String KEY_BOTTOM_PACKAGE_LONG_PRESS = "bottom_package_long_press";

    // Top Target App Package keys
    public static final String KEY_TOP_PACKAGE_SINGLE_TAP = "top_package_single_tap";
    public static final String KEY_TOP_PACKAGE_DOUBLE_TAP = "top_package_double_tap";
    public static final String KEY_TOP_PACKAGE_LONG_PRESS = "top_package_long_press";

    // Left Edge Target App Package keys
    public static final String KEY_LEFT_PACKAGE_SINGLE_TAP = "left_package_single_tap";
    public static final String KEY_LEFT_PACKAGE_DOUBLE_TAP = "left_package_double_tap";
    public static final String KEY_LEFT_PACKAGE_LONG_PRESS = "left_package_long_press";

    // Right Edge Target App Package keys
    public static final String KEY_RIGHT_PACKAGE_SINGLE_TAP = "right_package_single_tap";
    public static final String KEY_RIGHT_PACKAGE_DOUBLE_TAP = "right_package_double_tap";
    public static final String KEY_RIGHT_PACKAGE_LONG_PRESS = "right_package_long_press";

    private PrefsKeys() {}
}
