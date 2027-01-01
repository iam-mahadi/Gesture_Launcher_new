package com.mahadi.gesturelauncher;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import rikka.shizuku.Shizuku;

public final class ShizukuRunnerManager {

    public static final String ACTION_ADDITIONAL_RUNNER = "ACTION_ADDITIONAL_RUNNER";
    private static final String PREFS_NAME = "GestureLauncherPrefs";
    private static final String KEY_PREFIX = "additional_runner_cmd_";
    private static final String USER_SERVICE_TAG = "gesture_launcher_shell_runner";

    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object LOCK = new Object();

    private static volatile IShellUserService shellUserService;
    private static volatile CountDownLatch bindLatch;
    private static volatile ServiceConnection activeConnection;

    private ShizukuRunnerManager() {}

    public static String getCommandKey(String zone, String gesture) {
        return KEY_PREFIX + zone + "_" + gesture;
    }

    @NonNull
    public static String getSavedCommand(Context context, String zone, String gesture) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String cmd = prefs.getString(getCommandKey(zone, gesture), "");
        return cmd != null ? cmd : "";
    }

    public static void saveCommand(Context context, String zone, String gesture, String command) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(getCommandKey(zone, gesture), command != null ? command : "").apply();
    }

    public static void showCommandDialog(
            @NonNull Context context,
            @NonNull String zone,
            @NonNull String gesture,
            @NonNull String gestureLabel,
            @Nullable Runnable onSaved
    ) {
        int padH = dpToPx(context, 20);
        int padV = dpToPx(context, 8);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padH, padV, padH, 0);

        TextView helperText = new TextView(context);
        helperText.setText(context.getString(R.string.additional_runner_dialog_helper));
        helperText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        helperText.setTextColor(resolveThemeColor(context, com.google.android.material.R.attr.colorOnSurfaceVariant));
        LinearLayout.LayoutParams helperLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        helperLp.bottomMargin = dpToPx(context, 12);
        helperText.setLayoutParams(helperLp);
        container.addView(helperText);

        TextInputLayout inputLayout = new TextInputLayout(
                context,
                null,
                com.google.android.material.R.attr.textInputOutlinedStyle
        );
        inputLayout.setHint(context.getString(R.string.additional_runner_dialog_hint));
        inputLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);

        final TextInputEditText editText = new TextInputEditText(inputLayout.getContext());
        editText.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        editText.setMinLines(4);
        editText.setMaxLines(10);
        editText.setGravity(Gravity.TOP | Gravity.START);
        editText.setImeOptions(EditorInfo.IME_FLAG_NO_ENTER_ACTION);

        String existing = getSavedCommand(context, zone, gesture);
        editText.setText(existing);
        editText.setSelection(existing.length());

        inputLayout.addView(editText);
        container.addView(inputLayout);

        new MaterialAlertDialogBuilder(context)
                .setTitle(context.getString(R.string.additional_runner_dialog_title) + " • " + gestureLabel)
                .setView(container)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String cmd = editText.getText() != null ? editText.getText().toString().trim() : "";
                    saveCommand(context, zone, gesture, cmd);
                    if (onSaved != null) {
                        onSaved.run();
                    }
                    Toast.makeText(context, "Command saved", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    public static void executeCommandForSlot(
            @NonNull Context context,
            @NonNull String zone,
            @NonNull String gesture
    ) {
        final Context appContext = context.getApplicationContext();
        final String command = getSavedCommand(appContext, zone, gesture).trim();
        if (command.isEmpty()) {
            postToast(appContext, "No Additional Runner command set for this gesture");
            return;
        }

        // Offload execution to a background thread off the UI/touch thread
        EXECUTOR.execute(() -> {
            try {
                if (!Shizuku.pingBinder()) {
                    postToast(appContext, "Shizuku service is not running");
                    return;
                }
                if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                    postToast(appContext, "Shizuku permission required. Open Settings -> Shizuku Family.");
                    return;
                }
            } catch (Throwable t) {
                postToast(appContext, "Shizuku unavailable: " + safeMsg(t));
                return;
            }

            // Primary: Direct Shizuku process execution via reflection
            try {
                executeViaDirectProcess(command);
                return;
            } catch (Throwable t) {
                // Secondary fallback: Try via user service
                String userServiceResult = executeViaUserService(appContext, command);
                if (userServiceResult != null) {
                    if (!userServiceResult.startsWith("OK:")) {
                        postToast(appContext, "Runner error: " + userServiceResult);
                    }
                    return;
                }
                postToast(appContext, "Command failed: " + safeMsg(t));
            }
        });
    }

    private static void executeViaDirectProcess(@NonNull String command) throws Exception {
        Method newProcessMethod = Shizuku.class.getDeclaredMethod(
                "newProcess",
                String[].class,
                String[].class,
                String.class
        );
        newProcessMethod.setAccessible(true);
        Process process = (Process) newProcessMethod.invoke(
                null,
                new String[]{"sh", "-c", command},
                null,
                null
        );
        if (process == null) {
            throw new IllegalStateException("Shizuku process returned null");
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
             BufferedReader errReader = new BufferedReader(
                     new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
            while (reader.readLine() != null) {
                // Drain stdout
            }
            StringBuilder errOut = new StringBuilder();
            String errLine;
            while ((errLine = errReader.readLine()) != null && errOut.length() < 256) {
                if (errOut.length() > 0) {
                    errOut.append(' ');
                }
                errOut.append(errLine);
            }
            int code = process.waitFor();
            if (code != 0 && errOut.length() > 0) {
                throw new IllegalStateException("Exit " + code + ": " + errOut);
            }
        } finally {
            process.destroy();
        }
    }

    @Nullable
    private static String executeViaUserService(@NonNull Context appContext, @NonNull String command) {
        try {
            IShellUserService service = getOrBindUserService(appContext);
            if (service == null || !service.asBinder().isBinderAlive()) {
                synchronized (LOCK) {
                    shellUserService = null;
                }
                service = getOrBindUserService(appContext);
            }
            if (service != null) {
                return service.runCommand(command);
            }
        } catch (Throwable t) {
            synchronized (LOCK) {
                shellUserService = null;
            }
        }
        return null;
    }

    @Nullable
    private static IShellUserService getOrBindUserService(@NonNull Context appContext) {
        IShellUserService current = shellUserService;
        if (current != null && current.asBinder().isBinderAlive()) {
            return current;
        }

        CountDownLatch latchToAwait;
        boolean shouldBind = false;
        synchronized (LOCK) {
            if (shellUserService != null && shellUserService.asBinder().isBinderAlive()) {
                return shellUserService;
            }
            if (bindLatch == null || bindLatch.getCount() == 0) {
                bindLatch = new CountDownLatch(1);
                shouldBind = true;
            }
            latchToAwait = bindLatch;
        }

        if (shouldBind) {
            ServiceConnection connection = new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder binder) {
                    synchronized (LOCK) {
                        if (binder != null && binder.pingBinder()) {
                            shellUserService = IShellUserService.Stub.asInterface(binder);
                        }
                        if (bindLatch != null) {
                            bindLatch.countDown();
                        }
                    }
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                    synchronized (LOCK) {
                        shellUserService = null;
                        activeConnection = null;
                        if (bindLatch != null) {
                            bindLatch.countDown();
                        }
                    }
                }
            };
            activeConnection = connection;

            Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(
                    new ComponentName(appContext.getPackageName(), ShellUserService.class.getName())
            )
                    .daemon(false)
                    .processNameSuffix("runner")
                    .tag(USER_SERVICE_TAG)
                    .debuggable(false)
                    .version(1);

            MAIN_HANDLER.post(() -> {
                try {
                    Shizuku.bindUserService(args, connection);
                } catch (Throwable t) {
                    synchronized (LOCK) {
                        if (bindLatch != null) {
                            bindLatch.countDown();
                        }
                    }
                }
            });
        }

        try {
            latchToAwait.await(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return shellUserService;
    }

    private static void postToast(Context appContext, String msg) {
        MAIN_HANDLER.post(() -> Toast.makeText(appContext, msg, Toast.LENGTH_SHORT).show());
    }

    private static String safeMsg(Throwable t) {
        return t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
    }

    private static int dpToPx(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    private static int resolveThemeColor(Context context, int attrResId) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attrResId, tv, true)) {
            return tv.data;
        }
        return 0xFF64748B;
    }
}
