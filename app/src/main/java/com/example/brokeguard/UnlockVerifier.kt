package com.example.brokeguard

import android.content.Context

object UnlockVerifier {
    fun isValid(ctx: Context, scanned: String): Boolean =
        scanned.trim() == Prefs(ctx).phrase.trim()

    fun grant(ctx: Context, minutes: Int) {
        Prefs(ctx).unlockedUntil = System.currentTimeMillis() + minutes * 60_000L
    }
}
