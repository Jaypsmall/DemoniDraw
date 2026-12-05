package com.jaylizapp.demonidraw

import androidx.activity.ComponentActivity
import android.gesture.Gesture
import android.gesture.GestureOverlayView
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.jaylizapp.demonidraw.data.AppDatabase
import com.jaylizapp.demonidraw.util.GestureManager
import com.jaylizapp.demonidraw.util.HybridEngine
import com.jaylizapp.demonidraw.util.GridOverlayView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.graphics.Color
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.FrameLayout
import android.util.Log

class DrawingActivity : ComponentActivity(), GestureOverlayView.OnGesturePerformedListener {

    private lateinit var gestureManager: GestureManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val frameLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.argb(50, 0, 0, 0))
        }

        val gridOverlay = GridOverlayView(this)
        frameLayout.addView(gridOverlay, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        val overlay = GestureOverlayView(this).apply {
            gestureColor = Color.YELLOW
            uncertainGestureColor = Color.argb(100, 255, 255, 0)
            gestureStrokeWidth = 15f
            isEventsInterceptionEnabled = true
            orientation = GestureOverlayView.ORIENTATION_HORIZONTAL
            addOnGesturePerformedListener(this@DrawingActivity)
            setBackgroundColor(Color.TRANSPARENT)
        }
        
        frameLayout.addView(overlay, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        
        val doubleTapDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                finish()
                return true
            }
        })

        frameLayout.setOnTouchListener { v, event ->
            doubleTapDetector.onTouchEvent(event)
            v.performClick()
            false
        }

        setContentView(frameLayout)
        gestureManager = GestureManager(this)
        Toast.makeText(this, "Dibuja un gesto guardado para ejecutar su acción.", Toast.LENGTH_SHORT).show()
    }

    override fun onGesturePerformed(overlay: GestureOverlayView?, gesture: Gesture?) {
        val gestureName = gesture?.let(gestureManager::recognize)
        if (gestureName == null) {
            Toast.makeText(this, "Gesto no reconocido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        executeGestureAction(gestureName)
    }

    private fun executeGestureAction(name: String) {
        lifecycleScope.launch {
            try {
                val entry = withContext(Dispatchers.IO) {
                    AppDatabase.getDatabase(applicationContext).gestureDao().getGestureByName(name)
                }
                if (entry == null) {
                    Toast.makeText(this@DrawingActivity, "No se encontró la acción de $name", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                Toast.makeText(this@DrawingActivity, "Ejecutando: $name", Toast.LENGTH_SHORT).show()
                val result = HybridEngine.executeAction(this@DrawingActivity, entry.action, entry.isShellCommand)
                result.userMessage?.let { message ->
                    Toast.makeText(this@DrawingActivity, message, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("DrawingActivity", "No se pudo ejecutar la acción de $name", e)
                Toast.makeText(this@DrawingActivity, "No se pudo ejecutar: $name", Toast.LENGTH_SHORT).show()
            } finally {
                finish()
            }
        }
    }
}
