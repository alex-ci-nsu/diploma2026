package com.example.xraydiagnostic

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextClock
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class SetTimeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_set_time)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btn = findViewById<Button>(R.id.btnSetTime_)

        btn.setOnClickListener {

            val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss")
            val currentDateTime = LocalDateTime.now()
            val formatted = currentDateTime.format(formatter)

            MainActivity.sendReceiveCommandToBT(this,
                "SETTIME ${formatted}") {
                if (!it.startsWith("ERROR")) {
                    Toast.makeText(this, "Время установлено", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            }

        }
    }
}