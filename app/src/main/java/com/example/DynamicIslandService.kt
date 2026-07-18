package com.example

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import com.example.ui.DynamicIslandViewModel
import com.example.ui.components.DynamicIsland

class DynamicIslandService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var composeView: ComposeView
    private val viewModel = DynamicIslandViewModel()

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        
        // Setup foreground service
        val channelId = "dynamic_island_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Dynamic Island", NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Dynamic Island Active")
            .setSmallIcon(android.R.drawable.ic_menu_gallery)
            .build()
        startForeground(1, notification)

        // Add overlay view
        composeView = ComposeView(this).apply {
            setContent {
                DynamicIsland(viewModel = viewModel)
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        params.y = 50 // Offset from top
        windowManager.addView(composeView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        windowManager.removeView(composeView)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
