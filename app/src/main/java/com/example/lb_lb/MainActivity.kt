package com.example.lb_lb

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : AppCompatActivity() {

    private lateinit var editTextData: EditText
    private lateinit var btnSend: Button
    private lateinit var tvResult: TextView
    private lateinit var sharedPreferences: SharedPreferences

    private val getResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val resultText = data?.getStringExtra("result_key")
            tvResult.text = "Результат: $resultText"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Загружаем сохранённую тему ДО создания активности
        sharedPreferences = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        val savedMode = sharedPreferences.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(savedMode)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextData = findViewById(R.id.editTextData)
        btnSend = findViewById(R.id.btnSend)
        tvResult = findViewById(R.id.tvResult)

        // Кнопка отправки данных во SecondActivity
        btnSend.setOnClickListener {
            val text = editTextData.text.toString()
            if (text.isNotEmpty()) {
                val intent = Intent(this, SecondActivity::class.java)
                intent.putExtra("text_key", text)
                getResultLauncher.launch(intent)
            } else {
                Toast.makeText(this, "Введите текст", Toast.LENGTH_SHORT).show()
            }
        }

        // Кнопка открытия сайта (неявный Intent)
        val btnOpenWeb = findViewById<Button>(R.id.btnOpenWeb)
        btnOpenWeb.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            startActivity(intent)
        }

        // Переключение темы с проверкой на уже установленную тему
        val btnSwitchTheme = findViewById<Button>(R.id.btnSwitchTheme)
        btnSwitchTheme?.setOnClickListener {
            val currentMode = AppCompatDelegate.getDefaultNightMode()
            val newMode = if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.MODE_NIGHT_NO
            } else {
                AppCompatDelegate.MODE_NIGHT_YES
            }
            AppCompatDelegate.setDefaultNightMode(newMode)
            sharedPreferences.edit().putInt("theme_mode", newMode).apply()
            // Не вызываем recreate() здесь, так как тема применится при следующем запуске
            // Вместо этого просто пересоздаём активность, но без риска цикла
            recreate()
        }

        // Сервисы
        val btnStartService = findViewById<Button>(R.id.btnStartService)
        val btnStopService = findViewById<Button>(R.id.btnStopService)
        val btnStartFg = findViewById<Button>(R.id.btnStartForegroundService)
        val btnStopFg = findViewById<Button>(R.id.btnStopForegroundService)

        btnStartService?.setOnClickListener {
            val intent = Intent(this, MyBackgroundService::class.java)
            startService(intent)
            Toast.makeText(this, "Фоновый сервис запущен", Toast.LENGTH_SHORT).show()
        }

        btnStopService?.setOnClickListener {
            val intent = Intent(this, MyBackgroundService::class.java)
            stopService(intent)
            Toast.makeText(this, "Фоновый сервис остановлен", Toast.LENGTH_SHORT).show()
        }

        btnStartFg?.setOnClickListener {
            val intent = Intent(this, MyForegroundService::class.java)
            startService(intent)
            Toast.makeText(this, "Foreground сервис запущен", Toast.LENGTH_SHORT).show()
        }

        btnStopFg?.setOnClickListener {
            val intent = Intent(this, MyForegroundService::class.java)
            stopService(intent)
            Toast.makeText(this, "Foreground сервис остановлен", Toast.LENGTH_SHORT).show()
        }
    }
}