package com.example.neondirections

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast

class MainActivity : Activity(), NeonControlView.Listener {
    private lateinit var controls: NeonControlView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(2, 10, 17)
        window.navigationBarColor = Color.rgb(2, 10, 17)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LOW_PROFILE

        controls = NeonControlView(this).apply { listener = this@MainActivity }
        setContentView(FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(2, 10, 17))
            addView(controls, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
        })
    }

    override fun onControlReleased(control: NeonControlView.Control) {
        Log.d("NeonDirections", "Released: $control")
        // Заглушки: подключите реальные действия устройства/приложения здесь.
        Toast.makeText(this, control.label, Toast.LENGTH_SHORT).show()
    }
}
