package com.example.brokeguard

import android.content.Context

class Prefs(ctx: Context) {
    private val p = ctx.getSharedPreferences("broke_guard", Context.MODE_PRIVATE)

    var phrase: String
        get() = p.getString("phrase", "BROKE_TAG")!!
        set(v) { p.edit().putString("phrase", v).apply() }

    var unlockedUntil: Long
        get() = p.getLong("unlocked_until", 0L)
        set(v) { p.edit().putLong("unlocked_until", v).apply() }  // ⬅️ Missing in your file
}
