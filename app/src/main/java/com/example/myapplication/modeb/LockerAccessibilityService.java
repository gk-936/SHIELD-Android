package com.example.myapplication.modeb;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class LockerAccessibilityService extends AccessibilityService {
    private int windowFocusCount = 0;
    private long lastFocusTime = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            long now = System.currentTimeMillis();
            
            if (now - lastFocusTime < 500) {
                windowFocusCount++;
            } else {
                windowFocusCount = 1;
            }
            lastFocusTime = now;

            if (windowFocusCount > 5) {
                RawUiEvent uiEvent = new RawUiEvent(
                    event.getPackageName() != null ? event.getPackageName().toString() : "unknown",
                    event.getEventType(),
                    now
                );
                EventQueue.enqueue(uiEvent);
                windowFocusCount = 0;
            }
        }
    }

    @Override
    public void onInterrupt() {}
}
