package com.gts2.autopilot;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;
import java.lang.ref.WeakReference;

public class AutoPilotAccessibilityService extends AccessibilityService {
    private static WeakReference<AutoPilotAccessibilityService> instance = new WeakReference<>(null);
    private static volatile boolean automationEnabled = false;
    private static volatile int gasX = 94, gasY = 83;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable startGasRunnable = this::dispatchGasHold;
    private WindowManager windowManager;
    private TextView shortcut;
    private WindowManager.LayoutParams shortcutParams;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        instance = new WeakReference<>(this);
        showShortcut();
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { stopAutomation(); }
    @Override public void onDestroy() {
        stopAutomation();
        removeShortcut();
        instance.clear();
        super.onDestroy();
    }
    public static boolean isRunning() { return instance.get() != null; }
    public static boolean isAutomationEnabled() { return automationEnabled; }

    private void showShortcut() {
        if (shortcut != null) return;
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        shortcut = new TextView(this);
        shortcut.setText("AP");
        shortcut.setTextColor(Color.WHITE);
        shortcut.setTextSize(13);
        shortcut.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        shortcut.setGravity(Gravity.CENTER);
        shortcut.setBackgroundColor(Color.rgb(25, 105, 190));
        shortcut.setElevation(10f);
        shortcut.setContentDescription("AutoPilot: dokun başlat/durdur, basılı tut paneli aç");
        shortcut.setOnClickListener(v -> {
            if (automationEnabled) {
                stopAutomation();
                updateShortcut();
            } else {
                android.content.SharedPreferences prefs = getSharedPreferences("MainActivity", MODE_PRIVATE);
                int x = parsePercent(prefs.getString("x_percent", "94"), 94);
                int y = parsePercent(prefs.getString("y_percent", "83"), 83);
                boolean started = startStraightTest(x, y);
                if (started) updateShortcut();
            }
        });
        shortcut.setOnLongClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            return true;
        });
        int size = (int) (40 * getResources().getDisplayMetrics().density);
        shortcutParams = new WindowManager.LayoutParams(size, size,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        shortcutParams.gravity = Gravity.TOP | Gravity.RIGHT;
        shortcutParams.x = (int) (8 * getResources().getDisplayMetrics().density);
        shortcutParams.y = (int) (72 * getResources().getDisplayMetrics().density);
        try { windowManager.addView(shortcut, shortcutParams); }
        catch (Exception e) { shortcut = null; }
    }

    private int parsePercent(String value, int fallback) {
        try {
            int n = Integer.parseInt(value.trim());
            return n >= 0 && n <= 100 ? n : fallback;
        } catch (Exception e) { return fallback; }
    }

    private void updateShortcut() {
        if (shortcut == null) return;
        shortcut.setText(automationEnabled ? "DUR" : "AP");
        shortcut.setBackgroundColor(automationEnabled
                ? Color.rgb(190, 55, 45) : Color.rgb(25, 105, 190));
    }

    private void removeShortcut() {
        if (windowManager != null && shortcut != null) {
            try { windowManager.removeView(shortcut); } catch (Exception ignored) { }
        }
        shortcut = null;
    }

    public static boolean tapAtPercent(int x, int y) {
        AutoPilotAccessibilityService s = instance.get();
        if (s == null || x < 0 || x > 100 || y < 0 || y > 100) return false;
        return s.dispatchAtPercent(x, y, 100, null);
    }

    public static boolean startStraightTest(int x, int y) {
        AutoPilotAccessibilityService s = instance.get();
        if (s == null || x < 0 || x > 100 || y < 0 || y > 100) return false;
        gasX = x; gasY = y; automationEnabled = true;
        s.handler.removeCallbacks(s.startGasRunnable);
        s.handler.postDelayed(s.startGasRunnable, 5000);
        s.updateShortcut();
        return true;
    }

    private void dispatchGasHold() {
        if (!automationEnabled) return;
        boolean accepted = dispatchAtPercent(gasX, gasY, 500, new GestureResultCallback() {
            @Override public void onCompleted(GestureDescription g) {
                if (automationEnabled) dispatchGasHold();
            }
            @Override public void onCancelled(GestureDescription g) {
                automationEnabled = false;
                updateShortcut();
            }
        });
        if (!accepted) {
            automationEnabled = false;
            updateShortcut();
        }
    }

    private boolean dispatchAtPercent(int xp, int yp, long duration, GestureResultCallback callback) {
        DisplayMetrics m = getResources().getDisplayMetrics();
        Path p = new Path();
        p.moveTo(m.widthPixels * (xp / 100f), m.heightPixels * (yp / 100f));
        GestureDescription g = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, duration)).build();
        return dispatchGesture(g, callback, null);
    }

    public static void stopAutomation() {
        automationEnabled = false;
        AutoPilotAccessibilityService s = instance.get();
        if (s != null) {
            s.handler.removeCallbacks(s.startGasRunnable);
            s.updateShortcut();
        }
    }
}