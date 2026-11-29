package com.lean.extradim

import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private val key = "reduce_bright_colors_activated"
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            fitsSystemWindows = true
        }
        status = TextView(this).apply { textSize = 16f }
        val toggle = Button(this).apply {
            text = "Alternar atenuación extra"
            setOnClickListener {
                val cur = Settings.Secure.getInt(contentResolver, key, 0)
                try {
                    Settings.Secure.putInt(contentResolver, key, if (cur == 1) 0 else 1)
                } catch (e: SecurityException) {
                    status.text = "Sin permiso: usa el botón de root"
                    return@setOnClickListener
                }
                refresh()
            }
        }
        val grant = Button(this).apply {
            text = "Conceder permiso con root"
            setOnClickListener {
                try {
                    Runtime.getRuntime().exec(arrayOf("su", "-c",
                        "pm grant $packageName android.permission.WRITE_SECURE_SETTINGS")).waitFor()
                } catch (_: Exception) { }
                refresh()
            }
        }
        val settings = Button(this).apply {
            text = "Abrir ajustes de Atenuación extra"
            setOnClickListener {
                try {
                    startActivity(android.content.Intent("android.settings.REDUCE_BRIGHT_COLORS_SETTINGS"))
                } catch (_: Exception) {
                    try {
                        Runtime.getRuntime().exec(arrayOf("su", "-c",
                            "am start -a android.settings.REDUCE_BRIGHT_COLORS_SETTINGS"))
                    } catch (_: Exception) { }
                }
            }
        }
        root.addView(status); root.addView(toggle); root.addView(grant); root.addView(settings)
        setContentView(root)
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val granted = checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") ==
                PackageManager.PERMISSION_GRANTED
        val cur = Settings.Secure.getInt(contentResolver, key, 0)
        status.text = "WRITE_SECURE_SETTINGS: ${if (granted) "concedido" else "NO concedido"}\n" +
                "$key = $cur"
    }
}
