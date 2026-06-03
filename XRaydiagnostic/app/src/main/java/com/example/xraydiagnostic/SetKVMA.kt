package com.example.xraydiagnostic

import android.graphics.Color
import android.os.Bundle
import android.text.InputFilter
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SetKVMA : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_set_kv_ma)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        /**/
        val sw = findViewById<Switch>(R.id.switch128)
        sw.setOnClickListener {
            if (sw.isChecked) {
                sw.text = "12 бит"
            } else {
                sw.text = "8 бит"
            }
        }

        val btnSet = findViewById<Button>(R.id.btnSet)
        val btnGet = findViewById<Button>(R.id.btnGet)

        val prevKV = findViewById<TextView>(R.id.prevKV)
        val prevMA = findViewById<TextView>(R.id.prevMA)

        val teKV = findViewById<AppCompatEditText>(R.id.teKV)
        val teMA = findViewById<AppCompatEditText>(R.id.teMA)

        btnSet.setOnClickListener {
//            val intent = Intent(this, MainActivity::class.java)
//            startActivity(intent)
            MainActivity.sendReceiveCommandToBT(this,
                "SETKVMA${if (!sw.isChecked) "8" else "12"} ${teKV.text} ${teMA.text}") {
                if (!it.startsWith("ERROR")) {
                    Toast.makeText(this, "Параметры установлены успешно", Toast.LENGTH_SHORT).show()
                    teKV.setTextColor(Color.parseColor("#FF00FF00"))
                    teMA.setTextColor(Color.parseColor("#FF00FF00"))
                } else {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                    teKV.setTextColor(Color.parseColor("#FFFF0000"))
                    teMA.setTextColor(Color.parseColor("#FFFF0000"))
                }
            }
        }

        val filter = InputFilter { source, start, end, dest, dstart, dend ->
            var r: String? = null

            val dotIndex = source.indexOf('.')
            println("$dotIndex")
            if ((dotIndex != -1 && dest.length < 4) || dest.length > 6) {
                r = ""
            }

            r
        }
        teKV.filters = arrayOf(filter)
        teMA.filters = arrayOf(filter)
        /**/
        btnGet.setOnClickListener {
            MainActivity.sendReceiveCommandToBT(this,
                "GETKVMA") {
                val result = it.split(" ")

                if (it.startsWith("ERROR") || result.size < 2) {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                } else if (result[0] == "OK") {
//                    val KV = result[0].toDouble()
//                    val MA = result[1].toDouble()
                    prevKV.text = result[1]
                    prevMA.text = result[2]
                    Toast.makeText(this, "Успешно установлено", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }
}