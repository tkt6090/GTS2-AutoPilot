package com.gts2.autopilot;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;
import java.lang.ref.WeakReference;

public class AutoPilotAccessibilityService extends AccessibilityService {
    private static WeakReference<AutoPilotAccessibilityService> instance = new WeakReference<>(null);
    private static volatile boolean automationEnabled = false;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        instance = new WeakReference<>(this);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override public void onInterrupt() {
        automationEnabled = false;
    }

    @Override public void onDestroy() {
        automationEnabled = false;
        instance.clear();
        super.onDestroy();
    }

    public static boolean isRunning() {
        return instance.get() != null;
    }

    public static boolean tapAtPercent(int xPercent, int yPercent) {
        AutoPilotAccessibilityService service = instance.get();
        if (service == null || xPercent < 0 || xPercent > 100 || yPercent < 0 || yPercent > 100) {
            return false;
        }
        return service.dispatchAtPercent(xPercent, yPercent, 100, null);
    }

    // A short, repeatable gas hold. Emergency stop takes effect after the current
    // 500 ms stroke completes, avoiding an uninterruptible long press.
    public static boolean startStraightTest() {
        AutoPilotAccessibilityService service = instance.get();
        if (service == null) return false;
        automationEnabled = true;
        service.dispatchGasHold();
        return true;
    }

    private void dispatchGasHold() {
        if (!automationEnabled) return;
        boolean accepted = dispatchAtPercent(94, 82, 500, new GestureResultCallback() {
            @Override public void onCompleted(GestureDescription gestureDescription) {
                if (automationEnabled) dispatchGasHold();
            }
            @Override public void onCancelled(GestureDescription gestureDescription) {
                automationEnabled = false;
            }
        });
        if (!accepted) automationEnabled = false;
    }

    private boolean dispatchAtPercent(int xPercent, int yPercent, long duration,
                                      GestureResultCallback callback) {
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        float x = metrics.widthPixels * (xPercent / 100f);
        float y = metrics.heightPixels * (yPercent / 100f);
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, duration))
                .build();
        return dispatchGesture(gesture, callback, null);
    }

    public static void stopAutomation() {
        automationEnabled = false;
    }
}
