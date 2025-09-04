package com.example.brokeguard

import android.content.Context

class Prefs(ctx: Context) {
    private val p = ctx.getSharedPreferences("broke_guard", Context.MODE_PRIVATE)

    var phrase: String
        get() = p.getString("phrase", "BROKE_TAG")!!
        set(v) { p.edit().putString("phrase", v).apply() }

    var unlockedUntil: Long
        get() = p.getLong("unlocked_until", 0L)
        set(v) { p.edit().putLong("unlocked_until", v).apply() }

    fun setAppLocked(pkg: String, locked: Boolean) {
        val current = getLockedApps().toMutableSet()
        if (locked) current.add(pkg) else current.remove(pkg)
        p.edit().putStringSet("locked_apps", current).apply()
    }

    fun isAppLocked(pkg: String): Boolean {
        val locked = p.getStringSet("locked_apps", emptySet()) ?: emptySet()
        return locked.contains(pkg)
    }

    fun getLockedApps(): Set<String> {
        return p.getStringSet("locked_apps", emptySet()) ?: emptySet()
    }
}
