package com.mahadi.gesturelauncher;

public class RightEdgeFragment extends EdgeZoneBaseFragment {

    @Override
    protected String getZoneId() {
        return "right";
    }

    @Override
    protected String getZoneDisplayName() {
        return getString(R.string.nav_right_edge);
    }

    @Override
    protected String getKeyEnabled() {
        return MainActivity.KEY_RIGHT_ENABLED;
    }

    @Override
    protected String getKeyWidth() {
        return MainActivity.KEY_RIGHT_WIDTH;
    }

    @Override
    protected String getKeyVerticalOffset() {
        return MainActivity.KEY_RIGHT_VERTICAL_OFFSET;
    }

    @Override
    protected String getKeyTopInset() {
        return MainActivity.KEY_RIGHT_TOP_INSET;
    }

    @Override
    protected String getKeyBottomInset() {
        return MainActivity.KEY_RIGHT_BOTTOM_INSET;
    }

    @Override
    protected String getKeyDelaySingleTap() {
        return MainActivity.KEY_RIGHT_DELAY_SINGLE_TAP;
    }

    @Override
    protected String getKeyDelayDoubleTapWindow() {
        return MainActivity.KEY_RIGHT_DELAY_DOUBLE_TAP_WINDOW;
    }

    @Override
    protected String getKeyDelayLongPress() {
        return MainActivity.KEY_RIGHT_DELAY_LONG_PRESS;
    }

    @Override
    protected String getKeyActionSingleTap() {
        return MainActivity.KEY_RIGHT_ACTION_SINGLE_TAP;
    }

    @Override
    protected String getKeyActionDoubleTap() {
        return MainActivity.KEY_RIGHT_ACTION_DOUBLE_TAP;
    }

    @Override
    protected String getKeyActionLongPress() {
        return MainActivity.KEY_RIGHT_ACTION_LONG_PRESS;
    }

    @Override
    protected String getKeyActionSwipeLeft() {
        return MainActivity.KEY_RIGHT_ACTION_SWIPE_LEFT;
    }

    @Override
    protected String getKeyActionSwipeRight() {
        return MainActivity.KEY_RIGHT_ACTION_SWIPE_RIGHT;
    }

    @Override
    protected String getKeyActionSwipeUp() {
        return MainActivity.KEY_RIGHT_ACTION_SWIPE_UP;
    }

    @Override
    protected String getKeyActionSwipeDown() {
        return MainActivity.KEY_RIGHT_ACTION_SWIPE_DOWN;
    }

    @Override
    protected String getKeyPackageSingleTap() {
        return MainActivity.KEY_RIGHT_PACKAGE_SINGLE_TAP;
    }

    @Override
    protected String getKeyPackageDoubleTap() {
        return MainActivity.KEY_RIGHT_PACKAGE_DOUBLE_TAP;
    }

    @Override
    protected String getKeyPackageLongPress() {
        return MainActivity.KEY_RIGHT_PACKAGE_LONG_PRESS;
    }
}
