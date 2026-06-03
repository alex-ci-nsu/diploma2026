package com.example.xraydiagnostic

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SetWatchdog : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_set_watchdog)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val TeWd = findViewById<AppCompatEditText>(R.id.teWd)

        val btnOff = findViewById<Button>(R.id.btnOffWatchdog)
        val btnOn = findViewById<Button>(R.id.btnOnWatchdog)

        btnOff.setOnClickListener {
            MainActivity.sendReceiveCommandToBT(this,
                "SETWATCHDOG 0 1") {
                if (!it.startsWith("ERROR")) {
                    Toast.makeText(this, "Таймер выключен", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnOn.setOnClickListener {
            MainActivity.sendReceiveCommandToBT(this,
                "SETWATCHDOG 1 ${TeWd.text}") {
                if (!it.startsWith("ERROR")) {
                    Toast.makeText(this, "Таймер установлен", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }
}