package com.saqib.ai.compat

const val PHONE = "com.sh.smart.caller"
const val SCREEN = "com.smartcallerpro.osOldFeature.settings.AIAnswerSettingActivity"
const val ACTION = "com.transsion.intent.DIALER_AUTO_ANSWER"
const val AUTHORITY = "$PHONE.AutoAnswerProvider"
const val READ = "$PHONE.permission.READ_AUTOANSWER_SETTING"

fun eligible(owner: String?, name: String?, exported: Boolean, enabled: Boolean, allowed: Boolean) =
    owner == PHONE && name == SCREEN && exported && enabled && allowed

fun protection(value: Int): String {
    val base = when (value and 15) {
        0 -> "normal"
        1 -> "dangerous"
        2 -> "signature"
        3 -> "signatureOrSystem"
        4 -> "internal"
        else -> "unknown"
    }
    return "$base · flags 0x${(value and 15.inv()).toString(16)}"
}

data class Check(val title: String, val detail: String)
data class Snapshot(val checks: List<Check>, val canOpen: Boolean) {
    fun report(outcome: String) = buildString {
        appendLine("SAQIB AI / XOS compatibility")
        checks.forEach { appendLine("${it.title}: ${it.detail}") }
        appendLine("Navigation: $outcome")
        append("Metadata only. No provider data accessed. Greeting controls untested.")
    }
}
