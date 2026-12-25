package com.example.neondirections

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity(), NeonDirectionView.DirectionListener {

    private lateinit var directionView: NeonDirectionView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 16, 23)
        window.navigationBarColor = Color.rgb(7, 16, 23)
        window.decorView.systemUiVisibility = 0

        val background = Color.rgb(7, 16, 23)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(background)
            setPadding(dp(20), dp(16), dp(20), dp(20))
        }

        directionView = NeonDirectionView(this).apply {
            listener = this@MainActivity
            setBackgroundColor(background)
            contentDescription = "Панель управления направлениями"
        }

        root.addView(
            directionView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ).apply {
                gravity = Gravity.CENTER
            }
        )

        val colors = listOf(
            "Бирюзовый" to Color.rgb(124, 232, 230),
            "Голубой" to Color.rgb(80, 180, 255),
            "Фиолетовый" to Color.rgb(190, 120, 255),
            "Розовый" to Color.rgb(255, 105, 180),
            "Лайм" to Color.rgb(170, 255, 110)
        )

        val colorRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        colors.forEach { (name, color) ->
            val swatch = TextView(this).apply {
                text = "●"
                textSize = 25f
                gravity = Gravity.CENTER
                setTextColor(color)
                contentDescription = "Цвет: $name"
                setPadding(dp(8), dp(8), dp(8), dp(8))
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    directionView.setNeonColor(color)
                    Toast.makeText(this@MainActivity, name, Toast.LENGTH_SHORT).show()
                }
            }
            colorRow.addView(swatch)
        }

        root.addView(
            colorRow,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(64)
            )
        )
        setContentView(root)
    }

    override fun onDirectionPressed(direction: NeonDirectionView.Direction) {
        // Заглушка: здесь подключается реальное действие.
        Log.d("NeonDirections", "Direction pressed: $direction")
        Toast.makeText(this, "Направление: ${direction.label}", Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
