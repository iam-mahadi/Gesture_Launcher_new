package com.mahadi.gesturelauncher;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.WindowMetrics;
import android.view.accessibility.AccessibilityEvent;
import android.widget.EditText;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

public class NavbarAccessibilityService extends AccessibilityService {

    public static volatile boolean isRunning = false;

    private static final String TAG = "NavbarAccessibility";
    private static final String PREFS_NAME = PrefsKeys.PREFS_NAME;
    private static final String ACTION_CONFIG_CHANGED = PrefsKeys.ACTION_CONFIG_CHANGED;
    private static final int QUICK_NOTES_HEIGHT_DP = 360;
    private static final int QUICK_NOTES_BUBBLE_DP = 56;
    private static final int QUICK_NOTES_BUBBLE_MARGIN_X_DP = 16;

    private SharedPreferences sharedPreferences;

    // Master state configurations
    private boolean bottomEnabled = true;
    private boolean topEnabled = true;
    private boolean leftEnabled = false;
    private boolean rightEnabled = false;

    // Geometry thresholds
    private int bottomThresholdTop = 20;
    private int bottomThresholdLeft = 0;
    private int bottomThresholdRight = 0;

    private int topThresholdHeight = 20;
    private int topThresholdLeft = 0;
    private int topThresholdRight = 0;

    private int leftEdgeWidth = 20;
    private int leftEdgeVerticalOffset = 0;
    private int leftEdgeTopInset = 15;
    private int leftEdgeBottomInset = 15;

    private int rightEdgeWidth = 20;
    private int rightEdgeVerticalOffset = 0;
    private int rightEdgeTopInset = 15;
    private int rightEdgeBottomInset = 15;

    // Isolated Bottom Delays
    private int bottomDelayLongPress = 500;
    private int bottomDelaySingleTap = 250;
    private int bottomDelayDoubleTapWindow = 300;

    // Isolated Top Delays
    private int topDelayLongPress = 500;
    private int topDelaySingleTap = 250;
    private int topDelayDoubleTapWindow = 300;

    // Isolated Left Edge Delays
    private int leftDelayLongPress = 500;
    private int leftDelaySingleTap = 250;
    private int leftDelayDoubleTapWindow = 300;

    // Isolated Right Edge Delays
    private int rightDelayLongPress = 500;
    private int rightDelaySingleTap = 250;
    private int rightDelayDoubleTapWindow = 300;

    // Action strings
    private String bottomActionSingleTap = "none_disabled";
    private String bottomActionDoubleTap = "screenshot";
    private String bottomActionLongPress = "launch_app";
    private String bottomActionSwipeLeft = "volume_down";
    private String bottomActionSwipeRight = "volume_up";

    private String topActionSingleTap = "none_disabled";
    private String topActionDoubleTap = "notifications";
    private String topActionLongPress = "none_disabled";
    private String topActionSwipeLeft = "brightness_down";
    private String topActionSwipeRight = "brightness_up";

    private String leftActionSingleTap = "none_disabled";
    private String leftActionDoubleTap = "none_disabled";
    private String leftActionLongPress = "none_disabled";
    private String leftActionSwipeLeft = "none_disabled";
    private String leftActionSwipeRight = "none_disabled";
    private String leftActionSwipeUp = "none_disabled";
    private String leftActionSwipeDown = "none_disabled";

    private String rightActionSingleTap = "none_disabled";
    private String rightActionDoubleTap = "none_disabled";
    private String rightActionLongPress = "none_disabled";
    private String rightActionSwipeLeft = "none_disabled";
    private String rightActionSwipeRight = "none_disabled";
    private String rightActionSwipeUp = "none_disabled";
    private String rightActionSwipeDown = "none_disabled";

    // Target packages
    private String bottomPackageSingleTap = "com.android.chrome";
    private String bottomPackageDoubleTap = "com.android.chrome";
    private String bottomPackageLongPress = "com.android.chrome";

    private String topPackageSingleTap = "com.android.chrome";
    private String topPackageDoubleTap = "com.android.chrome";
    private String topPackageLongPress = "com.android.chrome";

    private String leftPackageSingleTap = "com.android.chrome";
    private String leftPackageDoubleTap = "com.android.chrome";
    private String leftPackageLongPress = "com.android.chrome";

    private String rightPackageSingleTap = "com.android.chrome";
    private String rightPackageDoubleTap = "com.android.chrome";
    private String rightPackageLongPress = "com.android.chrome";

    private int screenWidth = 0;
    private int screenHeight = 0;
    private float touchSlop = 0;

    // Touch Machine State variables
    private String touchedZone = "none";
    private float downX = 0;
    private float downY = 0;
    private long downTime = 0;
    private long lastUpTime = 0;
    private boolean isGesturePending = false;
    private boolean isLongPressTriggered = false;
    private String lastTappedZone = "none";

    private WindowManager windowManager;
    private View bottomOverlayView;
    private View topOverlayView;
    private View leftOverlayView;
    private View rightOverlayView;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable longPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (!"none".equals(touchedZone)) {
                isLongPressTriggered = true;
                performLongPressFeedback(touchedZone);
                triggerGestureAction(touchedZone, "long_press");
            }
        }
    };

    private String singleTapPendingZone = "none";
    private final Runnable singleTapRunnable = new Runnable() {
        @Override
        public void run() {
            if (!"none".equals(singleTapPendingZone)) {
                triggerGestureAction(singleTapPendingZone, "single_tap");
                singleTapPendingZone = "none";
                lastUpTime = 0;
                lastTappedZone = "none";
            }
        }
    };

    private boolean isConfigReceiverRegistered = false;

    private final BroadcastReceiver configReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && ACTION_CONFIG_CHANGED.equals(intent.getAction())) {
                loadConfiguration();
                updateOverlayViews();
            }
        }
    };

    private void registerConfigReceiver() {
        if (isConfigReceiverRegistered) return;
        try {
            IntentFilter filter = new IntentFilter(ACTION_CONFIG_CHANGED);
            ContextCompat.registerReceiver(this, configReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
            isConfigReceiverRegistered = true;
        } catch (Exception e) {
            Log.e(TAG, "Failed to register config receiver", e);
        }
    }

    private void unregisterConfigReceiver() {
        if (!isConfigReceiverRegistered) return;
        try {
            unregisterReceiver(configReceiver);
        } catch (Exception ignored) {
        } finally {
            isConfigReceiverRegistered = false;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        isRunning = true;
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadConfiguration();

        registerConfigReceiver();

        // Schedule keep-alive alarm
        KeepAliveReceiver.scheduleKeepAlive(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Keep service alive and re-schedule keep-alive
        isRunning = true;
        registerConfigReceiver();
        KeepAliveReceiver.scheduleKeepAlive(this);
        return START_STICKY;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        isRunning = true;
        registerConfigReceiver();

        try {
            AccessibilityServiceInfo info = getServiceInfo();
            if (info == null) {
                info = new AccessibilityServiceInfo();
            }
            info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED | AccessibilityEvent.TYPE_WINDOWS_CHANGED;
            info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
            info.notificationTimeout = 100L;
            info.flags |= AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
            setServiceInfo(info);
        } catch (Exception e) {
            Log.e(TAG, "Failed to update AccessibilityServiceInfo", e);
        }

        updateScreenDimensions();
        ViewConfiguration vc = ViewConfiguration.get(this);
        touchSlop = vc.getScaledTouchSlop();

        setupOverlayWindow();
    }

    private void updateScreenDimensions() {
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        screenHeight = metrics.heightPixels;
        screenWidth = metrics.widthPixels;
        if (windowManager == null) {
            windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        }
        if (windowManager != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowMetrics windowMetrics = windowManager.getCurrentWindowMetrics();
                    Rect bounds = windowMetrics.getBounds();
                    if (bounds.width() > 0 && bounds.height() > 0) {
                        screenWidth = bounds.width();
                        screenHeight = bounds.height();
                        return;
                    }
                }
                updateLegacyRealMetrics(windowManager);
            } catch (Exception e) {
                Log.w(TAG, "Unable to query window dimensions", e);
            }
        }
    }

    @SuppressWarnings("deprecation")
    private void updateLegacyRealMetrics(WindowManager wm) {
        DisplayMetrics realMetrics = new DisplayMetrics();
        android.view.Display display = wm.getDefaultDisplay();
        if (display != null) {
            display.getRealMetrics(realMetrics);
            if (realMetrics.widthPixels > 0 && realMetrics.heightPixels > 0) {
                screenWidth = realMetrics.widthPixels;
                screenHeight = realMetrics.heightPixels;
            }
        }
    }

    private void loadConfiguration() {
        if (sharedPreferences != null) {
            boolean masterEnabled = sharedPreferences.getBoolean(PrefsKeys.KEY_MASTER_ENABLED, true);
            bottomEnabled = masterEnabled && sharedPreferences.getBoolean(PrefsKeys.KEY_BOTTOM_ENABLED, true);
            topEnabled = masterEnabled && sharedPreferences.getBoolean(PrefsKeys.KEY_TOP_ENABLED, true);
            leftEnabled = masterEnabled && sharedPreferences.getBoolean(PrefsKeys.KEY_LEFT_ENABLED, false);
            rightEnabled = masterEnabled && sharedPreferences.getBoolean(PrefsKeys.KEY_RIGHT_ENABLED, false);

            bottomThresholdTop = sharedPreferences.getInt(PrefsKeys.KEY_BOTTOM_THRESHOLD_TOP, 20);
            bottomThresholdLeft = sharedPreferences.getInt(PrefsKeys.KEY_BOTTOM_THRESHOLD_LEFT, 0);
            bottomThresholdRight = sharedPreferences.getInt(PrefsKeys.KEY_BOTTOM_THRESHOLD_RIGHT, 0);

            topThresholdHeight = sharedPreferences.getInt(PrefsKeys.KEY_TOP_THRESHOLD_HEIGHT, 20);
            topThresholdLeft = sharedPreferences.getInt(PrefsKeys.KEY_TOP_THRESHOLD_LEFT, 0);
            topThresholdRight = sharedPreferences.getInt(PrefsKeys.KEY_TOP_THRESHOLD_RIGHT, 0);

            leftEdgeWidth = sharedPreferences.getInt(PrefsKeys.KEY_LEFT_WIDTH, 20);
            leftEdgeVerticalOffset = sharedPreferences.getInt(PrefsKeys.KEY_LEFT_VERTICAL_OFFSET, 0);
            leftEdgeTopInset = sharedPreferences.getInt(PrefsKeys.KEY_LEFT_TOP_INSET, 15);
            leftEdgeBottomInset = sharedPreferences.getInt(PrefsKeys.KEY_LEFT_BOTTOM_INSET, 15);

            rightEdgeWidth = sharedPreferences.getInt(PrefsKeys.KEY_RIGHT_WIDTH, 20);
            rightEdgeVerticalOffset = sharedPreferences.getInt(PrefsKeys.KEY_RIGHT_VERTICAL_OFFSET, 0);
            rightEdgeTopInset = sharedPreferences.getInt(PrefsKeys.KEY_RIGHT_TOP_INSET, 15);
            rightEdgeBottomInset = sharedPreferences.getInt(PrefsKeys.KEY_RIGHT_BOTTOM_INSET, 15);

            // Separate bottom delays load
            bottomDelaySingleTap = sharedPreferences.getInt(PrefsKeys.KEY_BOTTOM_DELAY_SINGLE_TAP, 250);
            bottomDelayDoubleTapWindow = sharedPreferences.getInt(PrefsKeys.KEY_BOTTOM_DELAY_DOUBLE_TAP_WINDOW, 300);
            bottomDelayLongPress = sharedPreferences.getInt(PrefsKeys.KEY_BOTTOM_DELAY_LONG_PRESS, 500);

            // Separate top delays load
            topDelaySingleTap = sharedPreferences.getInt(PrefsKeys.KEY_TOP_DELAY_SINGLE_TAP, 250);
            topDelayDoubleTapWindow = sharedPreferences.getInt(PrefsKeys.KEY_TOP_DELAY_DOUBLE_TAP_WINDOW, 300);
            topDelayLongPress = sharedPreferences.getInt(PrefsKeys.KEY_TOP_DELAY_LONG_PRESS, 500);

            // Separate left edge delays load
            leftDelaySingleTap = sharedPreferences.getInt(PrefsKeys.KEY_LEFT_DELAY_SINGLE_TAP, 250);
            leftDelayDoubleTapWindow = sharedPreferences.getInt(PrefsKeys.KEY_LEFT_DELAY_DOUBLE_TAP_WINDOW, 300);
            leftDelayLongPress = sharedPreferences.getInt(PrefsKeys.KEY_LEFT_DELAY_LONG_PRESS, 500);

            // Separate right edge delays load
            rightDelaySingleTap = sharedPreferences.getInt(PrefsKeys.KEY_RIGHT_DELAY_SINGLE_TAP, 250);
            rightDelayDoubleTapWindow = sharedPreferences.getInt(PrefsKeys.KEY_RIGHT_DELAY_DOUBLE_TAP_WINDOW, 300);
            rightDelayLongPress = sharedPreferences.getInt(PrefsKeys.KEY_RIGHT_DELAY_LONG_PRESS, 500);

            bottomActionSingleTap = sharedPreferences.getString(PrefsKeys.KEY_BOTTOM_ACTION_SINGLE_TAP, "none_disabled");
            bottomActionDoubleTap = sharedPreferences.getString(PrefsKeys.KEY_BOTTOM_ACTION_DOUBLE_TAP, "screenshot");
            bottomActionLongPress = sharedPreferences.getString(PrefsKeys.KEY_BOTTOM_ACTION_LONG_PRESS, "launch_app");
            bottomActionSwipeLeft = sharedPreferences.getString(PrefsKeys.KEY_BOTTOM_ACTION_SWIPE_LEFT, "volume_down");
            bottomActionSwipeRight = sharedPreferences.getString(PrefsKeys.KEY_BOTTOM_ACTION_SWIPE_RIGHT, "volume_up");

            topActionSingleTap = sharedPreferences.getString(PrefsKeys.KEY_TOP_ACTION_SINGLE_TAP, "none_disabled");
            topActionDoubleTap = sharedPreferences.getString(PrefsKeys.KEY_TOP_ACTION_DOUBLE_TAP, "notifications");
            topActionLongPress = sharedPreferences.getString(PrefsKeys.KEY_TOP_ACTION_LONG_PRESS, "none_disabled");
            topActionSwipeLeft = sharedPreferences.getString(PrefsKeys.KEY_TOP_ACTION_SWIPE_LEFT, "brightness_down");
            topActionSwipeRight = sharedPreferences.getString(PrefsKeys.KEY_TOP_ACTION_SWIPE_RIGHT, "brightness_up");

            leftActionSingleTap = sharedPreferences.getString(PrefsKeys.KEY_LEFT_ACTION_SINGLE_TAP, "none_disabled");
            leftActionDoubleTap = sharedPreferences.getString(PrefsKeys.KEY_LEFT_ACTION_DOUBLE_TAP, "none_disabled");
            leftActionLongPress = sharedPreferences.getString(PrefsKeys.KEY_LEFT_ACTION_LONG_PRESS, "none_disabled");
            leftActionSwipeLeft = sharedPreferences.getString(PrefsKeys.KEY_LEFT_ACTION_SWIPE_LEFT, "none_disabled");
            leftActionSwipeRight = sharedPreferences.getString(PrefsKeys.KEY_LEFT_ACTION_SWIPE_RIGHT, "none_disabled");
            leftActionSwipeUp = sharedPreferences.getString(PrefsKeys.KEY_LEFT_ACTION_SWIPE_UP, "none_disabled");
            leftActionSwipeDown = sharedPreferences.getString(PrefsKeys.KEY_LEFT_ACTION_SWIPE_DOWN, "none_disabled");

            rightActionSingleTap = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_ACTION_SINGLE_TAP, "none_disabled");
            rightActionDoubleTap = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_ACTION_DOUBLE_TAP, "none_disabled");
            rightActionLongPress = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_ACTION_LONG_PRESS, "none_disabled");
            rightActionSwipeLeft = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_ACTION_SWIPE_LEFT, "none_disabled");
            rightActionSwipeRight = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_ACTION_SWIPE_RIGHT, "none_disabled");
            rightActionSwipeUp = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_ACTION_SWIPE_UP, "none_disabled");
            rightActionSwipeDown = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_ACTION_SWIPE_DOWN, "none_disabled");

            String fallback = "com.android.chrome";
            bottomPackageSingleTap = sharedPreferences.getString(PrefsKeys.KEY_BOTTOM_PACKAGE_SINGLE_TAP, fallback);
            bottomPackageDoubleTap = sharedPreferences.getString(PrefsKeys.KEY_BOTTOM_PACKAGE_DOUBLE_TAP, fallback);
            bottomPackageLongPress = sharedPreferences.getString(PrefsKeys.KEY_BOTTOM_PACKAGE_LONG_PRESS, fallback);

            topPackageSingleTap = sharedPreferences.getString(PrefsKeys.KEY_TOP_PACKAGE_SINGLE_TAP, fallback);
            topPackageDoubleTap = sharedPreferences.getString(PrefsKeys.KEY_TOP_PACKAGE_DOUBLE_TAP, fallback);
            topPackageLongPress = sharedPreferences.getString(PrefsKeys.KEY_TOP_PACKAGE_LONG_PRESS, fallback);

            leftPackageSingleTap = sharedPreferences.getString(PrefsKeys.KEY_LEFT_PACKAGE_SINGLE_TAP, fallback);
            leftPackageDoubleTap = sharedPreferences.getString(PrefsKeys.KEY_LEFT_PACKAGE_DOUBLE_TAP, fallback);
            leftPackageLongPress = sharedPreferences.getString(PrefsKeys.KEY_LEFT_PACKAGE_LONG_PRESS, fallback);

            rightPackageSingleTap = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_PACKAGE_SINGLE_TAP, fallback);
            rightPackageDoubleTap = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_PACKAGE_DOUBLE_TAP, fallback);
            rightPackageLongPress = sharedPreferences.getString(PrefsKeys.KEY_RIGHT_PACKAGE_LONG_PRESS, fallback);
        }
    }

    private void setupOverlayWindow() {
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (windowManager == null) return;

        removeOverlaysIfAttached();

        bottomOverlayView = new View(this);
        bottomOverlayView.setOnTouchListener((v, event) -> onOverlayTouchEvent("bottom", event));

        topOverlayView = new View(this);
        topOverlayView.setOnTouchListener((v, event) -> onOverlayTouchEvent("top", event));

        leftOverlayView = new View(this);
        leftOverlayView.setOnTouchListener((v, event) -> onOverlayTouchEvent("left", event));

        rightOverlayView = new View(this);
        rightOverlayView.setOnTouchListener((v, event) -> onOverlayTouchEvent("right", event));

        attachOverlays();
    }

    private void attachOverlays() {
        if (windowManager == null) return;

        attachSingleOverlay(bottomOverlayView, "bottom");
        attachSingleOverlay(topOverlayView, "top");
        attachSingleOverlay(leftOverlayView, "left");
        attachSingleOverlay(rightOverlayView, "right");
    }

    private void attachSingleOverlay(View view, String zone) {
        if (view == null || windowManager == null) return;
        try {
            WindowManager.LayoutParams params = getOverlayParams(zone);
            windowManager.addView(view, params);
        } catch (Exception e) {
            Log.e(TAG, "Failed to add gesture overlay view", e);
        }
    }

    private void removeOverlaysIfAttached() {
        if (windowManager == null) return;

        removeSingleOverlay(bottomOverlayView);
        removeSingleOverlay(topOverlayView);
        removeSingleOverlay(leftOverlayView);
        removeSingleOverlay(rightOverlayView);
    }

    private void removeSingleOverlay(View view) {
        if (view != null && view.isAttachedToWindow()) {
            try {
                windowManager.removeView(view);
            } catch (Exception ignored) {}
        }
    }

    private WindowManager.LayoutParams getOverlayParams(String zone) {
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;

        int width;
        int height;
        int x;
        int y = 0;
        int gravity;

        if ("bottom".equals(zone) || "top".equals(zone)) {
            boolean enabled = "bottom".equals(zone) ? bottomEnabled : topEnabled;
            int heightProgress = "bottom".equals(zone) ? bottomThresholdTop : topThresholdHeight;
            int leftPercent = "bottom".equals(zone) ? bottomThresholdLeft : topThresholdLeft;
            int rightPercent = "bottom".equals(zone) ? bottomThresholdRight : topThresholdRight;
            gravity = ("bottom".equals(zone) ? android.view.Gravity.BOTTOM : android.view.Gravity.TOP)
                    | android.view.Gravity.LEFT;

            if (!enabled) {
                width = 1;
                height = 1;
                x = 0;
                flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            } else {
                float heightPercent = heightProgress / 10.0f;
                height = Math.round(screenHeight * (heightPercent / 100.0f));
                int minHeightPx = dpToPx(1f);
                if (height < minHeightPx) height = minHeightPx;

                int leftMargin = Math.round(screenWidth * (leftPercent / 100.0f));
                int rightMargin = Math.round(screenWidth * (rightPercent / 100.0f));
                width = screenWidth - leftMargin - rightMargin;
                int minWidthPx = dpToPx(1f);
                if (width < minWidthPx) width = minWidthPx;
                x = leftMargin;
            }
        } else {
            boolean isLeft = "left".equals(zone);
            boolean enabled = isLeft ? leftEnabled : rightEnabled;
            int widthProgress = isLeft ? leftEdgeWidth : rightEdgeWidth;
            int verticalOffsetPercent = isLeft ? leftEdgeVerticalOffset : rightEdgeVerticalOffset;
            int topInsetPercent = isLeft ? leftEdgeTopInset : rightEdgeTopInset;
            int bottomInsetPercent = isLeft ? leftEdgeBottomInset : rightEdgeBottomInset;
            gravity = android.view.Gravity.TOP | android.view.Gravity.LEFT;

            if (!enabled) {
                width = 1;
                height = 1;
                x = 0;
                y = 0;
                flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            } else {
                float widthPercent = widthProgress / 10.0f;
                width = Math.round(screenWidth * (widthPercent / 100.0f));
                int minWidthPx = dpToPx(1f);
                if (width < minWidthPx) width = minWidthPx;

                int baseTop = Math.round(screenHeight * (topInsetPercent / 100.0f));
                int baseBottom = Math.round(screenHeight * (1.0f - (bottomInsetPercent / 100.0f)));
                height = baseBottom - baseTop;
                int minHeightPx = dpToPx(20f);
                if (height < minHeightPx) height = minHeightPx;
                if (height > screenHeight) height = screenHeight;

                int offsetPx = Math.round(screenHeight * (verticalOffsetPercent / 100.0f));
                y = baseTop + offsetPx;
                if (y < 0) y = 0;
                if (y + height > screenHeight) {
                    y = Math.max(0, screenHeight - height);
                }

                x = isLeft ? 0 : Math.max(0, screenWidth - width);
            }
        }

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                width,
                height,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                flags,
                android.graphics.PixelFormat.TRANSLUCENT
        );
        params.gravity = gravity;
        params.x = x;
        params.y = y;

        return params;
    }

    private void updateOverlayViews() {
        if (windowManager == null) {
            windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        }
        if (windowManager == null) return;
        if (screenWidth <= 0 || screenHeight <= 0) {
            updateScreenDimensions();
        }

        updateSingleOverlayView(bottomOverlayView, "bottom");
        updateSingleOverlayView(topOverlayView, "top");
        updateSingleOverlayView(leftOverlayView, "left");
        updateSingleOverlayView(rightOverlayView, "right");
    }

    private void updateSingleOverlayView(View view, String zone) {
        if (view == null || windowManager == null) return;
        try {
            WindowManager.LayoutParams params = getOverlayParams(zone);
            if (view.isAttachedToWindow()) {
                windowManager.updateViewLayout(view, params);
            } else {
                windowManager.addView(view, params);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to update overlay layout geometry", e);
        }
    }

    private boolean isZoneEnabled(String zone) {
        if ("bottom".equals(zone)) return bottomEnabled;
        if ("top".equals(zone)) return topEnabled;
        if ("left".equals(zone)) return leftEnabled;
        if ("right".equals(zone)) return rightEnabled;
        return false;
    }

    private View getOverlayViewForZone(String zone) {
        if ("bottom".equals(zone)) return bottomOverlayView;
        if ("top".equals(zone)) return topOverlayView;
        if ("left".equals(zone)) return leftOverlayView;
        if ("right".equals(zone)) return rightOverlayView;
        return null;
    }

    private int getSingleTapDelayForZone(String zone) {
        if ("bottom".equals(zone)) return bottomDelaySingleTap;
        if ("top".equals(zone)) return topDelaySingleTap;
        if ("left".equals(zone)) return leftDelaySingleTap;
        return rightDelaySingleTap;
    }

    private int getDoubleTapWindowForZone(String zone) {
        if ("bottom".equals(zone)) return bottomDelayDoubleTapWindow;
        if ("top".equals(zone)) return topDelayDoubleTapWindow;
        if ("left".equals(zone)) return leftDelayDoubleTapWindow;
        return rightDelayDoubleTapWindow;
    }

    private int getLongPressDelayForZone(String zone) {
        if ("bottom".equals(zone)) return bottomDelayLongPress;
        if ("top".equals(zone)) return topDelayLongPress;
        if ("left".equals(zone)) return leftDelayLongPress;
        return rightDelayLongPress;
    }

    private String getLongPressActionForZone(String zone) {
        if ("bottom".equals(zone)) return bottomActionLongPress;
        if ("top".equals(zone)) return topActionLongPress;
        if ("left".equals(zone)) return leftActionLongPress;
        return rightActionLongPress;
    }

    private boolean isTouchInsideActiveZone(String zone, View zoneView, float x, float y) {
        if (zoneView == null || !zoneView.isAttachedToWindow()) return false;
        int viewW = zoneView.getWidth();
        int viewH = zoneView.getHeight();
        if (viewW <= 1 || viewH <= 1) return false;
        return x >= 0f && x <= viewW && y >= 0f && y <= viewH;
    }

    private boolean onOverlayTouchEvent(final String zone, MotionEvent event) {
        if (screenHeight <= 0 || screenWidth <= 0) {
            updateScreenDimensions();
        }

        // Zone-level master bypass instantly ignoring Touch Calculations if zone is disabled
        if (!isZoneEnabled(zone)) {
            cancelPendingGesture();
            return false;
        }

        int action = event.getActionMasked();
        float x = event.getX();
        float y = event.getY();

        // Strict boundary check so touches outside active zone return false (TalkBack-safe)
        View zoneView = getOverlayViewForZone(zone);
        if (action == MotionEvent.ACTION_DOWN && !isTouchInsideActiveZone(zone, zoneView, x, y)) {
            return false;
        }

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                touchedZone = zone;
                triggerGlow(zone);
                downX = x;
                downY = y;
                downTime = System.currentTimeMillis();
                isGesturePending = true;
                isLongPressTriggered = false;

                String lpAction = getLongPressActionForZone(zone);
                int currentLpDelay = getLongPressDelayForZone(zone);
                if (!"none_disabled".equals(lpAction)) {
                    handler.removeCallbacks(longPressRunnable);
                    handler.postDelayed(longPressRunnable, currentLpDelay);
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (isGesturePending && zone.equals(touchedZone)) {
                    float moveDeltaX = Math.abs(x - downX);
                    float moveDeltaY = Math.abs(y - downY);

                    if (moveDeltaX > touchSlop * 2 || moveDeltaY > touchSlop * 2) {
                        handler.removeCallbacks(longPressRunnable);
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
                handler.removeCallbacks(longPressRunnable);
                if (isGesturePending && zone.equals(touchedZone)) {
                    isGesturePending = false;

                    if (isLongPressTriggered) {
                        touchedZone = "none";
                        break;
                    }

                    long now = System.currentTimeMillis();
                    float deltaX = x - downX;
                    float deltaY = y - downY;
                    long duration = now - downTime;

                    int currentSingleTapDelay = getSingleTapDelayForZone(touchedZone);
                    int currentDoubleTapWindow = getDoubleTapWindowForZone(touchedZone);
                    int currentLongPressDelay = getLongPressDelayForZone(touchedZone);

                    float horizontalSwipeThreshold = ("left".equals(touchedZone) || "right".equals(touchedZone))
                            ? dpToPx(32f)
                            : dpToPx(40f);
                    float verticalSwipeThreshold = dpToPx(40f);

                    if (Math.abs(deltaX) >= horizontalSwipeThreshold && Math.abs(deltaX) > Math.abs(deltaY)) {
                        if (deltaX > 0) {
                            triggerGestureAction(touchedZone, "swipe_right");
                        } else {
                            triggerGestureAction(touchedZone, "swipe_left");
                        }
                        lastUpTime = 0;
                        lastTappedZone = "none";
                    } else if (Math.abs(deltaY) >= verticalSwipeThreshold && Math.abs(deltaY) > Math.abs(deltaX)) {
                        if ("top".equals(touchedZone) && deltaY > 0) {
                            performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS);
                        } else if ("left".equals(touchedZone) || "right".equals(touchedZone)) {
                            triggerGestureAction(touchedZone, deltaY < 0 ? "swipe_up" : "swipe_down");
                        }
                        lastUpTime = 0;
                        lastTappedZone = "none";
                    } else if (duration < currentLongPressDelay) {
                        if (now - lastUpTime <= currentDoubleTapWindow && touchedZone.equals(lastTappedZone)) {
                            handler.removeCallbacks(singleTapRunnable);
                            singleTapPendingZone = "none";
                            triggerGestureAction(touchedZone, "double_tap");
                            lastUpTime = 0;
                            lastTappedZone = "none";
                        } else {
                            lastUpTime = now;
                            lastTappedZone = touchedZone;
                            handler.removeCallbacks(singleTapRunnable);
                            singleTapPendingZone = touchedZone;
                            handler.postDelayed(singleTapRunnable, currentSingleTapDelay);
                        }
                    }
                }
                touchedZone = "none";
                break;

            case MotionEvent.ACTION_CANCEL:
                cancelPendingGesture();
                break;
        }

        return isGesturePending;
    }

    private void cancelPendingGesture() {
        handler.removeCallbacks(longPressRunnable);
        handler.removeCallbacks(singleTapRunnable);
        isGesturePending = false;
        isLongPressTriggered = false;
        touchedZone = "none";
        singleTapPendingZone = "none";
    }

    private void triggerGestureAction(String zone, String gesture) {
        String actionToExecute = "none_disabled";
        String targetPkg = "";

        if ("bottom".equals(zone)) {
            if ("single_tap".equals(gesture)) {
                actionToExecute = bottomActionSingleTap;
                targetPkg = bottomPackageSingleTap;
            } else if ("double_tap".equals(gesture)) {
                actionToExecute = bottomActionDoubleTap;
                targetPkg = bottomPackageDoubleTap;
            } else if ("long_press".equals(gesture)) {
                actionToExecute = bottomActionLongPress;
                targetPkg = bottomPackageLongPress;
            } else if ("swipe_left".equals(gesture)) {
                actionToExecute = bottomActionSwipeLeft;
            } else if ("swipe_right".equals(gesture)) {
                actionToExecute = bottomActionSwipeRight;
            }
        } else if ("top".equals(zone)) {
            if ("single_tap".equals(gesture)) {
                actionToExecute = topActionSingleTap;
                targetPkg = topPackageSingleTap;
            } else if ("double_tap".equals(gesture)) {
                actionToExecute = topActionDoubleTap;
                targetPkg = topPackageDoubleTap;
            } else if ("long_press".equals(gesture)) {
                actionToExecute = topActionLongPress;
                targetPkg = topPackageLongPress;
            } else if ("swipe_left".equals(gesture)) {
                actionToExecute = topActionSwipeLeft;
            } else if ("swipe_right".equals(gesture)) {
                actionToExecute = topActionSwipeRight;
            }
        } else if ("left".equals(zone)) {
            if ("single_tap".equals(gesture)) {
                actionToExecute = leftActionSingleTap;
                targetPkg = leftPackageSingleTap;
            } else if ("double_tap".equals(gesture)) {
                actionToExecute = leftActionDoubleTap;
                targetPkg = leftPackageDoubleTap;
            } else if ("long_press".equals(gesture)) {
                actionToExecute = leftActionLongPress;
                targetPkg = leftPackageLongPress;
            } else if ("swipe_left".equals(gesture)) {
                actionToExecute = leftActionSwipeLeft;
            } else if ("swipe_right".equals(gesture)) {
                actionToExecute = leftActionSwipeRight;
            } else if ("swipe_up".equals(gesture)) {
                actionToExecute = leftActionSwipeUp;
            } else if ("swipe_down".equals(gesture)) {
                actionToExecute = leftActionSwipeDown;
            }
        } else if ("right".equals(zone)) {
            if ("single_tap".equals(gesture)) {
                actionToExecute = rightActionSingleTap;
                targetPkg = rightPackageSingleTap;
            } else if ("double_tap".equals(gesture)) {
                actionToExecute = rightActionDoubleTap;
                targetPkg = rightPackageDoubleTap;
            } else if ("long_press".equals(gesture)) {
                actionToExecute = rightActionLongPress;
                targetPkg = rightPackageLongPress;
            } else if ("swipe_left".equals(gesture)) {
                actionToExecute = rightActionSwipeLeft;
            } else if ("swipe_right".equals(gesture)) {
                actionToExecute = rightActionSwipeRight;
            } else if ("swipe_up".equals(gesture)) {
                actionToExecute = rightActionSwipeUp;
            } else if ("swipe_down".equals(gesture)) {
                actionToExecute = rightActionSwipeDown;
            }
        }

        if ("none_disabled".equals(actionToExecute)) {
            return;
        }

        if ("launch_app".equals(actionToExecute)) {
            launchTargetApp(targetPkg);
        } else if ("screenshot".equals(actionToExecute)) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT);
            } else {
                showToastOnMain(getString(R.string.toast_screenshot_requires_pie));
            }
        } else if ("notifications".equals(actionToExecute)) {
            performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS);
        } else if ("lock_screen".equals(actionToExecute)) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
            } else {
                showToastOnMain(getString(R.string.toast_lock_screen_requires_pie));
            }
        } else if ("volume_up".equals(actionToExecute)) {
            adjustSystemVolume(true);
        } else if ("volume_down".equals(actionToExecute)) {
            adjustSystemVolume(false);
        } else if ("brightness_up".equals(actionToExecute)) {
            adjustSystemBrightness(true);
        } else if ("brightness_down".equals(actionToExecute)) {
            adjustSystemBrightness(false);
        } else if ("screen_rotation_toggle".equals(actionToExecute)) {
            toggleScreenRotation();
        } else if ("quick_notes".equals(actionToExecute)) {
            handler.post(this::showQuickNotesPopup);
        } else if ("circle_to_search".equals(actionToExecute)) {
            handler.post(() -> CircleToSearchHelper.trigger(NavbarAccessibilityService.this));
        } else if (ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER.equals(actionToExecute)) {
            ShizukuRunnerManager.executeCommandForSlot(NavbarAccessibilityService.this, zone, gesture);
        }
    }

    private void launchTargetApp(final String pkg) {
        if (pkg == null || pkg.trim().isEmpty()) {
            showToastOnMain(getString(R.string.toast_target_app_not_configured));
            return;
        }
        handler.post(() -> {
            try {
                Intent launchIntent = getPackageManager().getLaunchIntentForPackage(pkg);
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launchIntent);
                } else {
                    Toast.makeText(NavbarAccessibilityService.this, getString(R.string.toast_launch_intent_not_found, pkg), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(NavbarAccessibilityService.this, getString(R.string.toast_generic_error, e.getMessage()), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void adjustSystemVolume(boolean increase) {
        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null) {
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                increase ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI
            );
        }
    }

    private void adjustSystemBrightness(boolean increase) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            if (Settings.System.canWrite(this)) {
                try {
                    int currentBr = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
                    int targetBr = increase ? Math.min(255, currentBr + 30) : Math.max(10, currentBr - 30);
                    Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, targetBr);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to adjust system brightness", e);
                }
            } else {
                showToastOnMain(getString(R.string.toast_write_settings_brightness_skipped));
            }
        }
    }

    private void showToastOnMain(final String message) {
        handler.post(() -> Toast.makeText(NavbarAccessibilityService.this, message, Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateScreenDimensions();
        updateOverlayViews();

        if (notesPopupView != null && notesPopupView.isAttachedToWindow() && quickNotesParams != null) {
            try {
                WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
                if (wm != null) {
                    if (!isQuickNotesMinimized) {
                        quickNotesParams.width = computeExpandedQuickNotesWidth(screenWidth);
                        quickNotesParams.height = dpToPx(QUICK_NOTES_HEIGHT_DP);
                        quickNotesParams.x = clampCenteredOffset(quickNotesParams.x, screenWidth, quickNotesParams.width);
                        quickNotesParams.y = clampCenteredOffset(quickNotesParams.y, screenHeight, quickNotesParams.height);
                    } else {
                        int bubbleSize = dpToPx(QUICK_NOTES_BUBBLE_DP);
                        quickNotesParams.y = clampTopOriginCoord(screenHeight / 3, screenHeight, bubbleSize);
                    }
                    wm.updateViewLayout(notesPopupView, quickNotesParams);
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to update quick notes popup layout on configuration change", e);
            }
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        int eventType = event.getEventType();
        if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            updateScreenDimensions();
            updateOverlayViews();
        }
    }

    private void cleanupTransientState() {
        cancelPendingGesture();
        handler.removeCallbacksAndMessages(null);
        unregisterConfigReceiver();
        hideQuickNotesPopup();
        removeOverlaysIfAttached();
    }

    @Override
    public boolean onUnbind(Intent intent) {
        isRunning = false;
        cleanupTransientState();
        return true;
    }

    @Override
    public void onRebind(Intent intent) {
        super.onRebind(intent);
        isRunning = true;
        registerConfigReceiver();
        updateScreenDimensions();
        setupOverlayWindow();
    }

    @Override
    public void onInterrupt() {
        cleanupTransientState();
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        cleanupTransientState();
        ShizukuRunnerManager.unbind();
        super.onDestroy();
    }

    private GradientDrawable.Orientation getGlowOrientation(String zone) {
        if ("bottom".equals(zone)) return GradientDrawable.Orientation.BOTTOM_TOP;
        if ("top".equals(zone)) return GradientDrawable.Orientation.TOP_BOTTOM;
        if ("left".equals(zone)) return GradientDrawable.Orientation.LEFT_RIGHT;
        return GradientDrawable.Orientation.RIGHT_LEFT;
    }

    private void triggerGlow(final String zone) {
        final View v = getOverlayViewForZone(zone);
        if (v == null) return;

        int primaryColor;
        try {
            android.util.TypedValue typedValue = new android.util.TypedValue();
            int attrId = getResources().getIdentifier("colorPrimary", "attr", getPackageName());
            if (attrId != 0) {
                getTheme().resolveAttribute(attrId, typedValue, true);
                primaryColor = typedValue.data;
            } else {
                primaryColor = 0xFF4F46E5;
            }
        } catch (Exception e) {
            primaryColor = 0xFF4F46E5;
        }

        final int baseColor = primaryColor & 0x00FFFFFF;
        int startColor = baseColor | 0x66000000;
        int endColor = baseColor | 0x00000000;

        final GradientDrawable gd = new GradientDrawable(
            getGlowOrientation(zone),
            new int[]{startColor, endColor}
        );
        gd.setShape(GradientDrawable.RECTANGLE);
        v.setBackground(gd);

        final long duration = 250;
        final long startTime = System.currentTimeMillis();

        final Runnable fadeRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsed = System.currentTimeMillis() - startTime;
                if (elapsed >= duration) {
                    v.setBackground(null);
                } else {
                    float progress = 1.0f - ((float) elapsed / duration);
                    int currentAlpha = (int) (progress * 130);
                    gd.setAlpha(currentAlpha);
                    v.postInvalidate();
                    handler.postDelayed(this, 16);
                }
            }
        };
        v.post(fadeRunnable);
    }

    private void toggleScreenRotation() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            if (Settings.System.canWrite(this)) {
                try {
                    int currentRotation = Settings.System.getInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 1);
                    int targetRotation = (currentRotation == 1) ? 0 : 1;
                    Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, targetRotation);
                    showToastOnMain(getString(targetRotation == 1 ? R.string.toast_auto_rotate_activated : R.string.toast_rotation_locked));
                } catch (Exception e) {
                    showToastOnMain(getString(R.string.toast_error_toggling_rotation, e.getMessage()));
                }
            } else {
                showToastOnMain(getString(R.string.toast_write_settings_rotation_skipped));
            }
        } else {
            try {
                int currentRotation = Settings.System.getInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 1);
                int targetRotation = (currentRotation == 1) ? 0 : 1;
                Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, targetRotation);
                showToastOnMain(getString(targetRotation == 1 ? R.string.toast_auto_rotate_activated : R.string.toast_rotation_locked));
            } catch (Exception e) {
                showToastOnMain(getString(R.string.toast_generic_error, e.getMessage()));
            }
        }
    }

    private View notesPopupView = null;
    private WindowManager.LayoutParams quickNotesParams = null;
    private boolean isQuickNotesMinimized = false;

    private void showQuickNotesPopup() {
        if (notesPopupView != null && notesPopupView.isAttachedToWindow()) {
            return;
        }

        final Context context = new android.view.ContextThemeWrapper(this, R.style.Theme_MyApplication);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(context)) {
                try {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
                    intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    showToastOnMain(getString(R.string.toast_overlay_quick_notes));
                } catch (Exception e) {
                    showToastOnMain(getString(R.string.toast_overlay_required));
                }
                return;
            }
        }

        try {
            notesPopupView = android.view.LayoutInflater.from(context).inflate(R.layout.floating_quick_notes, null);
        } catch (Exception e) {
            Log.e(TAG, "Failed to inflate quick notes popup", e);
            showToastOnMain(getString(R.string.toast_popup_inflate_failed, e.getMessage()));
            return;
        }

        notesPopupView.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_OUTSIDE) {
                hideQuickNotesPopup();
                return true;
            }
            return false;
        });

        final View expandedCard = notesPopupView.findViewById(R.id.notes_expanded_card);
        final View minimizedCard = notesPopupView.findViewById(R.id.notes_minimized_card);
        final EditText etNote = notesPopupView.findViewById(R.id.et_quick_note);
        final View btnMinimize = notesPopupView.findViewById(R.id.btn_minimize_note);
        final View btnClose = notesPopupView.findViewById(R.id.btn_close_note);

        // Ensure key intercepts so Back key doesn't block but hides popup
        notesPopupView.setFocusableInTouchMode(true);
        notesPopupView.requestFocus();
        notesPopupView.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                hideQuickNotesPopup();
                return true;
            }
            return false;
        });

        // Sync text from SharedPreferences
        String savedNote = sharedPreferences.getString(PrefsKeys.KEY_QUICK_NOTE_TEXT, "");
        if (etNote != null) {
            etNote.setText(savedNote);
            etNote.setSelection(savedNote.length());

            // Selection & Cursor Focus Controls
            etNote.setTextIsSelectable(true);
            etNote.setFocusable(true);
            etNote.setFocusableInTouchMode(true);
            etNote.setCursorVisible(true);
            etNote.setClickable(true);

            etNote.setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                    hideQuickNotesPopup();
                    return true;
                }
                return false;
            });

            etNote.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    sharedPreferences.edit().putString(PrefsKeys.KEY_QUICK_NOTE_TEXT, s.toString()).apply();
                }
                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });

            // Clipboard Ribbon actions
            final View btnSelectAll = notesPopupView.findViewById(R.id.btn_note_select_all);
            if (btnSelectAll != null) {
                btnSelectAll.setOnClickListener(v -> {
                    etNote.requestFocus();
                    etNote.selectAll();
                });
            }

            final View btnCopy = notesPopupView.findViewById(R.id.btn_note_copy);
            if (btnCopy != null) {
                btnCopy.setOnClickListener(v -> {
                    int start = etNote.getSelectionStart();
                    int end = etNote.getSelectionEnd();
                    String textToCopy;
                    if (start >= 0 && end >= 0 && start != end) {
                        textToCopy = etNote.getText().toString().substring(Math.min(start, end), Math.max(start, end));
                    } else {
                        textToCopy = etNote.getText().toString();
                        etNote.selectAll();
                    }
                    if (!textToCopy.isEmpty()) {
                        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                        android.content.ClipData clip = android.content.ClipData.newPlainText(getString(R.string.note_clip_label), textToCopy);
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(clip);
                            showToastOnMain(getString(R.string.toast_note_copied));
                        }
                    }
                });
            }

            final View btnCut = notesPopupView.findViewById(R.id.btn_note_cut);
            if (btnCut != null) {
                btnCut.setOnClickListener(v -> {
                    int start = etNote.getSelectionStart();
                    int end = etNote.getSelectionEnd();
                    if (start >= 0 && end >= 0 && start != end) {
                        int min = Math.min(start, end);
                        int max = Math.max(start, end);
                        String textToCut = etNote.getText().toString().substring(min, max);
                        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                        android.content.ClipData clip = android.content.ClipData.newPlainText(getString(R.string.note_clip_label), textToCut);
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(clip);
                        }
                        etNote.getText().delete(min, max);
                        showToastOnMain(getString(R.string.toast_note_cut));
                    } else {
                        String textToCut = etNote.getText().toString();
                        if (!textToCut.isEmpty()) {
                            android.content.ClipboardManager clipboard = (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                            android.content.ClipData clip = android.content.ClipData.newPlainText(getString(R.string.note_clip_label), textToCut);
                            if (clipboard != null) {
                                clipboard.setPrimaryClip(clip);
                            }
                            etNote.setText("");
                            showToastOnMain(getString(R.string.toast_note_cut_all));
                        }
                    }
                });
            }

            final View btnPaste = notesPopupView.findViewById(R.id.btn_note_paste);
            if (btnPaste != null) {
                btnPaste.setOnClickListener(v -> {
                    android.content.ClipboardManager clipboard = (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClipDescription() != null) {
                        android.content.ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
                        CharSequence pasteText = item.getText();
                        if (pasteText != null) {
                            int start = etNote.getSelectionStart();
                            int end = etNote.getSelectionEnd();
                            if (start >= 0 && end >= 0) {
                                int min = Math.min(start, end);
                                int max = Math.max(start, end);
                                etNote.getText().replace(min, max, pasteText);
                            } else {
                                etNote.append(pasteText);
                            }
                            showToastOnMain(getString(R.string.toast_note_pasted));
                        }
                    } else {
                        showToastOnMain(getString(R.string.toast_clipboard_empty));
                    }
                });
            }

            final View btnClear = notesPopupView.findViewById(R.id.btn_note_clear);
            if (btnClear != null) {
                btnClear.setOnClickListener(v -> {
                    etNote.setText("");
                    showToastOnMain(getString(R.string.toast_note_cleared));
                });
            }
        }

        isQuickNotesMinimized = false;
        if (expandedCard != null) expandedCard.setVisibility(View.VISIBLE);
        if (minimizedCard != null) minimizedCard.setVisibility(View.GONE);

        // Close action
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> hideQuickNotesPopup());
        }

        final WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);

        int notesWindowType;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            notesWindowType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            notesWindowType = WindowManager.LayoutParams.TYPE_PHONE;
        }

        if (screenWidth <= 0 || screenHeight <= 0) {
            updateScreenDimensions();
        }

        // Window Layout Parameters - Clears FLAG_NOT_FOCUSABLE to allow selection and typing
        int expandedWidth = computeExpandedQuickNotesWidth(screenWidth);
        int expandedHeight = dpToPx(QUICK_NOTES_HEIGHT_DP);
        quickNotesParams = new WindowManager.LayoutParams(
                expandedWidth,
                expandedHeight,
                notesWindowType,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                android.graphics.PixelFormat.TRANSLUCENT
        );
        quickNotesParams.gravity = android.view.Gravity.CENTER;
        quickNotesParams.x = 0;
        quickNotesParams.y = 0;

        // Draggable System Integration on the Header Layout
        final View headerLayout = notesPopupView.findViewById(R.id.quick_notes_header);
        if (headerLayout != null) {
            headerLayout.setOnTouchListener(new View.OnTouchListener() {
                private int initialX;
                private int initialY;
                private float initialTouchX;
                private float initialTouchY;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (isQuickNotesMinimized) {
                        return false;
                    }
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            initialX = quickNotesParams.x;
                            initialY = quickNotesParams.y;
                            initialTouchX = event.getRawX();
                            initialTouchY = event.getRawY();
                            return true;
                        case MotionEvent.ACTION_UP:
                            v.performClick();
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            if (screenWidth <= 0 || screenHeight <= 0) {
                                updateScreenDimensions();
                            }
                            float deltaX = event.getRawX() - initialTouchX;
                            float deltaY = event.getRawY() - initialTouchY;
                            quickNotesParams.x = clampCenteredOffset(initialX + (int) deltaX, screenWidth, quickNotesParams.width);
                            quickNotesParams.y = clampCenteredOffset(initialY + (int) deltaY, screenHeight, quickNotesParams.height);
                            try {
                                if (wm != null && notesPopupView != null && notesPopupView.isAttachedToWindow()) {
                                    wm.updateViewLayout(notesPopupView, quickNotesParams);
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Failed to update dragged quick note position", e);
                            }
                            return true;
                    }
                    return false;
                }
            });
        }

        // Minimize action
        if (btnMinimize != null) {
            btnMinimize.setOnClickListener(v -> {
                if (wm == null || notesPopupView == null || !notesPopupView.isAttachedToWindow()) return;
                
                // Persistence Guard: Sync current text
                if (etNote != null) {
                    sharedPreferences.edit().putString(PrefsKeys.KEY_QUICK_NOTE_TEXT, etNote.getText().toString()).apply();
                }

                if (screenWidth <= 0 || screenHeight <= 0) {
                    updateScreenDimensions();
                }

                isQuickNotesMinimized = true;
                if (expandedCard != null) expandedCard.setVisibility(View.GONE);
                if (minimizedCard != null) minimizedCard.setVisibility(View.VISIBLE);

                // Dynamically shrink LayoutParams
                int bubbleSize = dpToPx(QUICK_NOTES_BUBBLE_DP);
                quickNotesParams.width = bubbleSize;
                quickNotesParams.height = bubbleSize;
                quickNotesParams.gravity = android.view.Gravity.TOP | android.view.Gravity.END;
                quickNotesParams.x = dpToPx(QUICK_NOTES_BUBBLE_MARGIN_X_DP);
                quickNotesParams.y = clampTopOriginCoord(screenHeight / 3, screenHeight, bubbleSize);
                quickNotesParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;

                try {
                    wm.updateViewLayout(notesPopupView, quickNotesParams);
                } catch (Exception e) {
                    Log.w(TAG, "Failed to minimize quick note popup", e);
                }
            });
        }

        // Restore action (clicking minimized bubble)
        if (minimizedCard != null) {
            minimizedCard.setOnClickListener(v -> {
                if (wm == null || notesPopupView == null || !notesPopupView.isAttachedToWindow()) return;

                // Persistence Guard: Query and sync text smoothly
                if (etNote != null) {
                    String currentSaved = sharedPreferences.getString(PrefsKeys.KEY_QUICK_NOTE_TEXT, "");
                    etNote.setText(currentSaved);
                    etNote.setSelection(currentSaved.length());
                }

                if (screenWidth <= 0 || screenHeight <= 0) {
                    updateScreenDimensions();
                }

                isQuickNotesMinimized = false;
                if (expandedCard != null) expandedCard.setVisibility(View.VISIBLE);
                if (minimizedCard != null) minimizedCard.setVisibility(View.GONE);

                // Dynamically expand LayoutParams back to custom dialog size
                quickNotesParams.width = computeExpandedQuickNotesWidth(screenWidth);
                quickNotesParams.height = dpToPx(QUICK_NOTES_HEIGHT_DP);
                quickNotesParams.gravity = android.view.Gravity.CENTER;
                quickNotesParams.x = 0;
                quickNotesParams.y = 0;
                quickNotesParams.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;

                try {
                    wm.updateViewLayout(notesPopupView, quickNotesParams);
                } catch (Exception e) {
                    Log.w(TAG, "Failed to expand quick note popup", e);
                }
            });
        }

        try {
            if (wm != null) {
                wm.addView(notesPopupView, quickNotesParams);
            }
        } catch (Exception e) {
            Log.e(TAG, "WindowManager insertion failed for quick notes popup", e);
            showToastOnMain(getString(R.string.toast_window_insertion_failed, e.getMessage()));
        }
    }

    static int computeExpandedQuickNotesWidth(int screenWidth) {
        if (screenWidth <= 0) return ViewGroup.LayoutParams.MATCH_PARENT;
        int margin = Math.round(0.05f * screenWidth);
        return Math.max(1, screenWidth - (margin * 2));
    }

    static int clampCenteredOffset(int candidateOffset, int screenSize, int windowSize) {
        if (screenSize <= 0 || windowSize <= 0) return candidateOffset;
        int maxOffset = Math.max(0, (screenSize - windowSize) / 2);
        return Math.max(-maxOffset, Math.min(maxOffset, candidateOffset));
    }

    static int clampTopOriginCoord(int candidateCoord, int screenSize, int windowSize) {
        if (screenSize <= 0 || windowSize <= 0) return Math.max(0, candidateCoord);
        int maxCoord = Math.max(0, screenSize - windowSize);
        return Math.max(0, Math.min(maxCoord, candidateCoord));
    }

    private int dpToPx(float dp) {
        return Math.max(1, Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics()
        )));
    }

    private void performLongPressFeedback(String zone) {
        View v = getOverlayViewForZone(zone);
        if (v != null) {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            triggerLongPressVisualPulse(zone);
        }
    }

    private void triggerLongPressVisualPulse(final String zone) {
        final View v = getOverlayViewForZone(zone);
        if (v == null) return;

        int secondaryColor;
        try {
            android.util.TypedValue typedValue = new android.util.TypedValue();
            int attrId = getResources().getIdentifier("colorSecondary", "attr", getPackageName());
            if (attrId != 0) {
                getTheme().resolveAttribute(attrId, typedValue, true);
                secondaryColor = typedValue.data;
            } else {
                secondaryColor = 0xFF10B981;
            }
        } catch (Exception e) {
            secondaryColor = 0xFF10B981;
        }

        final int baseColor = secondaryColor & 0x00FFFFFF;
        int startColor = baseColor | 0xAA000000;
        int endColor = baseColor | 0x00000000;

        final GradientDrawable gd = new GradientDrawable(
            getGlowOrientation(zone),
            new int[]{startColor, endColor}
        );
        gd.setShape(GradientDrawable.RECTANGLE);
        v.setBackground(gd);

        final long duration = 400;
        final long startTime = System.currentTimeMillis();

        final Runnable pulseRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsed = System.currentTimeMillis() - startTime;
                if (elapsed >= duration) {
                    v.setBackground(null);
                } else {
                    float progress = 1.0f - ((float) elapsed / duration);
                    int currentAlpha = (int) (progress * 200);
                    gd.setAlpha(currentAlpha);
                    v.postInvalidate();
                    handler.postDelayed(this, 16);
                }
            }
        };
        v.post(pulseRunnable);
    }

    private void hideQuickNotesPopup() {
        if (notesPopupView != null) {
            if (notesPopupView.isAttachedToWindow()) {
                try {
                    WindowManager wm = (WindowManager) getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
                    if (wm != null) {
                        wm.removeView(notesPopupView);
                    } else if (windowManager != null) {
                        windowManager.removeView(notesPopupView);
                    }
                } catch (Exception ignored) {}
            }
            notesPopupView = null;
        }
    }
}
