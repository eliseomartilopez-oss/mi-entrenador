
package com.mientrenador.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView
import android.widget.Toast

class MainActivity : Activity() {

    private val fondo = Color.rgb(18, 22, 30)
    private val azul = Color.rgb(38, 91, 125)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo

        val pantalla = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(12), dp(20), dp(12))
            setBackgroundColor(fondo)
        }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(fondo)
            isFillViewport = true
            addView(pantalla)
        }

        val titulo = TextView(this).apply {
            text = "MI ENTRENADOR"
            textSize = 29f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
        }

        val subtitulo = TextView(this).apply {
            text = "Tu progreso empieza hoy"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        pantalla.addView(titulo)
        pantalla.addView(subtitulo)

        val separador = TextView(this).apply {
            text = "ELIGE TU APARTADO"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(10))
        }

        pantalla.addView(separador)

        crearBoton(pantalla, "ENTRENAMIENTOS")
        crearBoton(pantalla, "MI CALENDARIO")
        crearBoton(pantalla, "MI PROGRESO")
        crearBoton(pantalla, "HISTORIAL")
        crearBoton(pantalla, "CONFIGURACIÓN")

        val pie = TextView(this).apply {
            text = "FUERZA · CONSTANCIA · PROGRESO"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(4))
        }

        pantalla.addView(pie)

        setContentView(scroll)
    }

    private fun crearBoton(
        pantalla: LinearLayout,
        nombre: String
    ) {
        val forma = GradientDrawable().apply {
            setColor(azul)
            cornerRadius = dp(12).toFloat()
        }

        val boton = TextView(this).apply {
            text = nombre
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            background = forma
            isClickable = true
            isFocusable = true

            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "$nombre: próximamente",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val parametros = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(44)
        )

        parametros.setMargins(0, dp(4), 0, dp(4))
        pantalla.addView(boton, parametros)
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }
}
