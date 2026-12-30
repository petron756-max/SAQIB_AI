package com.saqib.ai.compat

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

fun settingsIntent() = Intent(ACTION).setPackage(PHONE)

@Suppress("DEPRECATION")
fun inspect(pm: PackageManager): Snapshot {
    val rows = mutableListOf(Check("Android", "${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}"))
    var ready = false
    fun check(title: String, read: () -> String) {
        val value = try {
            read()
        } catch (_: PackageManager.NameNotFoundException) {
            "Missing or not visible"
        } catch (_: SecurityException) {
            "Access denied"
        }
        rows += Check(title, value)
    }
    val flags = PackageManager.MATCH_DISABLED_COMPONENTS
    check("Phone package") {
        val pkg = pm.getPackageInfo(PHONE, flags)
        "${pkg.packageName} · ${pkg.versionName ?: "unknown version"} · target ${pkg.applicationInfo?.targetSdkVersion}"
    }
    check("Settings activity") {
        val a = pm.getActivityInfo(ComponentName(PHONE, SCREEN), flags)
        "${a.name}\nExported: ${a.exported} · Enabled: ${a.enabled && a.applicationInfo.enabled}\nPermission: ${a.permission ?: "none"}"
    }
    check("Auto-Answer action") {
        val a = pm.resolveActivity(settingsIntent(), PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo
            ?: return@check "No matching handler"
        val allowed = a.permission?.let {
            pm.checkPermission(it, "com.saqib.ai.compat") == PackageManager.PERMISSION_GRANTED
        } ?: true
        ready = eligible(a.packageName, a.name, a.exported, a.enabled && a.applicationInfo.enabled, allowed)
        if (ready) "Expected handler resolved" else "Handler unavailable or unexpected"
    }
    check("Provider declaration") {
        val p = pm.resolveContentProvider(AUTHORITY, flags) ?: return@check "Missing or not visible"
        if (p.packageName != PHONE) return@check "Unexpected owner"
        "${p.authority}\n${p.name}\nExported: ${p.exported} · Enabled: ${p.enabled && p.applicationInfo.enabled}\nRead permission: ${p.readPermission ?: "none"}"
    }
    check("Permission registration") {
        val info = pm.getPermissionInfo(READ, 0)
        "${info.name}\nOwner: ${info.packageName}\n${protection(info.protectionLevel)}"
    }
    return Snapshot(rows, ready)
}
