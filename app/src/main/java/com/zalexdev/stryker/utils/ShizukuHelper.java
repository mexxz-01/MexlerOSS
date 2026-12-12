package com.zalexdev.stryker.utils;

import android.content.pm.PackageManager;

import java.lang.reflect.Method;

import rikka.shizuku.Shizuku;

/**
 * Helper for Shizuku temporary root / elevated shell execution.
 * Works when Shizuku is running either as root (uid=0) or via ADB / Wireless Debugging (uid=2000).
 */
public final class ShizukuHelper {

    public static final int REQUEST_CODE_SHIZUKU = 9401;

    private static volatile Method cachedNewProcessMethod;

    private ShizukuHelper() {
    }

    public static boolean isBinderAlive() {
        try {
            return Shizuku.pingBinder();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean hasPermission() {
        if (!isBinderAlive()) return false;
        try {
            if (Shizuku.isPreV11()) return false;
            return Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isAvailableAndGranted() {
        return isBinderAlive() && hasPermission();
    }

    public static void requestPermission() {
        try {
            if (isBinderAlive() && !Shizuku.isPreV11() && !hasPermission()) {
                Shizuku.requestPermission(REQUEST_CODE_SHIZUKU);
            }
        } catch (Throwable ignored) {
        }
    }

    public static int getUid() {
        if (!isBinderAlive()) return -1;
        try {
            return Shizuku.getUid();
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static boolean isRootUid() {
        return isAvailableAndGranted() && getUid() == 0;
    }

    /**
     * Spawns an interactive shell process (/system/bin/sh) inside Shizuku's privileged context.
     */
    public static Process newShellProcess() {
        if (!isAvailableAndGranted()) return null;
        try {
            Method m = cachedNewProcessMethod;
            if (m == null) {
                m = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
                m.setAccessible(true);
                cachedNewProcessMethod = m;
            }
            return (Process) m.invoke(null, new String[]{"/system/bin/sh"}, null, null);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
