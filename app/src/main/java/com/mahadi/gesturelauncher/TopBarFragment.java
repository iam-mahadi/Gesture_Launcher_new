package com.mahadi.gesturelauncher;

public class TopBarFragment extends HorizontalBarBaseFragment {

    @Override
    protected String getZoneId() {
        return "top";
    }

    @Override
    protected int getZoneDisplayNameRes() {
        return R.string.nav_top_bar;
    }

    @Override
    protected int getInterceptionTitleRes() {
        return R.string.section_top_bar_interception;
    }

    @Override
    protected int getRoutingTitleRes() {
        return R.string.section_top_gesture_routing;
    }

    @Override
    protected int getTimingTitleRes() {
        return R.string.section_top_recognition_timings;
    }

    @Override
    protected int getSwitchContentDescriptionRes() {
        return R.string.cd_enable_top_bar_interception;
    }

    @Override
    protected String getKeyEnabled() {
        return PrefsKeys.KEY_TOP_ENABLED;
    }

    @Override
    protected String getKeyThresholdHeight() {
        return PrefsKeys.KEY_TOP_THRESHOLD_HEIGHT;
    }

    @Override
    protected String getKeyThresholdLeft() {
        return PrefsKeys.KEY_TOP_THRESHOLD_LEFT;
    }

    @Override
    protected String getKeyThresholdRight() {
        return PrefsKeys.KEY_TOP_THRESHOLD_RIGHT;
    }

    @Override
    protected String getKeyDelaySingleTap() {
        return PrefsKeys.KEY_TOP_DELAY_SINGLE_TAP;
    }

    @Override
    protected String getKeyDelayDoubleTapWindow() {
        return PrefsKeys.KEY_TOP_DELAY_DOUBLE_TAP_WINDOW;
    }

    @Override
    protected String getKeyDelayLongPress() {
        return PrefsKeys.KEY_TOP_DELAY_LONG_PRESS;
    }

    @Override
    protected String getKeyActionSingleTap() {
        return PrefsKeys.KEY_TOP_ACTION_SINGLE_TAP;
    }

    @Override
    protected String getKeyActionDoubleTap() {
        return PrefsKeys.KEY_TOP_ACTION_DOUBLE_TAP;
    }

    @Override
    protected String getKeyActionLongPress() {
        return PrefsKeys.KEY_TOP_ACTION_LONG_PRESS;
    }

    @Override
    protected String getKeyActionSwipeLeft() {
        return PrefsKeys.KEY_TOP_ACTION_SWIPE_LEFT;
    }

    @Override
    protected String getKeyActionSwipeRight() {
        return PrefsKeys.KEY_TOP_ACTION_SWIPE_RIGHT;
    }

    @Override
    protected String getDefaultActionSingleTap() {
        return "none_disabled";
    }

    @Override
    protected String getDefaultActionDoubleTap() {
        return "notifications";
    }

    @Override
    protected String getDefaultActionLongPress() {
        return "none_disabled";
    }

    @Override
    protected String getDefaultActionSwipeLeft() {
        return "brightness_down";
    }

    @Override
    protected String getDefaultActionSwipeRight() {
        return "brightness_up";
    }

    @Override
    protected String getKeyPackageSingleTap() {
        return PrefsKeys.KEY_TOP_PACKAGE_SINGLE_TAP;
    }

    @Override
    protected String getKeyPackageDoubleTap() {
        return PrefsKeys.KEY_TOP_PACKAGE_DOUBLE_TAP;
    }

    @Override
    protected String getKeyPackageLongPress() {
        return PrefsKeys.KEY_TOP_PACKAGE_LONG_PRESS;
    }
}
