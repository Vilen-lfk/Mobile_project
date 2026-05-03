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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

class MainActivity : AppCompatActivity() {

    private lateinit var editTextData: EditText
    private lateinit var btnSend: Button
    private lateinit var tvResult: TextView
    private lateinit var sharedPreferences: SharedPreferences

    // Глобальная очередь запросов Volley (важно!)
    private lateinit var requestQueue: com.android.volley.RequestQueue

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

        // Инициализируем очередь запросов Volley
        requestQueue = Volley.newRequestQueue(this)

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

        // Переключение темы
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

        // Кнопка для получения шутки (Volley + Chuck Norris API)
        val btnGetJoke = findViewById<Button>(R.id.btnGetJoke)
        if (btnGetJoke == null) {
            Toast.makeText(this, "ОШИБКА: кнопка btnGetJoke не найдена!", Toast.LENGTH_LONG).show()
        } else {
            btnGetJoke.setOnClickListener {
                Toast.makeText(this, "КНОПКА РАБОТАЕТ!!!", Toast.LENGTH_LONG).show()
                getChuckNorrisJoke()
            }
        }
    }

    private fun getChuckNorrisJoke() {
        // Лог 1: метод вызван
        android.util.Log.d("ChuckNorris", "Метод вызван")
        Toast.makeText(this, "Запрос начался...", Toast.LENGTH_SHORT).show()

        val url = "https://api.chucknorris.io/jokes/random"
        android.util.Log.d("ChuckNorris", "URL: $url")

        // Создаём очередь запросов
        val queue = Volley.newRequestQueue(this)
        android.util.Log.d("ChuckNorris", "Очередь создана")

        // Создаём строковый запрос
        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                // Лог: ответ получен
                android.util.Log.d("ChuckNorris", "Ответ получен: $response")
                try {
                    val json = org.json.JSONObject(response)
                    val joke = json.getString("value")
                    android.util.Log.d("ChuckNorris", "Шутка: $joke")
                    showJokeDialog(joke)
                } catch (e: Exception) {
                    android.util.Log.e("ChuckNorris", "Ошибка разбора: ${e.message}")
                    Toast.makeText(this, "Ошибка разбора: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                // Лог: ошибка запроса
                android.util.Log.e("ChuckNorris", "Ошибка Volley: ${error.message}")
                Toast.makeText(this, "Ошибка сети: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )

        // Добавляем запрос в очередь
        queue.add(stringRequest)
        android.util.Log.d("ChuckNorris", "Запрос добавлен в очередь")
    }

    private fun showJokeDialog(joke: String) {
        AlertDialog.Builder(this)
            .setTitle("Шутка про Чака Норриса")
            .setMessage(joke)
            .setPositiveButton("Ещё!") { _, _ -> getChuckNorrisJoke() }
            .setNegativeButton("Закрыть", null)
            .show()
    }
}