package com.example.xraydiagnostic

import android.os.Bundle
import android.view.View
import android.view.ViewParent
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SetHeat : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_set_heat)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnGetHeat = findViewById<Button>(R.id.btnGetHeatMode)
        val btnSetHeat = findViewById<Button>(R.id.btnSetHeatMode)

        val getHeatAuto = findViewById<CheckBox>(R.id.GetHeatAuto)

        val heatModes = resources.getStringArray(R.array.HeatModes)

        val spinner = findViewById<Spinner>(R.id.HeatList)

        if (spinner != null) {
            val adapter = ArrayAdapter(this, R.layout.spinner_view, heatModes)

            spinner.adapter = adapter

            spinner.onItemSelectedListener = object :
                AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>,
                                            view: View, position: Int, id: Long) {
                    Toast.makeText(
                        this@SetHeat,
                        "Выбран: " + heatModes[position],
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onNothingSelected(parent: AdapterView<*>) {
                    // write code to perform some action
                }
            }
        }

        btnGetHeat.setOnClickListener {
            MainActivity.sendReceiveCommandToBT(this,
                "GETHEATMODE") {
                if (!it.startsWith("ERROR")) {
                    val param = it.split(" ")

                    if (param[0] == "OK") {

                        spinner.setSelection(param[1].toInt())

                    }
                    Toast.makeText(this, "Состояние получено", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnSetHeat.setOnClickListener {
            MainActivity.sendReceiveCommandToBT(this,
                "SETHEATMODE ${spinner.selectedItemPosition} ${if (getHeatAuto.isChecked) 1 else 0}") {

                if (!it.startsWith("ERROR")) {
                    Toast.makeText(this, "Прогрев выбран", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ошибка1", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}