package com.gts2.autopilot;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;
import java.lang.ref.WeakReference;

public class AutoPilotAccessibilityService extends AccessibilityService {
    private static WeakReference<AutoPilotAccessibilityService> instance = new WeakReference<>(null);
    private static volatile boolean automationEnabled = false;
    private static volatile int gasX = 94, gasY = 83;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable startGasRunnable = this::dispatchGasHold;

    @Override public void onServiceConnected() { super.onServiceConnected(); instance = new WeakReference<>(this); }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { stopAutomation(); }
    @Override public void onDestroy() { stopAutomation(); instance.clear(); super.onDestroy(); }
    public static boolean isRunning() { return instance.get() != null; }

    public static boolean tapAtPercent(int x, int y) {
        AutoPilotAccessibilityService s = instance.get();
        if (s == null || x < 0 || x > 100 || y < 0 || y > 100) return false;
        return s.dispatchAtPercent(x, y, 100, null);
    }

    // Five-second countdown lets the user switch into the game before touch injection.
    public static boolean startStraightTest(int x, int y) {
        AutoPilotAccessibilityService s = instance.get();
        if (s == null || x < 0 || x > 100 || y < 0 || y > 100) return false;
        gasX = x; gasY = y; automationEnabled = true;
        s.handler.removeCallbacks(s.startGasRunnable);
        s.handler.postDelayed(s.startGasRunnable, 5000);
        return true;
    }

    private void dispatchGasHold() {
        if (!automationEnabled) return;
        boolean accepted = dispatchAtPercent(gasX, gasY, 500, new GestureResultCallback() {
            @Override public void onCompleted(GestureDescription g) { if (automationEnabled) dispatchGasHold(); }
            @Override public void onCancelled(GestureDescription g) { automationEnabled = false; }
        });
        if (!accepted) automationEnabled = false;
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
        if (s != null) s.handler.removeCallbacks(s.startGasRunnable);
    }
}