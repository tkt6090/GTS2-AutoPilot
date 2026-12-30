package com.gts2.autopilot;

import android.accessibilityservice.AccessibilityService;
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

    public static void stopAutomation() {
        automationEnabled = false;
    }
}
