package com.korkutsoftware.hilalim;

import android.app.ActivityManager;
import android.app.Application;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

/**
 * Global application class that captures uncaught exceptions and checks
 * previous-session ANR / crash exit reasons (API 30+) without swallowing
 * reports intended for Google Play Console (Android Vitals).
 */
public class HilalimApplication extends Application {

    private static final String TAG = "HilalimCrashMonitor";
    private static final String PREFS_DIAGNOSTICS = "hilalim_diagnostics";
    private static final String KEY_LAST_CRASH = "last_crash_report";
    private static final String KEY_LAST_CRASH_TIME = "last_crash_time";
    private static final String KEY_LAST_EXIT_REASON = "last_exit_reason";
    private static final String KEY_LAST_EXIT_TIME = "last_exit_time";

    @Override
    public void onCreate() {
        super.onCreate();
        installCrashHandler();
        inspectLastExitReason();
    }

    private void installCrashHandler() {
        final Thread.UncaughtExceptionHandler defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                saveCrashReport(thread, throwable);
                // Firebase Crashlytics eklendiğinde:
                // FirebaseCrashlytics.getInstance().recordException(throwable);
            } catch (Throwable ignored) {
            } finally {
                // Google Play Console (Android Vitals) çökme raporunu alabilsin diye
                // varsayılan sistem işleyicisine mutlaka devrediyoruz.
                if (defaultHandler != null) {
                    defaultHandler.uncaughtException(thread, throwable);
                }
            }
        });
    }

    private void saveCrashReport(Thread thread, Throwable throwable) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        String stackTrace = sw.toString();
        if (stackTrace.length() > 4000) {
            stackTrace = stackTrace.substring(0, 4000);
        }

        String summary = "Thread: " + thread.getName()
                + " | v" + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")\n"
                + stackTrace;

        Log.e(TAG, "Uncaught exception captured:\n" + summary);

        SharedPreferences prefs = getSharedPreferences(PREFS_DIAGNOSTICS, MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_LAST_CRASH, summary)
                .putLong(KEY_LAST_CRASH_TIME, System.currentTimeMillis())
                .commit();
    }

    private void inspectLastExitReason() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        try {
            ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) return;
            List<ApplicationExitInfo> reasons = am.getHistoricalProcessExitReasons(getPackageName(), 0, 5);
            if (reasons == null || reasons.isEmpty()) return;

            ApplicationExitInfo latest = reasons.get(0);
            int reason = latest.getReason();
            if (reason == ApplicationExitInfo.REASON_ANR
                    || reason == ApplicationExitInfo.REASON_CRASH
                    || reason == ApplicationExitInfo.REASON_CRASH_NATIVE) {
                SharedPreferences prefs = getSharedPreferences(PREFS_DIAGNOSTICS, MODE_PRIVATE);
                long lastRecorded = prefs.getLong(KEY_LAST_EXIT_TIME, 0L);
                if (latest.getTimestamp() > lastRecorded) {
                    String label = (reason == ApplicationExitInfo.REASON_ANR) ? "ANR"
                            : (reason == ApplicationExitInfo.REASON_CRASH_NATIVE) ? "NATIVE_CRASH"
                            : "CRASH";
                    String desc = latest.getDescription() != null ? latest.getDescription() : "";
                    String report = label + " | " + desc;
                    Log.w(TAG, "Previous exit detected: " + report);
                    prefs.edit()
                            .putString(KEY_LAST_EXIT_REASON, report)
                            .putLong(KEY_LAST_EXIT_TIME, latest.getTimestamp())
                            .apply();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static String getLastCrashReport(Context context) {
        if (context == null) return null;
        return context.getSharedPreferences(PREFS_DIAGNOSTICS, MODE_PRIVATE)
                .getString(KEY_LAST_CRASH, null);
    }

    public static String getLastExitReason(Context context) {
        if (context == null) return null;
        return context.getSharedPreferences(PREFS_DIAGNOSTICS, MODE_PRIVATE)
                .getString(KEY_LAST_EXIT_REASON, null);
    }
}
