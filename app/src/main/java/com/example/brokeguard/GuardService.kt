package com.example.brokeguard
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class GuardService : AccessibilityService() {
    // Start with a couple of popular distractors; later build a picker UI.

    private val blocked = setOf("com.instagram.android", "com.whatsapp", "com.zhiliaoapp.musically")


    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        val prefs = Prefs(this)
        val now = System.currentTimeMillis()
        if (now < prefs.unlockedUntil) return
        val lockedApps = Prefs(this).getLockedApps()
        if (event.packageName != null && lockedApps.contains(event.packageName)) {
            LockOverlay.show(this)
        }

        if (blocked.contains(pkg)) {
            // Enforce lock
            LockOverlay.show(this)
            // Strict: push user to Home so they can't tap under the overlay
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }
    override fun onInterrupt() {}
}
