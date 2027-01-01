package com.mahadi.gesturelauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "GestureLauncherPrefs";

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

    // Preview Overlays
    private View topLivePreviewBox;
    private View bottomLivePreviewBox;
    private View leftLivePreviewBox;
    private View rightLivePreviewBox;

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
        boolean autoTheme = sharedPreferences.getBoolean("theme_auto", false);
        if (autoTheme) {
            if (AppCompatDelegate.getDefaultNightMode() != AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }
        } else {
            boolean isDark = sharedPreferences.getBoolean("dark_theme", true);
            if (isDark) {
                if (AppCompatDelegate.getDefaultNightMode() != AppCompatDelegate.MODE_NIGHT_YES) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                }
            } else {
                if (AppCompatDelegate.getDefaultNightMode() != AppCompatDelegate.MODE_NIGHT_NO) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
            }
        }

        androidx.activity.EdgeToEdge.enable(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        KeepAliveReceiver.scheduleKeepAlive(this);
        if (!BatteryOptimizationUtil.isIgnoringBatteryOptimizations(this)) {
            BatteryOptimizationUtil.showBatteryOptimizationDialog(this);
        }

        topLivePreviewBox = findViewById(R.id.top_live_preview_box);
        bottomLivePreviewBox = findViewById(R.id.bottom_live_preview_box);
        leftLivePreviewBox = findViewById(R.id.left_live_preview_box);
        rightLivePreviewBox = findViewById(R.id.right_live_preview_box);

        View rootLayout = findViewById(R.id.root_layout);
        View headerLayoutContainer = findViewById(R.id.header_layout_container);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);

        if (rootLayout != null) {
            ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
                int statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
                int navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;

                if (headerLayoutContainer != null) {
                    headerLayoutContainer.setPadding(
                            headerLayoutContainer.getPaddingLeft(),
                            statusBarTop,
                            headerLayoutContainer.getPaddingRight(),
                            headerLayoutContainer.getPaddingBottom()
                    );
                }

                if (bottomNavigation != null) {
                    bottomNavigation.setPadding(
                            bottomNavigation.getPaddingLeft(),
                            bottomNavigation.getPaddingTop(),
                            bottomNavigation.getPaddingRight(),
                            navBarBottom
                    );
                }
                return insets;
            });
        }

        ViewPager2 viewPager = findViewById(R.id.view_pager);

        androidx.appcompat.widget.AppCompatImageButton btnSettings = findViewById(R.id.btn_settings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> {
                android.content.Intent settingsIntent = new android.content.Intent(this, SettingsActivity.class);
                startActivity(settingsIntent);
            });
        }

        com.google.android.material.materialswitch.MaterialSwitch switchMasterEnabled = findViewById(R.id.switch_master_enabled);
        if (switchMasterEnabled != null) {
            switchMasterEnabled.setChecked(sharedPreferences.getBoolean("master_enabled", true));
            switchMasterEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
                sharedPreferences.edit().putBoolean("master_enabled", isChecked).apply();

                android.content.Intent intent = new android.content.Intent("com.mahadi.gesturelauncher.CONFIG_CHANGED");
                intent.setPackage(getPackageName());
                sendBroadcast(intent);

                updateAllPreviews();
            });
        }

        View headerIcon = findViewById(R.id.header_icon);
        if (headerIcon != null) {
            android.view.animation.AlphaAnimation anim = new android.view.animation.AlphaAnimation(1.0f, 0.4f);
            anim.setDuration(1500);
            anim.setRepeatMode(android.view.animation.Animation.REVERSE);
            anim.setRepeatCount(android.view.animation.Animation.INFINITE);
            headerIcon.startAnimation(anim);
        }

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
        com.google.android.material.materialswitch.MaterialSwitch switchMasterEnabled = findViewById(R.id.switch_master_enabled);
        if (switchMasterEnabled != null) {
            switchMasterEnabled.setChecked(sharedPreferences.getBoolean("master_enabled", true));
        }
        updateAllPreviews();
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

    private void updateHorizontalPreviewBoxGeometry(View box, int heightProgress, int leftPercent, int rightPercent) {
        if (box == null) return;
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;

        float heightPercent = heightProgress / 10.0f;
        int calculatedHeight = (int) (screenHeight * (heightPercent / 100.0f));
        int calculatedLeftMargin = (int) (screenWidth * (leftPercent / 100.0f));
        int calculatedRightMargin = (int) (screenWidth * (rightPercent / 100.0f));

        if (calculatedHeight < 30) {
            calculatedHeight = 30;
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
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;

        float widthPercent = widthProgress / 10.0f;
        int calculatedWidth = (int) (screenWidth * (widthPercent / 100.0f));
        if (calculatedWidth < 18) {
            calculatedWidth = 18;
        }

        int baseTop = (int) (screenHeight * (topInsetPercent / 100.0f));
        int baseBottom = (int) (screenHeight * (1.0f - (bottomInsetPercent / 100.0f)));
        int calculatedHeight = baseBottom - baseTop;
        if (calculatedHeight < 60) {
            calculatedHeight = 60;
        }
        if (calculatedHeight > screenHeight) {
            calculatedHeight = screenHeight;
        }

        int offsetPx = (int) (screenHeight * (verticalOffsetPercent / 100.0f));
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
