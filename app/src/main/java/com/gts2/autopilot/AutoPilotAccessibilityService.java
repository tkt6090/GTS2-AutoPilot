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

    // Sends one deliberate tap at a percentage of the current display dimensions.
    public static boolean tapAtPercent(int xPercent, int yPercent) {
        AutoPilotAccessibilityService service = instance.get();
        if (service == null || xPercent < 0 || xPercent > 100 || yPercent < 0 || yPercent > 100) {
            return false;
        }
        DisplayMetrics metrics = service.getResources().getDisplayMetrics();
        float x = metrics.widthPixels * (xPercent / 100f);
        float y = metrics.heightPixels * (yPercent / 100f);
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(path, 0, 100);
        GestureDescription gesture = new GestureDescription.Builder().addStroke(stroke).build();
        return service.dispatchGesture(gesture, null, null);
    }

    public static void stopAutomation() {
        automationEnabled = false;
    }
}
