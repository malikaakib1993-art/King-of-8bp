package com.example.eightballai

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Launcher for the independent KING OF 8BP offline pool prototype. */
class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 18, 24)
        window.navigationBarColor = Color.rgb(8, 18, 24)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(28), dp(24), dp(28))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(8, 18, 24), Color.rgb(14, 48, 43), Color.rgb(8, 18, 24))
            )
        }
        val title = TextView(this).apply {
            text = "KING OF 8 BP"
            textSize = 30f
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "8-BALL POOL • OFFLINE PROTOTYPE"
            textSize = 12f
            setTextColor(Color.rgb(92, 224, 174))
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(34))
        }
        val play = Button(this).apply {
            text = "PLAY / PRACTICE"
            isAllCaps = false
            textSize = 16f
            setOnClickListener {
                startActivity(Intent(this@MainActivity, PracticeActivity::class.java))
            }
        }
        val note = TextView(this).apply {
            text = "First playable foundation: table, rack, aiming, power, shot simulation and basic ball collisions. Full 8-ball rules and match modes are being developed."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(24), dp(8), 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(play, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(56)))
        root.addView(note)
        setContentView(root)
    }
}
