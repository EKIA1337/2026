package com.example.myapplication

import android.view.View
import androidx.core.view.ViewCompat

/**
 * Extension function to add button press animation
 */
fun View.addButtonAnimation() {
    setOnTouchListener { v, event ->
        when (event.action) {
            android.view.MotionEvent.ACTION_DOWN -> {
                ViewCompat.animate(v)
                    .scaleX(0.95f)
                    .scaleY(0.95f)
                    .alpha(0.9f)
                    .setDuration(100)
                    .start()
            }
            android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                ViewCompat.animate(v)
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(100)
                    .start()
            }
        }
        false
    }
}

/**
 * Extension function to add card press animation
 */
fun View.addCardAnimation() {
    setOnTouchListener { v, event ->
        when (event.action) {
            android.view.MotionEvent.ACTION_DOWN -> {
                ViewCompat.animate(v)
                    .scaleX(0.98f)
                    .scaleY(0.98f)
                    .setDuration(100)
                    .start()
            }
            android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                ViewCompat.animate(v)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
        }
        false
    }
}

