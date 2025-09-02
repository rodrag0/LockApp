package com.example.brokeguard

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager   // <-- missing
import android.content.pm.ResolveInfo     // <-- for queryIntentActivities




object AppUtils {

    fun getInstalledApps(ctx: Context): List<AppInfo> {
        val pm = ctx.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)

        return resolveInfos
            .map { ri ->
                val appInfo = ri.activityInfo.applicationInfo
                AppInfo(
                    name = pm.getApplicationLabel(appInfo).toString(),
                    packageName = appInfo.packageName,
                    icon = pm.getApplicationIcon(appInfo)
                )
            }
            .filter { app -> !isProtectedApp(ctx, app.packageName) }
            .distinctBy { it.packageName } // avoid duplicates
            .sortedBy { it.name.lowercase() }
    }



    fun isProtectedApp(ctx: Context, pkg: String): Boolean {
        val protected = listOf(
            "com.android.phone",
            "com.android.camera",
            "com.google.android.dialer",
            "com.google.android.apps.messaging",
            "com.android.settings",
            "com.android.emergency",
            "com.android.vending", // Play Store
            ctx.packageName        // your own app
        )

        val launchers = getLauncherPackages(ctx)
        return pkg in protected || pkg in launchers
    }


    private fun getLauncherPackages(ctx: Context): Set<String> {
        val pm = ctx.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfos.map { it.activityInfo.packageName }.toSet()
    }
}
