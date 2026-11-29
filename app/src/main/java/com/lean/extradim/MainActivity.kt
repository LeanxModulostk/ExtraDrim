package com.lean.extradim

import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Pantalla mínima: sirve para abrir la app una vez (sale del estado "detenida"),
 * ver el estado del permiso y probar el cambio sin pasar por el mosaico.
 */
class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        status = TextView(this).apply { textSize = 16f }
        val btn = Button(this).apply {
            text = "Activar / desactivar atenuación extra"
            setOnClickListener {
                val r = DimControl.toggle(this@MainActivity)
                refresh(r)
            }
        }
        root.addView(status, ViewGroup.LayoutParams(-1, -2))
        root.addView(btn, ViewGroup.LayoutParams(-1, -2))
        setContentView(root)
        refresh(null)
    }

    private fun refresh(last: String?) {
        val perm = checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") ==
            PackageManager.PERMISSION_GRANTED
        status.text = buildString {
            appendLine("Versión 1.1")
            appendLine("Permiso WRITE_SECURE_SETTINGS: " + if (perm) "concedido" else "NO concedido")
            appendLine("Atenuación extra: " + if (DimControl.read(this@MainActivity) == 1) "activada" else "desactivada")
            if (last != null) appendLine("Último cambio: $last")
            appendLine()
            append("Añade el mosaico 'Atenuación extra' en ajustes rápidos.")
        }
    }
}
