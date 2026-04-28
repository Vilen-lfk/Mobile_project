package com.example.lb_lb

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.*

class MyBackgroundService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var isRunning = false

    override fun onBind(intent: Intent?): IBinder? {
        return null // Этот сервис не поддерживает привязку
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("MyService", "onCreate - Сервис создан")
        Toast.makeText(this, "Сервис создан", Toast.LENGTH_SHORT).show()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("MyService", "onStartCommand - Сервис запущен")
        Toast.makeText(this, "Сервис запущен", Toast.LENGTH_SHORT).show()

        if (!isRunning) {
            isRunning = true
            startBackgroundWork()
        }

        return START_STICKY // Если система убьёт сервис, он перезапустится
    }

    private fun startBackgroundWork() {
        serviceScope.launch {
            while (isRunning) {
                Log.d("MyService", "Фоновая работа выполняется...")
                delay(5000) // Пауза 5 секунд
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        serviceScope.cancel()
        Log.d("MyService", "onDestroy - Сервис остановлен")
        Toast.makeText(this, "Сервис остановлен", Toast.LENGTH_SHORT).show()
    }
}