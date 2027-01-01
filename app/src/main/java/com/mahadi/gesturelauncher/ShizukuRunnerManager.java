package com.mahadi.gesturelauncher;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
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
import java.util.concurrent.atomic.AtomicBoolean;

import rikka.shizuku.Shizuku;

public final class ShizukuRunnerManager {

    public static final String ACTION_ADDITIONAL_RUNNER = "ACTION_ADDITIONAL_RUNNER";
    private static final String TAG = "ShizukuRunnerManager";
    private static final String RUNNER_PREFS_NAME = PrefsKeys.RUNNER_PREFS_NAME;
    private static final String LEGACY_PREFS_NAME = PrefsKeys.PREFS_NAME;
    private static final String KEY_PREFIX = PrefsKeys.KEY_ADDITIONAL_RUNNER_PREFIX;
    private static final String USER_SERVICE_TAG = "gesture_launcher_shell_runner";
    private static final long COMMAND_TIMEOUT_SECONDS = 15L;
    private static final int MAX_STDERR_CHARS = 256;

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static volatile Handler mainHandler;
    private static final Object LOCK = new Object();

    private static final class BindAttempt {
        final CountDownLatch latch = new CountDownLatch(1);
        final Shizuku.UserServiceArgs args;
        ServiceConnection connection;

        BindAttempt(Shizuku.UserServiceArgs args) {
            this.args = args;
        }
    }

    private static volatile IShellUserService shellUserService;
    private static volatile BindAttempt activeBindAttempt;
    private static volatile ServiceConnection activeConnection;
    private static volatile Shizuku.UserServiceArgs activeUserServiceArgs;

    private ShizukuRunnerManager() {}

    public static String getCommandKey(String zone, String gesture) {
        return KEY_PREFIX + zone + "_" + gesture;
    }

    @NonNull
    public static String getSavedCommand(Context context, String zone, String gesture) {
        String key = getCommandKey(zone, gesture);
        SharedPreferences runnerPrefs = context.getSharedPreferences(RUNNER_PREFS_NAME, Context.MODE_PRIVATE);
        if (runnerPrefs.contains(key)) {
            String cmd = runnerPrefs.getString(key, "");
            return cmd != null ? cmd : "";
        }
        // One-time migration from legacy GestureLauncherPrefs so existing commands are preserved
        SharedPreferences legacyPrefs = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE);
        if (legacyPrefs.contains(key)) {
            String legacyCmd = legacyPrefs.getString(key, "");
            String normalized = legacyCmd != null ? legacyCmd : "";
            runnerPrefs.edit().putString(key, normalized).apply();
            legacyPrefs.edit().remove(key).apply();
            return normalized;
        }
        return "";
    }

    public static void saveCommand(Context context, String zone, String gesture, String command) {
        String key = getCommandKey(zone, gesture);
        SharedPreferences runnerPrefs = context.getSharedPreferences(RUNNER_PREFS_NAME, Context.MODE_PRIVATE);
        runnerPrefs.edit().putString(key, command != null ? command : "").apply();
        // Clean up any legacy copy left in GestureLauncherPrefs
        SharedPreferences legacyPrefs = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE);
        if (legacyPrefs.contains(key)) {
            legacyPrefs.edit().remove(key).apply();
        }
    }

    public static boolean isShizukuAvailable() {
        try {
            return Shizuku.isPreV11() || Shizuku.pingBinder();
        } catch (Throwable t) {
            Log.w(TAG, "Failed to query Shizuku availability", t);
            return false;
        }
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
        helperLp.bottomMargin = dpToPx(context, 8);
        helperText.setLayoutParams(helperLp);
        container.addView(helperText);

        // Security warning banner for privileged sh -c execution
        TextView warningView = new TextView(context);
        warningView.setText(context.getString(R.string.additional_runner_warning));
        warningView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        warningView.setTextColor(resolveThemeColor(context, com.google.android.material.R.attr.colorOnErrorContainer));
        int warnPadH = dpToPx(context, 12);
        int warnPadV = dpToPx(context, 8);
        warningView.setPadding(warnPadH, warnPadV, warnPadH, warnPadV);
        GradientDrawable warnBg = new GradientDrawable();
        warnBg.setCornerRadius(dpToPx(context, 10));
        warnBg.setColor(resolveThemeColor(context, com.google.android.material.R.attr.colorErrorContainer));
        warningView.setBackground(warnBg);
        LinearLayout.LayoutParams warnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        warnLp.bottomMargin = dpToPx(context, 12);
        warningView.setLayoutParams(warnLp);
        container.addView(warningView);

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

        LinearLayout testRow = new LinearLayout(context);
        testRow.setOrientation(LinearLayout.HORIZONTAL);
        testRow.setGravity(Gravity.END);
        LinearLayout.LayoutParams testRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        testRowLp.topMargin = dpToPx(context, 8);
        testRow.setLayoutParams(testRowLp);

        MaterialButton btnTest = new MaterialButton(
                context,
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
        );
        btnTest.setText(R.string.action_test);
        btnTest.setMinimumHeight(dpToPx(context, 48));
        btnTest.setOnClickListener(v -> {
            String cmd = editText.getText() != null ? editText.getText().toString().trim() : "";
            if (cmd.isEmpty()) {
                Toast.makeText(context, R.string.toast_runner_no_command, Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(context, R.string.toast_runner_test_started, Toast.LENGTH_SHORT).show();
            executeRawCommand(context, cmd, true);
        });
        testRow.addView(btnTest);
        container.addView(testRow);

        new MaterialAlertDialogBuilder(context)
                .setTitle(context.getString(
                        R.string.additional_runner_dialog_title_format,
                        context.getString(R.string.additional_runner_dialog_title),
                        gestureLabel
                ))
                .setView(container)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String cmd = editText.getText() != null ? editText.getText().toString().trim() : "";
                    saveCommand(context, zone, gesture, cmd);
                    if (onSaved != null) {
                        onSaved.run();
                    }
                    Toast.makeText(context, R.string.toast_runner_command_saved, Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(R.string.action_clear, (dialog, which) -> {
                    saveCommand(context, zone, gesture, "");
                    if (onSaved != null) {
                        onSaved.run();
                    }
                    Toast.makeText(context, R.string.toast_runner_command_cleared, Toast.LENGTH_SHORT).show();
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
            postToast(appContext, appContext.getString(R.string.toast_runner_no_command));
            return;
        }
        executeRawCommand(appContext, command, false);
    }

    private static void executeRawCommand(
            @NonNull Context context,
            @NonNull String command,
            boolean notifyOnSuccess
    ) {
        final Context appContext = context.getApplicationContext();
        // Offload execution to a bounded background pool off the UI/touch thread
        EXECUTOR.execute(() -> {
            try {
                if (!isShizukuAvailable()) {
                    postToast(appContext, appContext.getString(R.string.toast_runner_service_not_running));
                    return;
                }
                if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                    postToast(appContext, appContext.getString(R.string.toast_runner_permission_required));
                    return;
                }
            } catch (Throwable t) {
                Log.w(TAG, "Shizuku check failed", t);
                postToast(appContext, appContext.getString(R.string.toast_runner_shizuku_unavailable, safeMsg(t)));
                return;
            }

            // Step 1: Attempt to spawn via Shizuku.newProcess reflection.
            // Only fall back to UserService if spawning itself fails (missing/unavailable reflection API).
            Process process;
            try {
                process = spawnDirectProcess(command);
            } catch (Throwable spawnError) {
                Log.w(TAG, "Direct Shizuku.newProcess unavailable; falling back to UserService", spawnError);
                String userServiceResult = executeViaUserService(appContext, command);
                if (userServiceResult != null) {
                    if (userServiceResult.startsWith("OK:")) {
                        if (notifyOnSuccess) {
                            postToast(appContext, appContext.getString(R.string.toast_runner_test_success));
                        }
                    } else {
                        postToast(appContext, appContext.getString(R.string.toast_runner_error, userServiceResult));
                    }
                    return;
                }
                postToast(appContext, appContext.getString(R.string.toast_runner_command_failed, safeMsg(spawnError)));
                return;
            }

            // Step 2: Command has started — never fall back to UserService to prevent double execution.
            try {
                executeStartedProcess(appContext, process, notifyOnSuccess);
            } catch (Throwable execError) {
                Log.e(TAG, "Failed while monitoring runner process", execError);
                postToast(appContext, appContext.getString(R.string.toast_runner_command_failed, safeMsg(execError)));
            }
        });
    }

    @NonNull
    private static Process spawnDirectProcess(@NonNull String command) throws Exception {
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
        return process;
    }

    private static void executeStartedProcess(
            @NonNull Context appContext,
            @NonNull Process process,
            boolean notifyOnSuccess
    ) {
        final StringBuilder errOut = new StringBuilder();
        Thread stdoutThread = new Thread(() -> drainStdout(process), "shizuku-stdout-drain");
        Thread stderrThread = new Thread(() -> drainStderr(process, errOut), "shizuku-stderr-drain");
        stdoutThread.setDaemon(true);
        stderrThread.setDaemon(true);
        stdoutThread.start();
        stderrThread.start();

        try {
            boolean finished = awaitProcess(process, COMMAND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                destroyProcessForcibly(process);
                joinQuietly(stdoutThread, 500L);
                joinQuietly(stderrThread, 500L);
                postToast(appContext, appContext.getString(R.string.toast_runner_timed_out));
                return;
            }

            joinQuietly(stdoutThread, 1000L);
            joinQuietly(stderrThread, 1000L);

            int code = process.exitValue();
            if (code != 0) {
                String details;
                synchronized (errOut) {
                    details = errOut.toString().trim();
                }
                String msg = details.isEmpty() ? ("Exit " + code) : ("Exit " + code + ": " + details);
                postToast(appContext, appContext.getString(R.string.toast_runner_error, msg));
            } else if (notifyOnSuccess) {
                postToast(appContext, appContext.getString(R.string.toast_runner_test_success));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            destroyProcessForcibly(process);
            postToast(appContext, appContext.getString(R.string.toast_runner_command_failed, safeMsg(e)));
        } finally {
            try {
                process.destroy();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void drainStdout(@NonNull Process process) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            while (reader.readLine() != null) {
                // Drain stdout continuously so the pipe buffer never stalls
            }
        } catch (Throwable ignored) {
        }
    }

    private static void drainStderr(@NonNull Process process, @NonNull StringBuilder errOut) {
        try (BufferedReader errReader = new BufferedReader(
                new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
            String errLine;
            while ((errLine = errReader.readLine()) != null) {
                synchronized (errOut) {
                    if (errOut.length() < MAX_STDERR_CHARS) {
                        if (errOut.length() > 0) {
                            errOut.append(' ');
                        }
                        int remaining = MAX_STDERR_CHARS - errOut.length();
                        if (errLine.length() <= remaining) {
                            errOut.append(errLine);
                        } else {
                            errOut.append(errLine, 0, remaining);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean awaitProcess(@NonNull Process process, long timeout, @NonNull TimeUnit unit)
            throws InterruptedException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return process.waitFor(timeout, unit);
        }
        // API 24-25 fallback: poll exitValue() on a daemon thread without exceeding the timeout
        final CountDownLatch exitLatch = new CountDownLatch(1);
        final AtomicBoolean completed = new AtomicBoolean(false);
        Thread waiter = new Thread(() -> {
            try {
                process.waitFor();
                completed.set(true);
            } catch (InterruptedException ignored) {
            } finally {
                exitLatch.countDown();
            }
        }, "shizuku-proc-waiter");
        waiter.setDaemon(true);
        waiter.start();
        boolean signaled = exitLatch.await(timeout, unit);
        if (!signaled) {
            waiter.interrupt();
            return false;
        }
        return completed.get();
    }

    private static void destroyProcessForcibly(@NonNull Process process) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                process.destroyForcibly();
            } else {
                process.destroy();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void joinQuietly(@NonNull Thread thread, long millis) {
        try {
            thread.join(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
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

    public static void unbind() {
        final ServiceConnection connectionToUnbind;
        final Shizuku.UserServiceArgs argsToUnbind;
        final BindAttempt attemptToRelease;
        synchronized (LOCK) {
            connectionToUnbind = activeConnection;
            argsToUnbind = activeUserServiceArgs;
            attemptToRelease = activeBindAttempt;
            shellUserService = null;
            activeConnection = null;
            activeUserServiceArgs = null;
            activeBindAttempt = null;
        }
        if (attemptToRelease != null) {
            attemptToRelease.latch.countDown();
        }
        if (connectionToUnbind != null && argsToUnbind != null) {
            getMainHandler().post(() -> {
                try {
                    Shizuku.unbindUserService(argsToUnbind, connectionToUnbind, true);
                } catch (Throwable ignored) {
                }
            });
        }
    }

    @Nullable
    private static IShellUserService getOrBindUserService(@NonNull Context appContext) {
        IShellUserService current = shellUserService;
        if (current != null && current.asBinder().isBinderAlive()) {
            return current;
        }

        final BindAttempt attempt;
        final boolean shouldBind;
        synchronized (LOCK) {
            current = shellUserService;
            if (current != null && current.asBinder().isBinderAlive()) {
                return current;
            }
            if (activeBindAttempt != null) {
                attempt = activeBindAttempt;
                shouldBind = false;
            } else {
                Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(
                        new ComponentName(appContext.getPackageName(), ShellUserService.class.getName())
                )
                        .daemon(false)
                        .processNameSuffix("runner")
                        .tag(USER_SERVICE_TAG)
                        .debuggable(false)
                        .version(1);
                attempt = new BindAttempt(args);
                activeBindAttempt = attempt;
                shouldBind = true;
            }
        }

        if (shouldBind) {
            final ServiceConnection connection = new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder binder) {
                    synchronized (LOCK) {
                        if (binder != null && binder.pingBinder()) {
                            shellUserService = IShellUserService.Stub.asInterface(binder);
                            activeConnection = this;
                            activeUserServiceArgs = attempt.args;
                        }
                        if (activeBindAttempt == attempt) {
                            activeBindAttempt = null;
                        }
                    }
                    attempt.latch.countDown();
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                    synchronized (LOCK) {
                        if (activeConnection == this) {
                            shellUserService = null;
                            activeConnection = null;
                            activeUserServiceArgs = null;
                        }
                        if (activeBindAttempt == attempt) {
                            activeBindAttempt = null;
                        }
                    }
                    attempt.latch.countDown();
                }
            };
            attempt.connection = connection;

            getMainHandler().post(() -> {
                try {
                    Shizuku.bindUserService(attempt.args, connection);
                } catch (Throwable t) {
                    synchronized (LOCK) {
                        if (activeConnection == connection) {
                            activeConnection = null;
                            activeUserServiceArgs = null;
                        }
                        if (activeBindAttempt == attempt) {
                            activeBindAttempt = null;
                        }
                    }
                    attempt.latch.countDown();
                }
            });
        }

        try {
            boolean completed = attempt.latch.await(3, TimeUnit.SECONDS);
            if (!completed) {
                synchronized (LOCK) {
                    if (activeBindAttempt == attempt) {
                        activeBindAttempt = null;
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            synchronized (LOCK) {
                if (activeBindAttempt == attempt) {
                    activeBindAttempt = null;
                }
            }
        }
        return shellUserService;
    }

    private static Handler getMainHandler() {
        Handler handler = mainHandler;
        if (handler == null) {
            synchronized (LOCK) {
                handler = mainHandler;
                if (handler == null) {
                    handler = new Handler(Looper.getMainLooper());
                    mainHandler = handler;
                }
            }
        }
        return handler;
    }

    private static void postToast(Context appContext, String msg) {
        getMainHandler().post(() -> Toast.makeText(appContext, msg, Toast.LENGTH_SHORT).show());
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
