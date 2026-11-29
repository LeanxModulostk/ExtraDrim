package com.lean.extradim

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun styledButton(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(0xFF1E1E1E.toInt())
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(12) }
        setOnClickListener { onClick() }
    }

    private fun copyCommand() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("comando", ExtraDim.GRANT_COMMAND))
        Toast.makeText(this, "Comando copiado", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(dp(20), dp(24), dp(20), dp(24))
            fitsSystemWindows = true
        }

        status = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
        }
        root.addView(status)

        root.addView(styledButton("Alternar atenuación extra") {
            if (!ExtraDim.setActive(this, !ExtraDim.isActive(this))) {
                Toast.makeText(this, "Falta el permiso", Toast.LENGTH_SHORT).show()
            }
            refresh()
        })

        root.addView(styledButton("Abrir ajustes de Atenuación extra") {
            try {
                startActivity(Intent("android.settings.REDUCE_BRIGHT_COLORS_SETTINGS"))
            } catch (e: Exception) {
                Toast.makeText(this, "No se pudo abrir los ajustes", Toast.LENGTH_SHORT).show()
            }
        })

        root.addView(TextView(this).apply {
            text = "Esta app necesita el permiso WRITE_SECURE_SETTINGS para activar y " +
                    "desactivar la atenuación extra. Concédelo una sola vez con este comando " +
                    "(por ADB o desde un terminal con privilegios):"
            textSize = 14f
            setTextColor(0xFFB0B0B0.toInt())
            setPadding(0, dp(24), 0, dp(8))
        })

        root.addView(TextView(this).apply {
            text = ExtraDim.GRANT_COMMAND
            typeface = Typeface.MONOSPACE
            textSize = 13f
            setTextColor(Color.WHITE)
            setBackgroundColor(0xFF1E1E1E.toInt())
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setTextIsSelectable(true)
            setOnClickListener { copyCommand() }
        })

        root.addView(styledButton("Copiar comando") { copyCommand() })

        setContentView(root)
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val perm = if (ExtraDim.hasPermission(this)) "concedido" else "NO concedido"
        val on = if (ExtraDim.isActive(this)) "activada" else "desactivada"
        status.text = "Permiso: $perm\nAtenuación extra: $on"
    }
}
