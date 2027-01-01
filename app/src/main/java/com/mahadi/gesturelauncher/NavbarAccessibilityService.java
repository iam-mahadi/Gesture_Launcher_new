package com.mahadi.gesturelauncher;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.provider.Settings;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.EditText;
import android.widget.Toast;
import com.example.R;

public class NavbarAccessibilityService extends AccessibilityService {

    public static boolean isRunning = false;

    private static final String PREFS_NAME = "GestureLauncherPrefs";
    private static final String ACTION_CONFIG_CHANGED = "com.mahadi.gesturelauncher.CONFIG_CHANGED";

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

    private final BroadcastReceiver configReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (ACTION_CONFIG_CHANGED.equals(intent.getAction())) {
                loadConfiguration();
                updateOverlayViews();
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        isRunning = true;
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadConfiguration();

        IntentFilter filter = new IntentFilter(ACTION_CONFIG_CHANGED);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            registerReceiver(configReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(configReceiver, filter);
        }

        // Schedule keep-alive alarm
        KeepAliveReceiver.scheduleKeepAlive(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Keep service alive and re-schedule keep-alive
        isRunning = true;
        KeepAliveReceiver.scheduleKeepAlive(this);
        return START_STICKY;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        isRunning = true;

        try {
            AccessibilityServiceInfo info = getServiceInfo();
            if (info == null) {
                info = new AccessibilityServiceInfo();
            }
            info.eventTypes |= AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED | AccessibilityEvent.TYPE_WINDOWS_CHANGED;
            info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
            info.flags |= AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
            info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
            setServiceInfo(info);
        } catch (Exception e) {
            e.printStackTrace();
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
                DisplayMetrics realMetrics = new DisplayMetrics();
                windowManager.getDefaultDisplay().getRealMetrics(realMetrics);
                if (realMetrics.widthPixels > 0 && realMetrics.heightPixels > 0) {
                    screenWidth = realMetrics.widthPixels;
                    screenHeight = realMetrics.heightPixels;
                }
            } catch (Exception ignored) {}
        }
    }

    private void loadConfiguration() {
        if (sharedPreferences != null) {
            boolean masterEnabled = sharedPreferences.getBoolean("master_enabled", true);
            bottomEnabled = masterEnabled && sharedPreferences.getBoolean("bottom_enabled", true);
            topEnabled = masterEnabled && sharedPreferences.getBoolean("top_enabled", true);
            leftEnabled = masterEnabled && sharedPreferences.getBoolean(MainActivity.KEY_LEFT_ENABLED, false);
            rightEnabled = masterEnabled && sharedPreferences.getBoolean(MainActivity.KEY_RIGHT_ENABLED, false);

            bottomThresholdTop = sharedPreferences.getInt("bottom_threshold_top", 20);
            bottomThresholdLeft = sharedPreferences.getInt("bottom_threshold_left", 0);
            bottomThresholdRight = sharedPreferences.getInt("bottom_threshold_right", 0);

            topThresholdHeight = sharedPreferences.getInt("top_threshold_height", 20);
            topThresholdLeft = sharedPreferences.getInt("top_threshold_left", 0);
            topThresholdRight = sharedPreferences.getInt("top_threshold_right", 0);

            leftEdgeWidth = sharedPreferences.getInt(MainActivity.KEY_LEFT_WIDTH, 20);
            leftEdgeVerticalOffset = sharedPreferences.getInt(MainActivity.KEY_LEFT_VERTICAL_OFFSET, 0);
            leftEdgeTopInset = sharedPreferences.getInt(MainActivity.KEY_LEFT_TOP_INSET, 15);
            leftEdgeBottomInset = sharedPreferences.getInt(MainActivity.KEY_LEFT_BOTTOM_INSET, 15);

            rightEdgeWidth = sharedPreferences.getInt(MainActivity.KEY_RIGHT_WIDTH, 20);
            rightEdgeVerticalOffset = sharedPreferences.getInt(MainActivity.KEY_RIGHT_VERTICAL_OFFSET, 0);
            rightEdgeTopInset = sharedPreferences.getInt(MainActivity.KEY_RIGHT_TOP_INSET, 15);
            rightEdgeBottomInset = sharedPreferences.getInt(MainActivity.KEY_RIGHT_BOTTOM_INSET, 15);

            // Separate bottom delays load
            bottomDelaySingleTap = sharedPreferences.getInt("bottom_delay_single_tap", 250);
            bottomDelayDoubleTapWindow = sharedPreferences.getInt("bottom_delay_double_tap_window", 300);
            bottomDelayLongPress = sharedPreferences.getInt("bottom_delay_long_press", 500);

            // Separate top delays load
            topDelaySingleTap = sharedPreferences.getInt("top_delay_single_tap", 250);
            topDelayDoubleTapWindow = sharedPreferences.getInt("top_delay_double_tap_window", 300);
            topDelayLongPress = sharedPreferences.getInt("top_delay_long_press", 500);

            // Separate left edge delays load
            leftDelaySingleTap = sharedPreferences.getInt(MainActivity.KEY_LEFT_DELAY_SINGLE_TAP, 250);
            leftDelayDoubleTapWindow = sharedPreferences.getInt(MainActivity.KEY_LEFT_DELAY_DOUBLE_TAP_WINDOW, 300);
            leftDelayLongPress = sharedPreferences.getInt(MainActivity.KEY_LEFT_DELAY_LONG_PRESS, 500);

            // Separate right edge delays load
            rightDelaySingleTap = sharedPreferences.getInt(MainActivity.KEY_RIGHT_DELAY_SINGLE_TAP, 250);
            rightDelayDoubleTapWindow = sharedPreferences.getInt(MainActivity.KEY_RIGHT_DELAY_DOUBLE_TAP_WINDOW, 300);
            rightDelayLongPress = sharedPreferences.getInt(MainActivity.KEY_RIGHT_DELAY_LONG_PRESS, 500);

            bottomActionSingleTap = sharedPreferences.getString("bottom_action_single_tap", "none_disabled");
            bottomActionDoubleTap = sharedPreferences.getString("bottom_action_double_tap", "screenshot");
            bottomActionLongPress = sharedPreferences.getString("bottom_action_long_press", "launch_app");
            bottomActionSwipeLeft = sharedPreferences.getString("bottom_action_swipe_left", "volume_down");
            bottomActionSwipeRight = sharedPreferences.getString("bottom_action_swipe_right", "volume_up");

            topActionSingleTap = sharedPreferences.getString("top_action_single_tap", "none_disabled");
            topActionDoubleTap = sharedPreferences.getString("top_action_double_tap", "notifications");
            topActionLongPress = sharedPreferences.getString("top_action_long_press", "none_disabled");
            topActionSwipeLeft = sharedPreferences.getString("top_action_swipe_left", "brightness_down");
            topActionSwipeRight = sharedPreferences.getString("top_action_swipe_right", "brightness_up");

            leftActionSingleTap = sharedPreferences.getString(MainActivity.KEY_LEFT_ACTION_SINGLE_TAP, "none_disabled");
            leftActionDoubleTap = sharedPreferences.getString(MainActivity.KEY_LEFT_ACTION_DOUBLE_TAP, "none_disabled");
            leftActionLongPress = sharedPreferences.getString(MainActivity.KEY_LEFT_ACTION_LONG_PRESS, "none_disabled");
            leftActionSwipeLeft = sharedPreferences.getString(MainActivity.KEY_LEFT_ACTION_SWIPE_LEFT, "none_disabled");
            leftActionSwipeRight = sharedPreferences.getString(MainActivity.KEY_LEFT_ACTION_SWIPE_RIGHT, "none_disabled");
            leftActionSwipeUp = sharedPreferences.getString(MainActivity.KEY_LEFT_ACTION_SWIPE_UP, "none_disabled");
            leftActionSwipeDown = sharedPreferences.getString(MainActivity.KEY_LEFT_ACTION_SWIPE_DOWN, "none_disabled");

            rightActionSingleTap = sharedPreferences.getString(MainActivity.KEY_RIGHT_ACTION_SINGLE_TAP, "none_disabled");
            rightActionDoubleTap = sharedPreferences.getString(MainActivity.KEY_RIGHT_ACTION_DOUBLE_TAP, "none_disabled");
            rightActionLongPress = sharedPreferences.getString(MainActivity.KEY_RIGHT_ACTION_LONG_PRESS, "none_disabled");
            rightActionSwipeLeft = sharedPreferences.getString(MainActivity.KEY_RIGHT_ACTION_SWIPE_LEFT, "none_disabled");
            rightActionSwipeRight = sharedPreferences.getString(MainActivity.KEY_RIGHT_ACTION_SWIPE_RIGHT, "none_disabled");
            rightActionSwipeUp = sharedPreferences.getString(MainActivity.KEY_RIGHT_ACTION_SWIPE_UP, "none_disabled");
            rightActionSwipeDown = sharedPreferences.getString(MainActivity.KEY_RIGHT_ACTION_SWIPE_DOWN, "none_disabled");

            String fallback = "com.android.chrome";
            bottomPackageSingleTap = sharedPreferences.getString("bottom_package_single_tap", fallback);
            bottomPackageDoubleTap = sharedPreferences.getString("bottom_package_double_tap", fallback);
            bottomPackageLongPress = sharedPreferences.getString("bottom_package_long_press", fallback);

            topPackageSingleTap = sharedPreferences.getString("top_package_single_tap", fallback);
            topPackageDoubleTap = sharedPreferences.getString("top_package_double_tap", fallback);
            topPackageLongPress = sharedPreferences.getString("top_package_long_press", fallback);

            leftPackageSingleTap = sharedPreferences.getString(MainActivity.KEY_LEFT_PACKAGE_SINGLE_TAP, fallback);
            leftPackageDoubleTap = sharedPreferences.getString(MainActivity.KEY_LEFT_PACKAGE_DOUBLE_TAP, fallback);
            leftPackageLongPress = sharedPreferences.getString(MainActivity.KEY_LEFT_PACKAGE_LONG_PRESS, fallback);

            rightPackageSingleTap = sharedPreferences.getString(MainActivity.KEY_RIGHT_PACKAGE_SINGLE_TAP, fallback);
            rightPackageDoubleTap = sharedPreferences.getString(MainActivity.KEY_RIGHT_PACKAGE_DOUBLE_TAP, fallback);
            rightPackageLongPress = sharedPreferences.getString(MainActivity.KEY_RIGHT_PACKAGE_LONG_PRESS, fallback);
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
            e.printStackTrace();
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
                height = (int) (screenHeight * (heightPercent / 100.0f));
                if (height < 30) height = 30;

                int leftMargin = (int) (screenWidth * (leftPercent / 100.0f));
                int rightMargin = (int) (screenWidth * (rightPercent / 100.0f));
                width = screenWidth - leftMargin - rightMargin;
                if (width < 24) width = 24;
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
                width = (int) (screenWidth * (widthPercent / 100.0f));
                if (width < 18) width = 18;

                int baseTop = (int) (screenHeight * (topInsetPercent / 100.0f));
                int baseBottom = (int) (screenHeight * (1.0f - (bottomInsetPercent / 100.0f)));
                height = baseBottom - baseTop;
                if (height < 60) height = 60;
                if (height > screenHeight) height = screenHeight;

                int offsetPx = (int) (screenHeight * (verticalOffsetPercent / 100.0f));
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
            e.printStackTrace();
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

                    float horizontalSwipeThreshold = ("left".equals(touchedZone) || "right".equals(touchedZone)) ? 80f : 100f;

                    if (Math.abs(deltaX) >= horizontalSwipeThreshold && Math.abs(deltaX) > Math.abs(deltaY)) {
                        if (deltaX > 0) {
                            triggerGestureAction(touchedZone, "swipe_right");
                        } else {
                            triggerGestureAction(touchedZone, "swipe_left");
                        }
                        lastUpTime = 0;
                        lastTappedZone = "none";
                    } else if (Math.abs(deltaY) >= 100f && Math.abs(deltaY) > Math.abs(deltaX)) {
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
        if (isGesturePending) {
            handler.removeCallbacks(longPressRunnable);
            handler.removeCallbacks(singleTapRunnable);
            isGesturePending = false;
            isLongPressTriggered = false;
            touchedZone = "none";
            singleTapPendingZone = "none";
        }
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
                showToastOnMain("Screenshot requires Android 9 Pie or higher");
            }
        } else if ("notifications".equals(actionToExecute)) {
            performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS);
        } else if ("lock_screen".equals(actionToExecute)) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
            } else {
                showToastOnMain("Lock Screen requires Android 9 Pie or higher");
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
            showToastOnMain("Target application was not configured");
            return;
        }
        handler.post(() -> {
            try {
                Intent launchIntent = getPackageManager().getLaunchIntentForPackage(pkg);
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launchIntent);
                } else {
                    Toast.makeText(NavbarAccessibilityService.this, "Launch intent not found for: " + pkg, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(NavbarAccessibilityService.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
                    e.printStackTrace();
                }
            } else {
                showToastOnMain("Write settings permission missing - brightness action skipped");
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
                        int margin = (int) (0.05f * screenWidth);
                        quickNotesParams.width = screenWidth - (margin * 2);
                    } else {
                        quickNotesParams.y = screenHeight / 3;
                    }
                    wm.updateViewLayout(notesPopupView, quickNotesParams);
                }
            } catch (Exception e) {
                e.printStackTrace();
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

    @Override
    public boolean onUnbind(Intent intent) {
        isRunning = false;
        cancelPendingGesture();
        removeOverlaysIfAttached();
        return true;
    }

    @Override
    public void onRebind(Intent intent) {
        super.onRebind(intent);
        isRunning = true;
        updateScreenDimensions();
        setupOverlayWindow();
    }

    @Override
    public void onInterrupt() {
        cancelPendingGesture();
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        cancelPendingGesture();
        try {
            unregisterReceiver(configReceiver);
        } catch (Exception ignored) {}
        hideQuickNotesPopup();
        removeOverlaysIfAttached();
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
                    showToastOnMain(targetRotation == 1 ? "Auto-Rotate Activated" : "Rotation Locked");
                } catch (Exception e) {
                    showToastOnMain("Error toggling rotation: " + e.getMessage());
                }
            } else {
                showToastOnMain("Write settings permission missing - Rotation toggle skipped");
            }
        } else {
            try {
                int currentRotation = Settings.System.getInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 1);
                int targetRotation = (currentRotation == 1) ? 0 : 1;
                Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, targetRotation);
                showToastOnMain(targetRotation == 1 ? "Auto-Rotate Activated" : "Rotation Locked");
            } catch (Exception e) {
                showToastOnMain("Error: " + e.getMessage());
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

        final Context context = new android.view.ContextThemeWrapper(this, com.example.R.style.Theme_MyApplication);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(context)) {
                try {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
                    intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    showToastOnMain("Enable Overlay Permission to write Quick Notes");
                } catch (Exception e) {
                    showToastOnMain("Overlay Permission required!");
                }
                return;
            }
        }

        try {
            notesPopupView = android.view.LayoutInflater.from(context).inflate(com.example.R.layout.floating_quick_notes, null);
        } catch (Exception e) {
            e.printStackTrace();
            showToastOnMain("Failed to inflate popup: " + e.getMessage());
            return;
        }

        notesPopupView.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_OUTSIDE) {
                hideQuickNotesPopup();
                return true;
            }
            return false;
        });

        final View expandedCard = notesPopupView.findViewById(com.example.R.id.notes_expanded_card);
        final View minimizedCard = notesPopupView.findViewById(com.example.R.id.notes_minimized_card);
        final EditText etNote = notesPopupView.findViewById(com.example.R.id.et_quick_note);
        final View btnMinimize = notesPopupView.findViewById(com.example.R.id.btn_minimize_note);
        final View btnClose = notesPopupView.findViewById(com.example.R.id.btn_close_note);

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
        String savedNote = sharedPreferences.getString("quick_note_text", "");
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
                    sharedPreferences.edit().putString("quick_note_text", s.toString()).apply();
                }
                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });

            // Clipboard Ribbon actions
            final View btnSelectAll = notesPopupView.findViewById(com.example.R.id.btn_note_select_all);
            if (btnSelectAll != null) {
                btnSelectAll.setOnClickListener(v -> {
                    etNote.requestFocus();
                    etNote.selectAll();
                });
            }

            final View btnCopy = notesPopupView.findViewById(com.example.R.id.btn_note_copy);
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
                        android.content.ClipData clip = android.content.ClipData.newPlainText("quick_note", textToCopy);
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(clip);
                            showToastOnMain("Copied to clipboard");
                        }
                    }
                });
            }

            final View btnCut = notesPopupView.findViewById(com.example.R.id.btn_note_cut);
            if (btnCut != null) {
                btnCut.setOnClickListener(v -> {
                    int start = etNote.getSelectionStart();
                    int end = etNote.getSelectionEnd();
                    if (start >= 0 && end >= 0 && start != end) {
                        int min = Math.min(start, end);
                        int max = Math.max(start, end);
                        String textToCut = etNote.getText().toString().substring(min, max);
                        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                        android.content.ClipData clip = android.content.ClipData.newPlainText("quick_note", textToCut);
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(clip);
                        }
                        etNote.getText().delete(min, max);
                        showToastOnMain("Cut to clipboard");
                    } else {
                        String textToCut = etNote.getText().toString();
                        if (!textToCut.isEmpty()) {
                            android.content.ClipboardManager clipboard = (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                            android.content.ClipData clip = android.content.ClipData.newPlainText("quick_note", textToCut);
                            if (clipboard != null) {
                                clipboard.setPrimaryClip(clip);
                            }
                            etNote.setText("");
                            showToastOnMain("Cut entire note");
                        }
                    }
                });
            }

            final View btnPaste = notesPopupView.findViewById(com.example.R.id.btn_note_paste);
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
                            showToastOnMain("Pasted");
                        }
                    } else {
                        showToastOnMain("Clipboard is empty");
                    }
                });
            }

            final View btnClear = notesPopupView.findViewById(com.example.R.id.btn_note_clear);
            if (btnClear != null) {
                btnClear.setOnClickListener(v -> {
                    etNote.setText("");
                    showToastOnMain("Note cleared");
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

        // Window Layout Parameters - Clears FLAG_NOT_FOCUSABLE to allow selection and typing
        quickNotesParams = new WindowManager.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(360),
                notesWindowType,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                android.graphics.PixelFormat.TRANSLUCENT
        );
        quickNotesParams.gravity = android.view.Gravity.CENTER;
        quickNotesParams.x = 0;
        quickNotesParams.y = 0;
        int margin = (int) (0.05f * screenWidth);
        quickNotesParams.width = screenWidth - (margin * 2);

        // Draggable System Integration on the Header Layout
        final View headerLayout = notesPopupView.findViewById(com.example.R.id.quick_notes_header);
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
                            float deltaX = event.getRawX() - initialTouchX;
                            float deltaY = event.getRawY() - initialTouchY;
                            quickNotesParams.x = initialX + (int) deltaX;
                            quickNotesParams.y = initialY + (int) deltaY;
                            try {
                                if (wm != null && notesPopupView != null && notesPopupView.isAttachedToWindow()) {
                                    wm.updateViewLayout(notesPopupView, quickNotesParams);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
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
                    sharedPreferences.edit().putString("quick_note_text", etNote.getText().toString()).apply();
                }

                isQuickNotesMinimized = true;
                if (expandedCard != null) expandedCard.setVisibility(View.GONE);
                if (minimizedCard != null) minimizedCard.setVisibility(View.VISIBLE);

                // Dynamically shrink LayoutParams
                quickNotesParams.width = dpToPx(56);
                quickNotesParams.height = dpToPx(56);
                quickNotesParams.gravity = android.view.Gravity.TOP | android.view.Gravity.END;
                quickNotesParams.x = dpToPx(16);
                quickNotesParams.y = screenHeight / 3;
                quickNotesParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;

                try {
                    wm.updateViewLayout(notesPopupView, quickNotesParams);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        // Restore action (clicking minimized bubble)
        if (minimizedCard != null) {
            minimizedCard.setOnClickListener(v -> {
                if (wm == null || notesPopupView == null || !notesPopupView.isAttachedToWindow()) return;

                // Persistence Guard: Query and sync text smoothly
                if (etNote != null) {
                    String currentSaved = sharedPreferences.getString("quick_note_text", "");
                    etNote.setText(currentSaved);
                    etNote.setSelection(currentSaved.length());
                }

                isQuickNotesMinimized = false;
                if (expandedCard != null) expandedCard.setVisibility(View.VISIBLE);
                if (minimizedCard != null) minimizedCard.setVisibility(View.GONE);

                // Dynamically expand LayoutParams back to custom dialog size
                quickNotesParams.width = screenWidth - (margin * 2);
                quickNotesParams.height = dpToPx(360);
                quickNotesParams.gravity = android.view.Gravity.CENTER;
                quickNotesParams.x = 0;
                quickNotesParams.y = 0;
                quickNotesParams.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;

                try {
                    wm.updateViewLayout(notesPopupView, quickNotesParams);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        try {
            if (wm != null) {
                wm.addView(notesPopupView, quickNotesParams);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showToastOnMain("WindowManager insertion failed: " + e.getMessage());
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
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
        if (notesPopupView != null && notesPopupView.isAttachedToWindow()) {
            try {
                WindowManager wm = (WindowManager) getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
                if (wm != null) {
                    wm.removeView(notesPopupView);
                } else if (windowManager != null) {
                    windowManager.removeView(notesPopupView);
                }
            } catch (Exception ignored) {}
            notesPopupView = null;
        }
    }
}
