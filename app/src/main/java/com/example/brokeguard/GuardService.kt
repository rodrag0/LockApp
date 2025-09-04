package com.example.brokeguard

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class GuardService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString() ?: return
        val prefs = Prefs(this)

        // respect temporary unlocks
        val now = System.currentTimeMillis()
        if (now < prefs.unlockedUntil) return

        // check if this app is in locked set
        if (prefs.isAppLocked(pkg)) {
            LockOverlay.show(this)
            // optional: kick user to home so they can’t interact behind overlay
            // performGlobalAction(GLOBAL_ACTION_HOME)
        } else {
            LockOverlay.hide(this)
        }
    }

    override fun onInterrupt() {}
}
