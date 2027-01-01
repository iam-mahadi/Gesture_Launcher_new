package com.mahadi.gesturelauncher;

public final class SliderUtils {

    public static final int SINGLE_TAP_OFFSET_MS = 50;
    public static final int SINGLE_TAP_MAX_PROGRESS = 350;

    public static final int DOUBLE_TAP_WINDOW_OFFSET_MS = 150;
    public static final int DOUBLE_TAP_WINDOW_MAX_PROGRESS = 350;

    public static final int LONG_PRESS_OFFSET_MS = 200;
    public static final int LONG_PRESS_MAX_PROGRESS = 1300;

    private SliderUtils() {}

    public static int clampProgress(int progress, int max) {
        if (max < 0) return 0;
        if (progress < 0) return 0;
        if (progress > max) return max;
        return progress;
    }

    public static float clampFloat(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    public static int delayMsToProgress(int delayMs, int offsetMs, int maxProgress) {
        return clampProgress(delayMs - offsetMs, maxProgress);
    }

    public static int progressToDelayMs(int progress, int offsetMs, int maxProgress) {
        return clampProgress(progress, maxProgress) + offsetMs;
    }
}
