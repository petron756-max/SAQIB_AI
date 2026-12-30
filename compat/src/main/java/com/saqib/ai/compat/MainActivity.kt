package com.saqib.ai.compat

import android.app.Activity
import android.content.*
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.*
import android.widget.*

class MainActivity : Activity() {
    private lateinit var body: LinearLayout
    private lateinit var snapshot: Snapshot
    private var outcome = "Not attempted"
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        outcome = savedInstanceState?.getString("result") ?: outcome
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(32), dp(22), dp(32))
        }
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            fitsSystemWindows = true
            addView(body)
        })
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("result", outcome)
        super.onSaveInstanceState(outState)
    }

    private fun label(value: String, size: Int, muted: Boolean = false) {
        body.addView(TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(if (muted) Color.LTGRAY else Color.WHITE)
            setPadding(0, dp(6), 0, dp(6))
        })
    }

    private fun button(title: String, primary: Boolean = false, enabled: Boolean = true, action: () -> Unit) {
        body.addView(Button(this).apply {
            text = title
            isAllCaps = false
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.5f
            setTextColor(if (primary) Color.BLACK else Color.WHITE)
            backgroundTintList = null
            background = GradientDrawable().apply {
                cornerRadius = dp(24).toFloat()
                setColor(if (primary) Color.WHITE else Color.DKGRAY)
            }
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    }

    private fun render() {
        snapshot = inspect(packageManager)
        body.removeAllViews()
        label("SAQIB AI    /    DEVICE TEST", 12, true)
        label("XOS compatibility", 28)
        label("Checks public app metadata only. Opening settings does not verify greeting or language control.", 15, true)
        button("Open AI Auto-Answer", true, snapshot.canOpen) {
            outcome = try {
                if (!inspect(packageManager).canOpen) "Handler unavailable"
                else {
                    startActivity(settingsIntent().setClassName(PHONE, SCREEN))
                    "Launch requested · screen unconfirmed"
                }
            } catch (_: ActivityNotFoundException) {
                "Activity unavailable"
            } catch (_: SecurityException) {
                "Launch denied"
            }
            render()
        }
        label(if (snapshot.canOpen) outcome else "Launch unavailable · $outcome", 14, true)
        if (outcome.startsWith("Launch requested")) {
            label("Did the AI Auto-Answer screen open?", 16)
            button("Yes, correct screen") { outcome = "Correct screen confirmed by user"; render() }
            button("No") { outcome = "User did not see native settings"; render() }
        }
        button("Copy diagnostic report") {
            getSystemService(ClipboardManager::class.java)
                .setPrimaryClip(ClipData.newPlainText("XOS diagnostics", snapshot.report(outcome)))
            if (android.os.Build.VERSION.SDK_INT < 33) Toast.makeText(this, "Report copied", Toast.LENGTH_SHORT).show()
        }
        button("Run checks again") { outcome = "Not attempted"; render() }
        snapshot.checks.forEach {
            body.addView(View(this).apply { setBackgroundColor(Color.DKGRAY) },
                LinearLayout.LayoutParams(-1, dp(1)).apply { topMargin = dp(20); bottomMargin = dp(10) })
            label(it.title, 17)
            label(it.detail, 14, true)
        }
    }
}
