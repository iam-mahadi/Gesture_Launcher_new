package com.mahadi.gesturelauncher;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Shared thread-safe, Material 3 app picker dialog with ViewHolder,
 * dp-based sizing, icon caching, and live search filtering.
 */
public final class AppPickerDialogHelper {

    public interface OnAppSelectedListener {
        void onAppSelected(@NonNull MainActivity.AppInfo appInfo);
    }

    private static final int ICON_CACHE_MAX_ENTRIES = 128;
    private static final ExecutorService LOADER_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Drawable> ICON_CACHE = new LruCache<>(ICON_CACHE_MAX_ENTRIES);

    private AppPickerDialogHelper() {}

    public static void show(
            @NonNull Fragment fragment,
            @NonNull OnAppSelectedListener listener
    ) {
        Activity activity = fragment.getActivity();
        if (!isFragmentUiActive(fragment, activity)) {
            return;
        }

        final Context dialogContext = activity;
        final Context appContext = activity.getApplicationContext();

        final int surfaceColor = resolveThemeColor(dialogContext, com.google.android.material.R.attr.colorSurface);
        final int onSurfaceColor = resolveThemeColor(dialogContext, com.google.android.material.R.attr.colorOnSurface);
        final int onSurfaceVariantColor = resolveThemeColor(dialogContext, com.google.android.material.R.attr.colorOnSurfaceVariant);
        final int outlineVariantColor = resolveThemeColor(dialogContext, com.google.android.material.R.attr.colorOutlineVariant);

        final Dialog dialog = new Dialog(dialogContext);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final AtomicBoolean dismissed = new AtomicBoolean(false);
        dialog.setOnDismissListener(d -> dismissed.set(true));

        int padH = dpToPx(dialogContext, 16);
        int padTop = dpToPx(dialogContext, 20);
        int padBottom = dpToPx(dialogContext, 16);

        LinearLayout rootLayout = new LinearLayout(dialogContext);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(surfaceColor);
        rootLayout.setPadding(padH, padTop, padH, padBottom);

        TextView titleTv = new TextView(dialogContext);
        titleTv.setText(R.string.app_picker_dialog_title);
        titleTv.setTextColor(onSurfaceColor);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        titleTv.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        titleLp.bottomMargin = dpToPx(dialogContext, 12);
        titleTv.setLayoutParams(titleLp);
        rootLayout.addView(titleTv);

        TextInputLayout searchLayout = new TextInputLayout(
                dialogContext,
                null,
                com.google.android.material.R.attr.textInputOutlinedStyle
        );
        searchLayout.setHint(dialogContext.getString(R.string.app_picker_search_hint));
        searchLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        searchLp.bottomMargin = dpToPx(dialogContext, 12);
        searchLayout.setLayoutParams(searchLp);

        TextInputEditText searchEditText = new TextInputEditText(searchLayout.getContext());
        searchEditText.setSingleLine(true);
        searchEditText.setTextColor(onSurfaceColor);
        searchEditText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        searchLayout.addView(searchEditText);
        rootLayout.addView(searchLayout);

        final ProgressBar progressBar = new ProgressBar(
                dialogContext, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setIndeterminate(true);
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        progressLp.bottomMargin = dpToPx(dialogContext, 8);
        progressBar.setLayoutParams(progressLp);
        rootLayout.addView(progressBar);

        final TextView emptyView = new TextView(dialogContext);
        emptyView.setText(R.string.app_picker_empty);
        emptyView.setTextColor(onSurfaceVariantColor);
        emptyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(0, dpToPx(dialogContext, 24), 0, dpToPx(dialogContext, 24));
        emptyView.setVisibility(View.GONE);
        rootLayout.addView(emptyView);

        final ListView listView = new ListView(dialogContext);
        listView.setDivider(new ColorDrawable(outlineVariantColor));
        listView.setDividerHeight(Math.max(1, dpToPx(dialogContext, 0.5f)));
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setEmptyView(emptyView);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        );
        listView.setLayoutParams(listLp);
        rootLayout.addView(listView);

        final List<MainActivity.AppInfo> allApps = new ArrayList<>();
        final AppListAdapter adapter = new AppListAdapter(
                dialogContext, onSurfaceColor, onSurfaceVariantColor);
        listView.setAdapter(adapter);

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(allApps, s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (!isFragmentUiActive(fragment, fragment.getActivity()) || dismissed.get()) {
                return;
            }
            MainActivity.AppInfo selected = adapter.getItem(position);
            if (selected != null) {
                dialog.dismiss();
                listener.onAppSelected(selected);
            }
        });

        dialog.setContentView(rootLayout);
        Window window = dialog.getWindow();
        if (window != null) {
            int dialogHeight = Math.round(dialogContext.getResources().getDisplayMetrics().heightPixels * 0.72f);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, dialogHeight);
            window.setGravity(Gravity.BOTTOM);
            window.setBackgroundDrawable(new ColorDrawable(surfaceColor));
        }
        dialog.show();

        LOADER_EXECUTOR.execute(() -> {
            final List<MainActivity.AppInfo> loadedApps = loadInstalledApps(appContext);

            MAIN_HANDLER.post(() -> {
                Activity currentActivity = fragment.getActivity();
                if (dismissed.get()
                        || !isFragmentUiActive(fragment, currentActivity)
                        || !dialog.isShowing()
                        || dialog.getWindow() == null) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                allApps.clear();
                allApps.addAll(loadedApps);
                CharSequence query = searchEditText.getText();
                adapter.filter(allApps, query != null ? query.toString() : "");
            });
        });
    }

    @NonNull
    private static List<MainActivity.AppInfo> loadInstalledApps(@NonNull Context appContext) {
        List<MainActivity.AppInfo> apps = new ArrayList<>();
        try {
            PackageManager pm = appContext.getPackageManager();
            Intent queryIntent = new Intent(Intent.ACTION_MAIN, null);
            queryIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> resolves = pm.queryIntentActivities(queryIntent, 0);
            if (resolves == null) {
                return apps;
            }

            Collections.sort(resolves, (r1, r2) -> {
                String l1 = r1.loadLabel(pm).toString();
                String l2 = r2.loadLabel(pm).toString();
                return l1.compareToIgnoreCase(l2);
            });

            for (ResolveInfo ri : resolves) {
                if (ri.activityInfo == null) continue;
                String name = ri.loadLabel(pm).toString();
                String pkg = ri.activityInfo.packageName;
                Drawable icon = ICON_CACHE.get(pkg);
                if (icon == null) {
                    icon = ri.loadIcon(pm);
                    if (icon != null) {
                        ICON_CACHE.put(pkg, icon);
                    }
                }
                apps.add(new MainActivity.AppInfo(name, pkg, icon));
            }
        } catch (Throwable ignored) {
        }
        return apps;
    }

    private static boolean isFragmentUiActive(@NonNull Fragment fragment, @Nullable Activity activity) {
        return fragment.isAdded()
                && activity != null
                && !activity.isFinishing()
                && !activity.isDestroyed();
    }

    private static int dpToPx(@NonNull Context context, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()));
    }

    private static int resolveThemeColor(@NonNull Context context, int attrResId) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attrResId, tv, true)) {
            return tv.data;
        }
        return Color.BLACK;
    }

    private static final class ViewHolder {
        final ImageView iconView;
        final TextView nameView;
        final TextView packageView;

        ViewHolder(ImageView iconView, TextView nameView, TextView packageView) {
            this.iconView = iconView;
            this.nameView = nameView;
            this.packageView = packageView;
        }
    }

    private static final class AppListAdapter extends BaseAdapter {

        private final Context context;
        private final int onSurfaceColor;
        private final int onSurfaceVariantColor;
        private final int iconSizePx;
        private final int iconMarginEndPx;
        private final int rowPadH;
        private final int rowPadV;
        private final List<MainActivity.AppInfo> filtered = new ArrayList<>();

        AppListAdapter(@NonNull Context context, int onSurfaceColor, int onSurfaceVariantColor) {
            this.context = context;
            this.onSurfaceColor = onSurfaceColor;
            this.onSurfaceVariantColor = onSurfaceVariantColor;
            this.iconSizePx = dpToPx(context, 40);
            this.iconMarginEndPx = dpToPx(context, 12);
            this.rowPadH = dpToPx(context, 8);
            this.rowPadV = dpToPx(context, 10);
        }

        void filter(@NonNull List<MainActivity.AppInfo> source, @NonNull String query) {
            String trimmed = query.trim().toLowerCase(Locale.ROOT);
            filtered.clear();
            if (trimmed.isEmpty()) {
                filtered.addAll(source);
            } else {
                for (MainActivity.AppInfo info : source) {
                    if (info.label.toLowerCase(Locale.ROOT).contains(trimmed)
                            || info.packageName.toLowerCase(Locale.ROOT).contains(trimmed)) {
                        filtered.add(info);
                    }
                }
            }
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return filtered.size();
        }

        @Override
        @Nullable
        public MainActivity.AppInfo getItem(int position) {
            if (position < 0 || position >= filtered.size()) {
                return null;
            }
            return filtered.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(rowPadH, rowPadV, rowPadH, rowPadV);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(dpToPx(context, 56));

                ImageView iv = new ImageView(context);
                LinearLayout.LayoutParams ivParams = new LinearLayout.LayoutParams(iconSizePx, iconSizePx);
                ivParams.setMarginEnd(iconMarginEndPx);
                iv.setLayoutParams(ivParams);
                iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(iv);

                LinearLayout texts = new LinearLayout(context);
                texts.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams textsLp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                texts.setLayoutParams(textsLp);

                TextView nameTv = new TextView(context);
                nameTv.setTextColor(onSurfaceColor);
                nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                nameTv.setTypeface(null, Typeface.BOLD);
                texts.addView(nameTv);

                TextView pkgTv = new TextView(context);
                pkgTv.setTextColor(onSurfaceVariantColor);
                pkgTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                texts.addView(pkgTv);

                row.addView(texts);
                holder = new ViewHolder(iv, nameTv, pkgTv);
                row.setTag(holder);
                convertView = row;
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            MainActivity.AppInfo info = filtered.get(position);
            holder.iconView.setImageDrawable(info.icon);
            holder.nameView.setText(info.label);
            holder.packageView.setText(info.packageName);
            return convertView;
        }
    }
}
