package com.mahadi.gesturelauncher;

import android.animation.ValueAnimator;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowMetrics;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = PrefsKeys.PREFS_NAME;

    // Zone master status keys (delegated to PrefsKeys)
    public static final String KEY_BOTTOM_ENABLED = PrefsKeys.KEY_BOTTOM_ENABLED;
    public static final String KEY_TOP_ENABLED = PrefsKeys.KEY_TOP_ENABLED;
    public static final String KEY_LEFT_ENABLED = PrefsKeys.KEY_LEFT_ENABLED;
    public static final String KEY_RIGHT_ENABLED = PrefsKeys.KEY_RIGHT_ENABLED;

    // Bottom threshold geometry keys
    public static final String KEY_BOTTOM_THRESHOLD_TOP = PrefsKeys.KEY_BOTTOM_THRESHOLD_TOP;
    public static final String KEY_BOTTOM_THRESHOLD_LEFT = PrefsKeys.KEY_BOTTOM_THRESHOLD_LEFT;
    public static final String KEY_BOTTOM_THRESHOLD_RIGHT = PrefsKeys.KEY_BOTTOM_THRESHOLD_RIGHT;

    // Top threshold geometry keys
    public static final String KEY_TOP_THRESHOLD_HEIGHT = PrefsKeys.KEY_TOP_THRESHOLD_HEIGHT;
    public static final String KEY_TOP_THRESHOLD_LEFT = PrefsKeys.KEY_TOP_THRESHOLD_LEFT;
    public static final String KEY_TOP_THRESHOLD_RIGHT = PrefsKeys.KEY_TOP_THRESHOLD_RIGHT;

    // Left Edge geometry keys
    public static final String KEY_LEFT_WIDTH = PrefsKeys.KEY_LEFT_WIDTH;
    public static final String KEY_LEFT_VERTICAL_OFFSET = PrefsKeys.KEY_LEFT_VERTICAL_OFFSET;
    public static final String KEY_LEFT_TOP_INSET = PrefsKeys.KEY_LEFT_TOP_INSET;
    public static final String KEY_LEFT_BOTTOM_INSET = PrefsKeys.KEY_LEFT_BOTTOM_INSET;

    // Right Edge geometry keys
    public static final String KEY_RIGHT_WIDTH = PrefsKeys.KEY_RIGHT_WIDTH;
    public static final String KEY_RIGHT_VERTICAL_OFFSET = PrefsKeys.KEY_RIGHT_VERTICAL_OFFSET;
    public static final String KEY_RIGHT_TOP_INSET = PrefsKeys.KEY_RIGHT_TOP_INSET;
    public static final String KEY_RIGHT_BOTTOM_INSET = PrefsKeys.KEY_RIGHT_BOTTOM_INSET;

    // Bottom Delay configurations
    public static final String KEY_BOTTOM_DELAY_LONG_PRESS = PrefsKeys.KEY_BOTTOM_DELAY_LONG_PRESS;
    public static final String KEY_BOTTOM_DELAY_SINGLE_TAP = PrefsKeys.KEY_BOTTOM_DELAY_SINGLE_TAP;
    public static final String KEY_BOTTOM_DELAY_DOUBLE_TAP_WINDOW = PrefsKeys.KEY_BOTTOM_DELAY_DOUBLE_TAP_WINDOW;

    // Top Delay configurations
    public static final String KEY_TOP_DELAY_LONG_PRESS = PrefsKeys.KEY_TOP_DELAY_LONG_PRESS;
    public static final String KEY_TOP_DELAY_SINGLE_TAP = PrefsKeys.KEY_TOP_DELAY_SINGLE_TAP;
    public static final String KEY_TOP_DELAY_DOUBLE_TAP_WINDOW = PrefsKeys.KEY_TOP_DELAY_DOUBLE_TAP_WINDOW;

    // Left Edge Delay configurations
    public static final String KEY_LEFT_DELAY_LONG_PRESS = PrefsKeys.KEY_LEFT_DELAY_LONG_PRESS;
    public static final String KEY_LEFT_DELAY_SINGLE_TAP = PrefsKeys.KEY_LEFT_DELAY_SINGLE_TAP;
    public static final String KEY_LEFT_DELAY_DOUBLE_TAP_WINDOW = PrefsKeys.KEY_LEFT_DELAY_DOUBLE_TAP_WINDOW;

    // Right Edge Delay configurations
    public static final String KEY_RIGHT_DELAY_LONG_PRESS = PrefsKeys.KEY_RIGHT_DELAY_LONG_PRESS;
    public static final String KEY_RIGHT_DELAY_SINGLE_TAP = PrefsKeys.KEY_RIGHT_DELAY_SINGLE_TAP;
    public static final String KEY_RIGHT_DELAY_DOUBLE_TAP_WINDOW = PrefsKeys.KEY_RIGHT_DELAY_DOUBLE_TAP_WINDOW;

    // Bottom Action Keys
    public static final String KEY_BOTTOM_ACTION_SINGLE_TAP = PrefsKeys.KEY_BOTTOM_ACTION_SINGLE_TAP;
    public static final String KEY_BOTTOM_ACTION_DOUBLE_TAP = PrefsKeys.KEY_BOTTOM_ACTION_DOUBLE_TAP;
    public static final String KEY_BOTTOM_ACTION_LONG_PRESS = PrefsKeys.KEY_BOTTOM_ACTION_LONG_PRESS;
    public static final String KEY_BOTTOM_ACTION_SWIPE_LEFT = PrefsKeys.KEY_BOTTOM_ACTION_SWIPE_LEFT;
    public static final String KEY_BOTTOM_ACTION_SWIPE_RIGHT = PrefsKeys.KEY_BOTTOM_ACTION_SWIPE_RIGHT;

    // Top Action Keys
    public static final String KEY_TOP_ACTION_SINGLE_TAP = PrefsKeys.KEY_TOP_ACTION_SINGLE_TAP;
    public static final String KEY_TOP_ACTION_DOUBLE_TAP = PrefsKeys.KEY_TOP_ACTION_DOUBLE_TAP;
    public static final String KEY_TOP_ACTION_LONG_PRESS = PrefsKeys.KEY_TOP_ACTION_LONG_PRESS;
    public static final String KEY_TOP_ACTION_SWIPE_LEFT = PrefsKeys.KEY_TOP_ACTION_SWIPE_LEFT;
    public static final String KEY_TOP_ACTION_SWIPE_RIGHT = PrefsKeys.KEY_TOP_ACTION_SWIPE_RIGHT;

    // Left Edge Action Keys
    public static final String KEY_LEFT_ACTION_SINGLE_TAP = PrefsKeys.KEY_LEFT_ACTION_SINGLE_TAP;
    public static final String KEY_LEFT_ACTION_DOUBLE_TAP = PrefsKeys.KEY_LEFT_ACTION_DOUBLE_TAP;
    public static final String KEY_LEFT_ACTION_LONG_PRESS = PrefsKeys.KEY_LEFT_ACTION_LONG_PRESS;
    public static final String KEY_LEFT_ACTION_SWIPE_LEFT = PrefsKeys.KEY_LEFT_ACTION_SWIPE_LEFT;
    public static final String KEY_LEFT_ACTION_SWIPE_RIGHT = PrefsKeys.KEY_LEFT_ACTION_SWIPE_RIGHT;
    public static final String KEY_LEFT_ACTION_SWIPE_UP = PrefsKeys.KEY_LEFT_ACTION_SWIPE_UP;
    public static final String KEY_LEFT_ACTION_SWIPE_DOWN = PrefsKeys.KEY_LEFT_ACTION_SWIPE_DOWN;

    // Right Edge Action Keys
    public static final String KEY_RIGHT_ACTION_SINGLE_TAP = PrefsKeys.KEY_RIGHT_ACTION_SINGLE_TAP;
    public static final String KEY_RIGHT_ACTION_DOUBLE_TAP = PrefsKeys.KEY_RIGHT_ACTION_DOUBLE_TAP;
    public static final String KEY_RIGHT_ACTION_LONG_PRESS = PrefsKeys.KEY_RIGHT_ACTION_LONG_PRESS;
    public static final String KEY_RIGHT_ACTION_SWIPE_LEFT = PrefsKeys.KEY_RIGHT_ACTION_SWIPE_LEFT;
    public static final String KEY_RIGHT_ACTION_SWIPE_RIGHT = PrefsKeys.KEY_RIGHT_ACTION_SWIPE_RIGHT;
    public static final String KEY_RIGHT_ACTION_SWIPE_UP = PrefsKeys.KEY_RIGHT_ACTION_SWIPE_UP;
    public static final String KEY_RIGHT_ACTION_SWIPE_DOWN = PrefsKeys.KEY_RIGHT_ACTION_SWIPE_DOWN;

    // Bottom Target App Package keys
    public static final String KEY_BOTTOM_PACKAGE_SINGLE_TAP = PrefsKeys.KEY_BOTTOM_PACKAGE_SINGLE_TAP;
    public static final String KEY_BOTTOM_PACKAGE_DOUBLE_TAP = PrefsKeys.KEY_BOTTOM_PACKAGE_DOUBLE_TAP;
    public static final String KEY_BOTTOM_PACKAGE_LONG_PRESS = PrefsKeys.KEY_BOTTOM_PACKAGE_LONG_PRESS;

    // Top Target App Package keys
    public static final String KEY_TOP_PACKAGE_SINGLE_TAP = PrefsKeys.KEY_TOP_PACKAGE_SINGLE_TAP;
    public static final String KEY_TOP_PACKAGE_DOUBLE_TAP = PrefsKeys.KEY_TOP_PACKAGE_DOUBLE_TAP;
    public static final String KEY_TOP_PACKAGE_LONG_PRESS = PrefsKeys.KEY_TOP_PACKAGE_LONG_PRESS;

    // Left Edge Target App Package keys
    public static final String KEY_LEFT_PACKAGE_SINGLE_TAP = PrefsKeys.KEY_LEFT_PACKAGE_SINGLE_TAP;
    public static final String KEY_LEFT_PACKAGE_DOUBLE_TAP = PrefsKeys.KEY_LEFT_PACKAGE_DOUBLE_TAP;
    public static final String KEY_LEFT_PACKAGE_LONG_PRESS = PrefsKeys.KEY_LEFT_PACKAGE_LONG_PRESS;

    // Right Edge Target App Package keys
    public static final String KEY_RIGHT_PACKAGE_SINGLE_TAP = PrefsKeys.KEY_RIGHT_PACKAGE_SINGLE_TAP;
    public static final String KEY_RIGHT_PACKAGE_DOUBLE_TAP = PrefsKeys.KEY_RIGHT_PACKAGE_DOUBLE_TAP;
    public static final String KEY_RIGHT_PACKAGE_LONG_PRESS = PrefsKeys.KEY_RIGHT_PACKAGE_LONG_PRESS;

    // Preview Overlays
    private View topLivePreviewBox;
    private View bottomLivePreviewBox;
    private View leftLivePreviewBox;
    private View rightLivePreviewBox;
    private View rootLayout;
    private View headerIcon;

    private SharedPreferences sharedPreferences;

    public static class AppInfo {
        public String label;
        public String packageName;
        public android.graphics.drawable.Drawable icon;

        public AppInfo(String label, String packageName, android.graphics.drawable.Drawable icon) {
            this.label = label;
            this.packageName = packageName;
            this.icon = icon;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        boolean isLightTheme = !isNightModeActive();
        SystemBarStyle barStyle = isLightTheme
                ? SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                : SystemBarStyle.dark(Color.TRANSPARENT);
        EdgeToEdge.enable(this, barStyle, barStyle);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        updateSystemBarAppearance(isLightTheme);

        KeepAliveReceiver.scheduleKeepAlive(this);
        if (!BatteryOptimizationUtil.isIgnoringBatteryOptimizations(this)) {
            BatteryOptimizationUtil.showBatteryOptimizationDialog(this);
        }

        topLivePreviewBox = findViewById(R.id.top_live_preview_box);
        bottomLivePreviewBox = findViewById(R.id.bottom_live_preview_box);
        leftLivePreviewBox = findViewById(R.id.left_live_preview_box);
        rightLivePreviewBox = findViewById(R.id.right_live_preview_box);

        rootLayout = findViewById(R.id.root_layout);
        View coordinatorLayout = findViewById(R.id.coordinator_layout);
        View headerLayoutContainer = findViewById(R.id.header_layout_container);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);

        if (rootLayout != null) {
            rootLayout.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                if ((right - left) != (oldRight - oldLeft) || (bottom - top) != (oldBottom - oldTop)) {
                    updateAllPreviews();
                }
            });
        }

        if (bottomNavigation != null) {
            // Prevent Material's internal inset listener from adding duplicate bottom padding
            ViewCompat.setOnApplyWindowInsetsListener(bottomNavigation, (bv, bi) -> WindowInsetsCompat.CONSUMED);
        }

        if (rootLayout != null) {
            final int headerInitLeft = headerLayoutContainer != null ? headerLayoutContainer.getPaddingLeft() : 0;
            final int headerInitTop = headerLayoutContainer != null ? headerLayoutContainer.getPaddingTop() : 0;
            final int headerInitRight = headerLayoutContainer != null ? headerLayoutContainer.getPaddingRight() : 0;
            final int headerInitBottom = headerLayoutContainer != null ? headerLayoutContainer.getPaddingBottom() : 0;

            final int coordInitLeft = coordinatorLayout != null ? coordinatorLayout.getPaddingLeft() : 0;
            final int coordInitTop = coordinatorLayout != null ? coordinatorLayout.getPaddingTop() : 0;
            final int coordInitRight = coordinatorLayout != null ? coordinatorLayout.getPaddingRight() : 0;
            final int coordInitBottom = coordinatorLayout != null ? coordinatorLayout.getPaddingBottom() : 0;

            final int navInitLeft = bottomNavigation != null ? bottomNavigation.getPaddingLeft() : 0;
            final int navInitTop = bottomNavigation != null ? bottomNavigation.getPaddingTop() : 0;
            final int navInitRight = bottomNavigation != null ? bottomNavigation.getPaddingRight() : 0;
            final int navInitBottom = bottomNavigation != null ? bottomNavigation.getPaddingBottom() : 0;

            ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
                Insets bars = insets.getInsets(
                        WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                );

                if (headerLayoutContainer != null) {
                    headerLayoutContainer.setPadding(
                            headerInitLeft + bars.left,
                            headerInitTop + bars.top,
                            headerInitRight + bars.right,
                            headerInitBottom
                    );
                }

                if (coordinatorLayout != null) {
                    coordinatorLayout.setPadding(
                            coordInitLeft + bars.left,
                            coordInitTop,
                            coordInitRight + bars.right,
                            coordInitBottom
                    );
                }

                if (bottomNavigation != null) {
                    bottomNavigation.setPadding(
                            navInitLeft + bars.left,
                            navInitTop,
                            navInitRight + bars.right,
                            navInitBottom + bars.bottom
                    );
                }
                return WindowInsetsCompat.CONSUMED;
            });
            ViewCompat.requestApplyInsets(rootLayout);
        }

        ViewPager2 viewPager = findViewById(R.id.view_pager);

        androidx.appcompat.widget.AppCompatImageButton btnSettings = findViewById(R.id.btn_settings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> {
                android.content.Intent settingsIntent = new android.content.Intent(this, SettingsActivity.class);
                try {
                    startActivity(settingsIntent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this, R.string.toast_unable_to_open_settings, Toast.LENGTH_SHORT).show();
                }
            });
        }

        com.google.android.material.materialswitch.MaterialSwitch switchMasterEnabled = findViewById(R.id.switch_master_enabled);
        if (switchMasterEnabled != null) {
            switchMasterEnabled.setChecked(sharedPreferences.getBoolean(PrefsKeys.KEY_MASTER_ENABLED, true));
            switchMasterEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
                sharedPreferences.edit().putBoolean(PrefsKeys.KEY_MASTER_ENABLED, isChecked).apply();

                if (isChecked) {
                    KeepAliveReceiver.scheduleKeepAlive(this);
                } else {
                    KeepAliveReceiver.cancelKeepAlive(this);
                }

                android.content.Intent intent = new android.content.Intent(PrefsKeys.ACTION_CONFIG_CHANGED);
                intent.setPackage(getPackageName());
                sendBroadcast(intent);

                updateAllPreviews();
            });
        }

        headerIcon = findViewById(R.id.header_icon);

        viewPager.setAdapter(new ScreenSlidePagerAdapter(this));
        viewPager.setOffscreenPageLimit(3);

        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_bottom_bar) {
                    viewPager.setCurrentItem(0, true);
                    return true;
                } else if (itemId == R.id.nav_top_bar) {
                    viewPager.setCurrentItem(1, true);
                    return true;
                } else if (itemId == R.id.nav_left_edge) {
                    viewPager.setCurrentItem(2, true);
                    return true;
                } else if (itemId == R.id.nav_right_edge) {
                    viewPager.setCurrentItem(3, true);
                    return true;
                }
                return false;
            });

            viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    super.onPageSelected(position);
                    int targetMenuId;
                    switch (position) {
                        case 0:
                            targetMenuId = R.id.nav_bottom_bar;
                            break;
                        case 1:
                            targetMenuId = R.id.nav_top_bar;
                            break;
                        case 2:
                            targetMenuId = R.id.nav_left_edge;
                            break;
                        case 3:
                        default:
                            targetMenuId = R.id.nav_right_edge;
                            break;
                    }
                    if (bottomNavigation.getSelectedItemId() != targetMenuId) {
                        bottomNavigation.setSelectedItemId(targetMenuId);
                    }
                }
            });
        }

        getWindow().getDecorView().post(this::updateAllPreviews);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSystemBarAppearance(!isNightModeActive());
        com.google.android.material.materialswitch.MaterialSwitch switchMasterEnabled = findViewById(R.id.switch_master_enabled);
        if (switchMasterEnabled != null) {
            switchMasterEnabled.setChecked(sharedPreferences.getBoolean("master_enabled", true));
        }
        startHeaderPulseAnimation();
        updateAllPreviews();
    }

    @Override
    protected void onPause() {
        stopHeaderPulseAnimation();
        super.onPause();
    }

    private void startHeaderPulseAnimation() {
        if (headerIcon == null) return;
        if (ValueAnimator.areAnimatorsEnabled()) {
            AlphaAnimation anim = new AlphaAnimation(1.0f, 0.4f);
            anim.setDuration(1500);
            anim.setRepeatMode(Animation.REVERSE);
            anim.setRepeatCount(Animation.INFINITE);
            headerIcon.startAnimation(anim);
        } else {
            headerIcon.clearAnimation();
            headerIcon.setAlpha(1.0f);
        }
    }

    private void stopHeaderPulseAnimation() {
        if (headerIcon != null) {
            headerIcon.clearAnimation();
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateSystemBarAppearance(!isNightModeActive());
        if (rootLayout != null) {
            rootLayout.post(this::updateAllPreviews);
        } else {
            updateAllPreviews();
        }
    }

    private boolean isNightModeActive() {
        int defaultMode = AppCompatDelegate.getDefaultNightMode();
        if (defaultMode == AppCompatDelegate.MODE_NIGHT_YES) {
            return true;
        } else if (defaultMode == AppCompatDelegate.MODE_NIGHT_NO) {
            return false;
        }
        int uiMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private void updateSystemBarAppearance(boolean isLight) {
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(isLight);
        controller.setAppearanceLightNavigationBars(isLight);
    }

    public void updateAllPreviews() {
        if (sharedPreferences == null) {
            sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
        boolean masterEnabled = sharedPreferences.getBoolean("master_enabled", true);

        // 1. Bottom Zone PREVIEW
        boolean bottomEnabled = masterEnabled && sharedPreferences.getBoolean(KEY_BOTTOM_ENABLED, true);
        int bottomTop = sharedPreferences.getInt(KEY_BOTTOM_THRESHOLD_TOP, 20);
        int bottomLeft = sharedPreferences.getInt(KEY_BOTTOM_THRESHOLD_LEFT, 0);
        int bottomRight = sharedPreferences.getInt(KEY_BOTTOM_THRESHOLD_RIGHT, 0);

        if (bottomLivePreviewBox != null) {
            bottomLivePreviewBox.setVisibility(bottomEnabled ? View.VISIBLE : View.GONE);
            if (bottomEnabled) {
                updateHorizontalPreviewBoxGeometry(bottomLivePreviewBox, bottomTop, bottomLeft, bottomRight);
            }
        }

        // 2. Top Zone PREVIEW
        boolean topEnabled = masterEnabled && sharedPreferences.getBoolean(KEY_TOP_ENABLED, true);
        int topHeight = sharedPreferences.getInt(KEY_TOP_THRESHOLD_HEIGHT, 20);
        int topLeft = sharedPreferences.getInt(KEY_TOP_THRESHOLD_LEFT, 0);
        int topRight = sharedPreferences.getInt(KEY_TOP_THRESHOLD_RIGHT, 0);

        if (topLivePreviewBox != null) {
            topLivePreviewBox.setVisibility(topEnabled ? View.VISIBLE : View.GONE);
            if (topEnabled) {
                updateHorizontalPreviewBoxGeometry(topLivePreviewBox, topHeight, topLeft, topRight);
            }
        }

        // 3. Left Edge PREVIEW
        boolean leftEnabled = masterEnabled && sharedPreferences.getBoolean(KEY_LEFT_ENABLED, false);
        int leftWidth = sharedPreferences.getInt(KEY_LEFT_WIDTH, 20);
        int leftOffset = sharedPreferences.getInt(KEY_LEFT_VERTICAL_OFFSET, 0);
        int leftTopInset = sharedPreferences.getInt(KEY_LEFT_TOP_INSET, 15);
        int leftBottomInset = sharedPreferences.getInt(KEY_LEFT_BOTTOM_INSET, 15);

        if (leftLivePreviewBox != null) {
            leftLivePreviewBox.setVisibility(leftEnabled ? View.VISIBLE : View.GONE);
            if (leftEnabled) {
                updateVerticalPreviewBoxGeometry(leftLivePreviewBox, leftWidth, leftOffset, leftTopInset, leftBottomInset);
            }
        }

        // 4. Right Edge PREVIEW
        boolean rightEnabled = masterEnabled && sharedPreferences.getBoolean(KEY_RIGHT_ENABLED, false);
        int rightWidth = sharedPreferences.getInt(KEY_RIGHT_WIDTH, 20);
        int rightOffset = sharedPreferences.getInt(KEY_RIGHT_VERTICAL_OFFSET, 0);
        int rightTopInset = sharedPreferences.getInt(KEY_RIGHT_TOP_INSET, 15);
        int rightBottomInset = sharedPreferences.getInt(KEY_RIGHT_BOTTOM_INSET, 15);

        if (rightLivePreviewBox != null) {
            rightLivePreviewBox.setVisibility(rightEnabled ? View.VISIBLE : View.GONE);
            if (rightEnabled) {
                updateVerticalPreviewBoxGeometry(rightLivePreviewBox, rightWidth, rightOffset, rightTopInset, rightBottomInset);
            }
        }
    }

    private int[] getCurrentWindowBoundsSize() {
        if (rootLayout != null && rootLayout.getWidth() > 0 && rootLayout.getHeight() > 0) {
            return new int[]{rootLayout.getWidth(), rootLayout.getHeight()};
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowMetrics metrics = getWindowManager().getCurrentWindowMetrics();
            Rect bounds = metrics.getBounds();
            if (bounds.width() > 0 && bounds.height() > 0) {
                return new int[]{bounds.width(), bounds.height()};
            }
        }
        android.graphics.Point size = new android.graphics.Point();
        @SuppressWarnings("deprecation")
        android.view.Display display = getWindowManager().getDefaultDisplay();
        if (display != null) {
            getLegacyDisplaySize(display, size);
            if (size.x > 0 && size.y > 0) {
                return new int[]{size.x, size.y};
            }
        }
        return new int[]{0, 0};
    }

    @SuppressWarnings("deprecation")
    private void getLegacyDisplaySize(android.view.Display display, android.graphics.Point outSize) {
        display.getSize(outSize);
    }

    private int dpToPx(float dp) {
        return Math.max(1, Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics()
        )));
    }

    private void updateHorizontalPreviewBoxGeometry(View box, int heightProgress, int leftPercent, int rightPercent) {
        if (box == null) return;
        int[] bounds = getCurrentWindowBoundsSize();
        int screenWidth = bounds[0];
        int screenHeight = bounds[1];
        if (screenWidth <= 0 || screenHeight <= 0) return;

        float heightPercent = heightProgress / 10.0f;
        int calculatedHeight = Math.round(screenHeight * (heightPercent / 100.0f));
        int calculatedLeftMargin = Math.round(screenWidth * (leftPercent / 100.0f));
        int calculatedRightMargin = Math.round(screenWidth * (rightPercent / 100.0f));

        // Density-independent minimum so slider steps 1..16 remain visually distinct
        int minHeightPx = dpToPx(1f);
        if (calculatedHeight < minHeightPx) {
            calculatedHeight = minHeightPx;
        }

        ViewGroup.LayoutParams params = box.getLayoutParams();
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) params;
            lp.height = calculatedHeight;
            lp.leftMargin = calculatedLeftMargin;
            lp.rightMargin = calculatedRightMargin;
            box.setLayoutParams(lp);
        }
    }

    private void updateVerticalPreviewBoxGeometry(
            View box,
            int widthProgress,
            int verticalOffsetPercent,
            int topInsetPercent,
            int bottomInsetPercent
    ) {
        if (box == null) return;
        int[] bounds = getCurrentWindowBoundsSize();
        int screenWidth = bounds[0];
        int screenHeight = bounds[1];
        if (screenWidth <= 0 || screenHeight <= 0) return;

        float widthPercent = widthProgress / 10.0f;
        int calculatedWidth = Math.round(screenWidth * (widthPercent / 100.0f));
        // Density-independent minimum so slider steps 1..16 remain visually distinct
        int minWidthPx = dpToPx(1f);
        if (calculatedWidth < minWidthPx) {
            calculatedWidth = minWidthPx;
        }

        int baseTop = Math.round(screenHeight * (topInsetPercent / 100.0f));
        int baseBottom = Math.round(screenHeight * (1.0f - (bottomInsetPercent / 100.0f)));
        int calculatedHeight = baseBottom - baseTop;
        int minHeightPx = dpToPx(20f);
        if (calculatedHeight < minHeightPx) {
            calculatedHeight = minHeightPx;
        }
        if (calculatedHeight > screenHeight) {
            calculatedHeight = screenHeight;
        }

        int offsetPx = Math.round(screenHeight * (verticalOffsetPercent / 100.0f));
        int topMargin = baseTop + offsetPx;
        if (topMargin < 0) topMargin = 0;
        if (topMargin + calculatedHeight > screenHeight) {
            topMargin = Math.max(0, screenHeight - calculatedHeight);
        }

        ViewGroup.LayoutParams params = box.getLayoutParams();
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) params;
            lp.width = calculatedWidth;
            lp.height = calculatedHeight;
            lp.topMargin = topMargin;
            box.setLayoutParams(lp);
        }
    }

    private static class ScreenSlidePagerAdapter extends FragmentStateAdapter {
        public ScreenSlidePagerAdapter(AppCompatActivity fa) {
            super(fa);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new BottomBarFragment();
                case 1:
                    return new TopBarFragment();
                case 2:
                    return new LeftEdgeFragment();
                case 3:
                default:
                    return new RightEdgeFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 4;
        }
    }
}
