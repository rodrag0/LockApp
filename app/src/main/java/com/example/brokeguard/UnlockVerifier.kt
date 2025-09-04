package com.example.brokeguard

import android.content.Context

object UnlockVerifier {
    fun isValid(ctx: Context, text: String): Boolean {
        return text == Prefs(ctx).phrase
    }

    fun grant(ctx: Context, minutes: Int) {
        Prefs(ctx).unlockedUntil = System.currentTimeMillis() + minutes * 60 * 1000
    }
}
