package com.example.xraydiagnostic

import android.app.ProgressDialog
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

class MainActivity : AppCompatActivity() {
    companion object {
        lateinit var m_progress: ProgressDialog

        fun sendReceiveCommandToBT(activity: AppCompatActivity, command: String, updateUI: (answer: String) -> Unit) {
            val progress = ProgressDialog.show(activity as Context, "Соединение по Bluetooth", "Ожидание ответа..")
            var answer = "ERROR Cannot launch"
            activity.lifecycleScope.launch {
                withContext(Dispatchers.Main) {
                    Toast.makeText(activity as Context, command, Toast.LENGTH_SHORT).show()
                }

                withContext(Dispatchers.IO) {

                    try {
                        val btAdapter = (activity.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter

                        val bob = btAdapter.getRemoteDevice("98:DA:50:04:23:2B") ///
                        val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
                        val btSocket: BluetoothSocket? = bob.createRfcommSocketToServiceRecord(uuid)

                        btSocket?.let {
                            it.connect()

                            if (it.isConnected) {

                                val str: String = command
                                it.outputStream.write(str.toByteArray())

                                it.outputStream.flush()

                                var nTries: Int = 500
                                while (nTries-- > 0) {
                                    if (it.inputStream.available() > 0) break;
                                    Thread.sleep(10)
                                }
                                if (nTries <= 0) {
                                    Log.e("x-ray","************* NO")

                                    it.close()
                                } else {

                                    val b = ByteArray(1000)
                                    val len = it.inputStream.read(b)

                                    answer = b.copyOf(len).toString(Charsets.US_ASCII)

                                    Log.i("x-ray", "|${answer}|")

                                    it.close()
                                }
                            } else {
                                Log.e("x-ray","************* NO")
                                updateUI("ERROR Ошибка связи. Выключен Bluetooth?")
                            }
                        }
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }

                    progress.dismiss()
                }
                withContext(Dispatchers.IO) {
                    Toast.makeText(activity as Context, answer.trim(), Toast.LENGTH_SHORT).show()
                    updateUI(answer.trim())
                }
            }

        }

    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btn = findViewById<Button>(R.id.btnSetParam)

        btn.setOnClickListener {
            val intent = Intent(this, SetKVMA::class.java)
            startActivity(intent)
        }

        val btnSetTime = findViewById<Button>(R.id.btnSetTime)

        btnSetTime.setOnClickListener {
            val intent = Intent(this, SetTimeActivity::class.java)
            startActivity(intent)
        }

        val btnResetErrors = findViewById<Button>(R.id.btnErrors)

        btnResetErrors.setOnClickListener {
            val intent = Intent(this, ResetErrors::class.java)
            startActivity(intent)
        }

        val btnSetHeat = findViewById<Button>(R.id.btnSetHeat)

        btnSetHeat.setOnClickListener {
            val intent = Intent(this, SetHeat::class.java)
            startActivity(intent)
        }

        val btnSetWd = findViewById<Button>(R.id.btnSetWatchdog)

        btnSetWd.setOnClickListener {
            val intent = Intent(this, SetWatchdog::class.java)
            startActivity(intent)
        }

        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)

        btnStart.setOnClickListener {
            sendReceiveCommandToBT(this,
                "START") {
                if (!it.startsWith("ERROR")) {
                    Toast.makeText(this, "Запущено", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnStop.setOnClickListener {
            sendReceiveCommandToBT(this,
                "STOP") {
                if (!it.startsWith("ERROR")) {
                    Toast.makeText(this, "Остановлено", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val btnGS = findViewById<Button>(R.id.btnGetStatus)
        val tvI1 = findViewById<TextView>(R.id.tvI1)
        val tvI2 = findViewById<TextView>(R.id.tvI2)
        val tvI3 = findViewById<TextView>(R.id.tvI3)

        btnGS.setOnClickListener {
            sendReceiveCommandToBT(this,
                "GETSTATUS") {
                if (!it.startsWith("ERROR")) {
                    val param = it.split(" ")
                    if (param[0] == "OK" && param[1] == "0" && param[2] == "0") {
                        tvI3.setTextColor(Color.parseColor("#FFFF0000"))
                        tvI1.setTextColor(getColor(R.color.slate_grey))
                        tvI2.setTextColor(getColor(R.color.slate_grey))
                    } else if (param[0] == "OK" && param[1] == "1" && param[2] == "0") {
                        tvI2.setTextColor(getColor(R.color.orange))
                        tvI1.setTextColor(getColor(R.color.slate_grey))
                        tvI3.setTextColor(getColor(R.color.slate_grey))
                    } else if (param[0] == "OK" && param[1] == "1" && param[2] == "1") {
                        tvI1.setTextColor(getColor(R.color.bright_fern))
                        tvI2.setTextColor(getColor(R.color.slate_grey))
                        tvI3.setTextColor(getColor(R.color.slate_grey))
                    }
                    Toast.makeText(this, "Состояние получено", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}