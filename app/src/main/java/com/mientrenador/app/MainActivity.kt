
package com.mientrenador.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.widget.ScrollView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val fondo = Color.rgb(18, 22, 30)

        val pantalla = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 35, 28, 30)
            setBackgroundColor(fondo)
        }

        val scroll = ScrollView(this)
        scroll.addView(pantalla)

        val titulo = TextView(this).apply {
            text = "MI ENTRENADOR"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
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
            text = "\nELIGE TU APARTADO\n"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        pantalla.addView(separador)

        crearBoton(pantalla, "ENTRENAMIENTOS")
        crearBoton(pantalla, "MI CALENDARIO")
        crearBoton(pantalla, "MI PROGRESO")
        crearBoton(pantalla, "HISTORIAL")
        crearBoton(pantalla, "CONFIGURACIÓN")

        val pie = TextView(this).apply {
            text = "\nFUERZA · CONSTANCIA · PROGRESO"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        pantalla.addView(pie)

        setContentView(scroll)
    }

    private fun crearBoton(
        pantalla: LinearLayout,
        nombre: String
    ) {
        val boton = Button(this).apply {
            text = nombre
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(38, 91, 125))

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
            65
        )

        parametros.setMargins(0, 10, 0, 10)
        pantalla.addView(boton, parametros)
    }
}
