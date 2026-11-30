package com.marianhello.bgloc.service;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.os.Build;

import java.util.List;

/**
 * Tells a system kill (memory, crash) from a user exit (Force stop, removal from Recents,
 * vendor task killers) for the previous process of this app.
 */
final class ProcessExitReason {
    private ProcessExitReason() {}

    static boolean wasSystemKill(Context context) {
        // Before Android 11 the reason is unknown. Stopping is the safe side.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false;

        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (am == null) return false;
        List<ApplicationExitInfo> exits =
                am.getHistoricalProcessExitReasons(context.getPackageName(), 0, 1);
        if (exits.isEmpty()) return false;

        return isSystemKill(exits.get(0).getReason(), ActivityManager.isLowMemoryKillReportSupported());
    }

    static boolean isSystemKill(int reason, boolean lowMemoryKillReportSupported) {
        switch (reason) {
            case ApplicationExitInfo.REASON_LOW_MEMORY:
            case ApplicationExitInfo.REASON_CRASH:
            case ApplicationExitInfo.REASON_CRASH_NATIVE:
            case ApplicationExitInfo.REASON_ANR:
            case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE:
                return true;
            case ApplicationExitInfo.REASON_SIGNALED:
                // Without low-memory kill reporting, a memory kill arrives as SIGNALED.
                return !lowMemoryKillReportSupported;
            default:
                return false;
        }
    }
}
