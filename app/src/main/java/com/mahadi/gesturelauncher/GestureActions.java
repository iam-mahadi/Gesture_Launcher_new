package com.mahadi.gesturelauncher;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import androidx.annotation.NonNull;

import java.util.Arrays;
import java.util.List;

/**
 * Shared gesture action definitions and filter-free dropdown adapter
 * so AutoCompleteTextView always displays every option even after rotation.
 */
public final class GestureActions {

    public static final String[] ACTION_VALUES = {
            "none_disabled",
            "launch_app",
            "screenshot",
            "notifications",
            "lock_screen",
            "volume_up",
            "volume_down",
            "brightness_up",
            "brightness_down",
            "screen_rotation_toggle",
            "quick_notes",
            "circle_to_search",
            ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER
    };

    private GestureActions() {}

    @NonNull
    public static String[] getDisplayNames(@NonNull Context context) {
        return context.getResources().getStringArray(R.array.gesture_actions_display);
    }

    public static int indexOf(String value) {
        if (value == null) return 0;
        for (int i = 0; i < ACTION_VALUES.length; i++) {
            if (ACTION_VALUES[i].equals(value)) {
                return i;
            }
        }
        return 0;
    }

    @NonNull
    public static String valueAt(int position) {
        if (position < 0 || position >= ACTION_VALUES.length) {
            return ACTION_VALUES[0];
        }
        return ACTION_VALUES[position];
    }

    @NonNull
    public static ArrayAdapter<String> createDropdownAdapter(@NonNull Context context) {
        List<String> items = Arrays.asList(getDisplayNames(context));
        return new NoFilterArrayAdapter(context, R.layout.dropdown_item, items);
    }

    private static final class NoFilterArrayAdapter extends ArrayAdapter<String> {
        private final List<String> allItems;
        private final Filter noFilter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                results.values = allItems;
                results.count = allItems.size();
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                notifyDataSetChanged();
            }
        };

        NoFilterArrayAdapter(@NonNull Context context, int resource, @NonNull List<String> items) {
            super(context, resource, items);
            this.allItems = items;
        }

        @NonNull
        @Override
        public Filter getFilter() {
            return noFilter;
        }
    }
}
