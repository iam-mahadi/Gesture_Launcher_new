package com.mahadi.gesturelauncher;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.lang.reflect.Method;

/**
 * Triggers Google Circle to Search strictly in Non-Root mode by invoking
 * Android's VoiceInteractionManagerService via HiddenApiBypass + reflection,
 * mirroring the MiCTS VoiceInteractionSession trigger mechanism.
 */
public final class CircleToSearchHelper {

    public static final String GOOGLE_APP_PACKAGE = "com.google.android.googlequicksearchbox";
    private static final String TAG = "CircleToSearchHelper";

    private static final int FLAG_SHOW_WITH_ASSIST = 1;
    private static final int FLAG_SHOW_WITH_SCREENSHOT = 2;
    private static final int FLAG_SHOW_SOURCE_ASSIST_GESTURE = 4;
    private static final int CTS_FLAGS =
            FLAG_SHOW_WITH_ASSIST | FLAG_SHOW_WITH_SCREENSHOT | FLAG_SHOW_SOURCE_ASSIST_GESTURE;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private CircleToSearchHelper() {}

    public static boolean isGoogleAppInstalled(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(GOOGLE_APP_PACKAGE, PackageManager.PackageInfoFlags.of(0));
            } else {
                pm.getPackageInfo(GOOGLE_APP_PACKAGE, 0);
            }
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isGoogleDefaultAssistant(Context context) {
        try {
            String vis = Settings.Secure.getString(
                    context.getContentResolver(), "voice_interaction_service");
            if (vis != null && !vis.isEmpty()) {
                return vis.contains(GOOGLE_APP_PACKAGE);
            }
            String assistant = Settings.Secure.getString(
                    context.getContentResolver(), "assistant");
            if (assistant != null && !assistant.isEmpty()) {
                return assistant.contains(GOOGLE_APP_PACKAGE);
            }
            return false;
        } catch (Exception ignored) {
            // Some OEMs may restrict reading Secure keys; do not block execution
            return true;
        }
    }

    public static void ensureHiddenApiExemption() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                HiddenApiBypass.addHiddenApiExemptions(
                        "Landroid/os/ServiceManager;",
                        "Lcom/android/internal/app/"
                );
            } catch (Throwable ignored) {
            }
        }
    }

    @SuppressLint({"PrivateApi", "DiscouragedPrivateApi"})
    public static boolean trigger(Context context) {
        if (context == null) return false;

        if (!isGoogleAppInstalled(context)) {
            showToastOnMain(context, R.string.toast_cts_google_required, Toast.LENGTH_SHORT);
            return false;
        }

        ensureHiddenApiExemption();

        Bundle args = new Bundle();
        args.putLong("invocation_time_ms", SystemClock.elapsedRealtime());
        args.putInt("omni.entry_point", 1);

        try {
            Class<?> serviceManagerClass = Class.forName("android.os.ServiceManager");
            Method getServiceMethod = serviceManagerClass.getMethod("getService", String.class);
            IBinder binder = (IBinder) getServiceMethod.invoke(null, "voiceinteraction");

            if (binder == null) {
                showAssistantFallbackToast(context);
                return false;
            }

            Class<?> stubClass = Class.forName("com.android.internal.app.IVoiceInteractionManagerService$Stub");
            Method asInterfaceMethod = stubClass.getMethod("asInterface", IBinder.class);
            Object voiceInteractionService = asInterfaceMethod.invoke(null, binder);

            if (voiceInteractionService == null) {
                showAssistantFallbackToast(context);
                return false;
            }

            String attributionTag = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                try {
                    attributionTag = context.getAttributionTag();
                } catch (Throwable ignored) {
                }
            }

            boolean invoked = invokeShowSessionFromSession(voiceInteractionService, args, attributionTag);
            if (!invoked) {
                invoked = invokeShowSessionForActiveService(voiceInteractionService, args, attributionTag);
            }

            if (!invoked) {
                showAssistantFallbackToast(context);
            }
            return invoked;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to trigger Circle to Search", t);
            showAssistantFallbackToast(context);
            return false;
        }
    }

    private static boolean invokeShowSessionFromSession(
            Object service,
            Bundle args,
            String attributionTag
    ) {
        Class<?> serviceClass = service.getClass();

        // Android 11+ (API 30+): showSessionFromSession(IBinder, Bundle, int, String)
        try {
            Method method = serviceClass.getMethod(
                    "showSessionFromSession",
                    IBinder.class,
                    Bundle.class,
                    int.class,
                    String.class
            );
            Object result = method.invoke(service, null, args, CTS_FLAGS, attributionTag);
            if (result instanceof Boolean) {
                return (Boolean) result;
            }
            return true;
        } catch (NoSuchMethodException ignored) {
            // Try legacy 3-argument signature below
        } catch (Throwable t) {
            Log.w(TAG, "showSessionFromSession (4-arg) invocation failed", t);
        }

        // Android 6-10 (API 23-29): showSessionFromSession(IBinder, Bundle, int)
        try {
            Method method = serviceClass.getMethod(
                    "showSessionFromSession",
                    IBinder.class,
                    Bundle.class,
                    int.class
            );
            Object result = method.invoke(service, null, args, CTS_FLAGS);
            if (result instanceof Boolean) {
                return (Boolean) result;
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "showSessionFromSession (3-arg) invocation failed", t);
        }

        return false;
    }

    private static boolean invokeShowSessionForActiveService(
            Object service,
            Bundle args,
            String attributionTag
    ) {
        Class<?> serviceClass = service.getClass();

        // Android 11+ signature: showSessionForActiveService(Bundle, int, String, IVoiceInteractionSessionShowCallback, IBinder)
        try {
            Class<?> callbackClass = Class.forName(
                    "com.android.internal.app.IVoiceInteractionSessionShowCallback");
            Method method = serviceClass.getMethod(
                    "showSessionForActiveService",
                    Bundle.class,
                    int.class,
                    String.class,
                    callbackClass,
                    IBinder.class
            );
            Object result = method.invoke(service, args, CTS_FLAGS, attributionTag, null, null);
            if (result instanceof Boolean) {
                return (Boolean) result;
            }
            return true;
        } catch (Throwable ignored) {
        }

        // Android 9-10 signature: showSessionForActiveService(Bundle, int, IVoiceInteractionSessionShowCallback, IBinder)
        try {
            Class<?> callbackClass = Class.forName(
                    "com.android.internal.app.IVoiceInteractionSessionShowCallback");
            Method method = serviceClass.getMethod(
                    "showSessionForActiveService",
                    Bundle.class,
                    int.class,
                    callbackClass,
                    IBinder.class
            );
            Object result = method.invoke(service, args, CTS_FLAGS, null, null);
            if (result instanceof Boolean) {
                return (Boolean) result;
            }
            return true;
        } catch (Throwable ignored) {
        }

        return false;
    }

    private static void showAssistantFallbackToast(Context context) {
        int messageRes = isGoogleDefaultAssistant(context)
                ? R.string.toast_cts_start_failed
                : R.string.toast_cts_set_default_assistant;
        showToastOnMain(context, messageRes, Toast.LENGTH_LONG);
    }

    private static void showToastOnMain(Context context, int messageRes, int duration) {
        final Context appContext = context.getApplicationContext();
        MAIN_HANDLER.post(() -> Toast.makeText(appContext, messageRes, duration).show());
    }

    public static void openAssistantSettings(Context context) {
        try {
            Intent intent = new Intent(Settings.ACTION_VOICE_INPUT_SETTINGS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            try {
                Intent fallback = new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS);
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(fallback);
            } catch (Exception ignored) {
            }
        }
    }
}
