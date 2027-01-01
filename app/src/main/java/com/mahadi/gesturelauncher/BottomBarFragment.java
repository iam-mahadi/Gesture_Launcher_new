package com.mahadi.gesturelauncher;

public class BottomBarFragment extends HorizontalBarBaseFragment {

    @Override
    protected String getZoneId() {
        return "bottom";
    }

    @Override
    protected int getZoneDisplayNameRes() {
        return R.string.nav_bottom_bar;
    }

    @Override
    protected int getInterceptionTitleRes() {
        return R.string.section_bottom_bar_interception;
    }

    @Override
    protected int getRoutingTitleRes() {
        return R.string.section_bottom_gesture_routing;
    }

    @Override
    protected int getTimingTitleRes() {
        return R.string.section_bottom_recognition_timings;
    }

    @Override
    protected int getSwitchContentDescriptionRes() {
        return R.string.cd_enable_bottom_bar_interception;
    }

    @Override
    protected String getKeyEnabled() {
        return PrefsKeys.KEY_BOTTOM_ENABLED;
    }

    @Override
    protected String getKeyThresholdHeight() {
        return PrefsKeys.KEY_BOTTOM_THRESHOLD_TOP;
    }

    @Override
    protected String getKeyThresholdLeft() {
        return PrefsKeys.KEY_BOTTOM_THRESHOLD_LEFT;
    }

    @Override
    protected String getKeyThresholdRight() {
        return PrefsKeys.KEY_BOTTOM_THRESHOLD_RIGHT;
    }

    @Override
    protected String getKeyDelaySingleTap() {
        return PrefsKeys.KEY_BOTTOM_DELAY_SINGLE_TAP;
    }

    @Override
    protected String getKeyDelayDoubleTapWindow() {
        return PrefsKeys.KEY_BOTTOM_DELAY_DOUBLE_TAP_WINDOW;
    }

    @Override
    protected String getKeyDelayLongPress() {
        return PrefsKeys.KEY_BOTTOM_DELAY_LONG_PRESS;
    }

    @Override
    protected String getKeyActionSingleTap() {
        return PrefsKeys.KEY_BOTTOM_ACTION_SINGLE_TAP;
    }

    @Override
    protected String getKeyActionDoubleTap() {
        return PrefsKeys.KEY_BOTTOM_ACTION_DOUBLE_TAP;
    }

    @Override
    protected String getKeyActionLongPress() {
        return PrefsKeys.KEY_BOTTOM_ACTION_LONG_PRESS;
    }

    @Override
    protected String getKeyActionSwipeLeft() {
        return PrefsKeys.KEY_BOTTOM_ACTION_SWIPE_LEFT;
    }

    @Override
    protected String getKeyActionSwipeRight() {
        return PrefsKeys.KEY_BOTTOM_ACTION_SWIPE_RIGHT;
    }

    @Override
    protected String getDefaultActionSingleTap() {
        return "none_disabled";
    }

    @Override
    protected String getDefaultActionDoubleTap() {
        return "screenshot";
    }

    @Override
    protected String getDefaultActionLongPress() {
        return "launch_app";
    }

    @Override
    protected String getDefaultActionSwipeLeft() {
        return "volume_down";
    }

    @Override
    protected String getDefaultActionSwipeRight() {
        return "volume_up";
    }

    @Override
    protected String getKeyPackageSingleTap() {
        return PrefsKeys.KEY_BOTTOM_PACKAGE_SINGLE_TAP;
    }

    @Override
    protected String getKeyPackageDoubleTap() {
        return PrefsKeys.KEY_BOTTOM_PACKAGE_DOUBLE_TAP;
    }

    @Override
    protected String getKeyPackageLongPress() {
        return PrefsKeys.KEY_BOTTOM_PACKAGE_LONG_PRESS;
    }
}
