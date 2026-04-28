package com.example.lb_lb

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SecondActivity : AppCompatActivity() {

    private lateinit var tvReceived: TextView
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        tvReceived = findViewById(R.id.tvReceived)
        btnBack = findViewById(R.id.btnBackWithResult)

        // Получаем переданные данные
        val receivedText = intent.getStringExtra("text_key")
        tvReceived.text = "Получено: ${receivedText ?: "Данных нет"}"

        // Отправляем результат обратно при нажатии на кнопку
        btnBack.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("result_key", "Привет из SecondActivity!")
            setResult(RESULT_OK, resultIntent)
            finish()  // Закрываем SecondActivity и возвращаемся в MainActivity
        }
    }
}