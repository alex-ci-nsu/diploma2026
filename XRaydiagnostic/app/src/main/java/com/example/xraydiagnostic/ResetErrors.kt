package com.example.xraydiagnostic

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.w3c.dom.Text

class ResetErrors : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_errors)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnGetErr = findViewById<Button>(R.id.btnGetErrors)
        val btnRes = findViewById<Button>(R.id.btnReset)

        val onOff = findViewById<TextView>(R.id.XRAYONOFF)
        val heatState = findViewById<TextView>(R.id.HEATSTATE)
        val tmpVal = findViewById<TextView>(R.id.TEMPVAL)

        val lowMA = findViewById<CheckBox>(R.id.LOWMA)
        val highMA = findViewById<CheckBox>(R.id.HIGHMA)
        val lowKV = findViewById<CheckBox>(R.id.LOWKV)
        val highKV = findViewById<CheckBox>(R.id.HIGHKV)
        val abnormTemp = findViewById<CheckBox>(R.id.ABNORMALTEMP)

        btnGetErr.setOnClickListener {
            MainActivity.sendReceiveCommandToBT(this,
                "GETERRORS") {
                if (!it.startsWith("ERROR")) {
                    val param = it.split(" ")

                    if (param[0] == "OK") {
                        if (param[1] != "0") {
                            onOff.text = "ВКЛЮЧЕН"
                            onOff.setTextColor(Color.parseColor("#FF00FF00"))
                        } else {
                            onOff.text = "ВЫКЛЮЧЕН"
                            onOff.setTextColor(Color.parseColor("#FFFF0000"))
                        }

                        if (param[2] != "0") {
                            heatState.text = "ПРОГРЕВАЕТСЯ"
                            heatState.setTextColor(getColor(R.color.orange))
                        } else {
                            heatState.text = "ПРОГРЕВА НЕТ"
                            heatState.setTextColor(Color.parseColor("#FFFFFFFF"))
                        }

                        tmpVal.text = "${param[3]}°C"
                        tmpVal.setTextColor(Color.parseColor("#FFFFFFFF"))

                        if (param[4] != "0") {
                            lowMA.isChecked = true
                            lowMA.setTextColor(Color.parseColor("#FFFF0000"))
                        } else {
                            lowMA.setTextColor(getColor(R.color.slate_grey))
                        }

                        if (param[5] != "0") {
                            highMA.isChecked = true
                            highMA.setTextColor(Color.parseColor("#FFFF0000"))
                        } else {
                            highMA.setTextColor(getColor(R.color.slate_grey))
                        }

                        if (param[6] != "0") {
                            lowKV.isChecked = true
                            lowKV.setTextColor(Color.parseColor("#FFFF0000"))
                        } else {
                            lowKV.setTextColor(getColor(R.color.slate_grey))
                        }

                        if (param[7] != "0") {
                            highKV.isChecked = true
                            highKV.setTextColor(Color.parseColor("#FFFF0000"))
                        } else {
                            highKV.setTextColor(getColor(R.color.slate_grey))
                        }

                        if (param[8] != "0") {
                            abnormTemp.isChecked = true
                            abnormTemp.setTextColor(Color.parseColor("#FFFF0000"))
                        } else {
                            abnormTemp.setTextColor(getColor(R.color.slate_grey))
                        }
                    }

                    Toast.makeText(this, "Значения прочитаны", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnRes.setOnClickListener {
            MainActivity.sendReceiveCommandToBT(this,
                "RESETERRORS ${if (lowMA.isChecked) 1 else 0} ${if (highMA.isChecked) 1 else 0} ${if (lowKV.isChecked) 1 else 0} ${if (highKV.isChecked) 1 else 0} ${if (abnormTemp.isChecked) 1 else 0}") {
                if (!it.startsWith("ERROR")) {
                    lowMA.isChecked = false
                    lowMA.setTextColor(getColor(R.color.slate_grey))
                    highMA.isChecked = false
                    highMA.setTextColor(getColor(R.color.slate_grey))
                    lowKV.isChecked = false
                    lowKV.setTextColor(getColor(R.color.slate_grey))
                    highKV.isChecked = false
                    highKV.setTextColor(getColor(R.color.slate_grey))
                    abnormTemp.isChecked = false
                    abnormTemp.setTextColor(getColor(R.color.slate_grey))

                    Toast.makeText(this, "Ошибки сброшены", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}