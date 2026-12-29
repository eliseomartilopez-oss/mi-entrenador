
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
    private val verde = Color.rgb(35, 120, 75)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo

        mostrarInicio()
    }

    private fun prepararPantalla(): LinearLayout {
        val contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(fondo)
        }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(fondo)
            isFillViewport = true
            addView(contenido)
        }

        setContentView(scroll)
        return contenido
    }

    private fun crearTitulo(pantalla: LinearLayout, texto: String) {
        val titulo = TextView(this).apply {
            text = texto
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(12), 0, dp(18))
        }
        pantalla.addView(titulo)
    }

    private fun crearTexto(pantalla: LinearLayout, texto: String) {
        val mensaje = TextView(this).apply {
            text = texto
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(10), dp(8), dp(10))
        }
        pantalla.addView(mensaje)
    }

    private fun crearBoton(
        pantalla: LinearLayout,
        nombre: String,
        accion: () -> Unit
    ) {
        val boton = TextView(this).apply {
            text = nombre
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            background = forma(azul)
            isClickable = true
            isFocusable = true
            setOnClickListener { accion() }
        }

        val parametros = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(50)
        )
        parametros.setMargins(0, dp(6), 0, dp(6))
        pantalla.addView(boton, parametros)
    }

    private fun forma(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(12).toFloat()
        }
    }

    private fun crearSerie(
        pantalla: LinearLayout,
        numero: Int,
        repeticiones: Int
    ) {
        var completada = false

        val serie = TextView(this).apply {
            text = "SERIE $numero  ·  $repeticiones REPETICIONES"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            background = forma(azul)
            isClickable = true
            isFocusable = true

            setOnClickListener {
                completada = !completada

                if (completada) {
                    text = "✓ SERIE $numero COMPLETADA"
                    background = forma(verde)
                } else {
                    text = "SERIE $numero  ·  $repeticiones REPETICIONES"
                    background = forma(azul)
                }
            }
        }

        val parametros = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(48)
        )
        parametros.setMargins(0, dp(4), 0, dp(4))
        pantalla.addView(serie, parametros)
    }

    private fun crearEjercicio(
        pantalla: LinearLayout,
        nombre: String,
        detalle: String,
        repeticiones: Int
    ) {
        crearTexto(pantalla, nombre)
        crearTexto(pantalla, detalle)

        crearSerie(pantalla, 1, repeticiones)
        crearSerie(pantalla, 2, repeticiones)
        crearSerie(pantalla, 3, repeticiones)
    }

    private fun mostrarInicio() {
        val pantalla = prepararPantalla()

        crearTitulo(pantalla, "MI ENTRENADOR")
        crearTexto(pantalla, "Tu progreso empieza hoy")
        crearTexto(pantalla, "ELIGE TU APARTADO")

        crearBoton(pantalla, "ENTRENAMIENTOS") {
            mostrarEntrenamientos()
        }

        crearBoton(pantalla, "MI CALENDARIO") {
            mensajePendiente("Mi calendario")
        }

        crearBoton(pantalla, "MI PROGRESO") {
            mensajePendiente("Mi progreso")
        }

        crearBoton(pantalla, "HISTORIAL") {
            mensajePendiente("Historial")
        }

        crearBoton(pantalla, "CONFIGURACIÓN") {
            mensajePendiente("Configuración")
        }

        crearTexto(pantalla, "FUERZA · CONSTANCIA · PROGRESO")
    }

    private fun mostrarEntrenamientos() {
        val pantalla = prepararPantalla()

        crearTitulo(pantalla, "ENTRENAMIENTOS")
        crearTexto(pantalla, "Selecciona el día que quieres entrenar")

        crearBoton(pantalla, "MARTES") {
            mostrarDia("MARTES")
        }

        crearBoton(pantalla, "JUEVES") {
            mostrarDia("JUEVES")
        }

        crearBoton(pantalla, "SÁBADO") {
            mostrarDia("SÁBADO")
        }

        crearTexto(pantalla, "También podremos entrenar otros días.")

        crearBoton(pantalla, "VOLVER AL INICIO") {
            mostrarInicio()
        }
    }

    private fun mostrarDia(dia: String) {
        val pantalla = prepararPantalla()

        crearTitulo(pantalla, dia)

        if (dia == "MARTES") {
            crearTexto(pantalla, "TU RUTINA")
            crearEjercicio(
                pantalla,
                "FLEXIONES",
                "3 series de 10 repeticiones",
                10
            )

            crearEjercicio(
                pantalla,
                "APERTURAS EN EL SUELO",
                "Con botellas de 3 litros · 3 series",
                15
            )

            crearTexto(pantalla, "Pulsa cada serie cuando la hayas terminado.")
        } else {
            crearTexto(pantalla, "Estamos preparando esta rutina.")
        }

        crearBoton(pantalla, "VOLVER A ENTRENAMIENTOS") {
            mostrarEntrenamientos()
        }
    }

    private fun mensajePendiente(nombre: String) {
        Toast.makeText(
            this,
            "$nombre: próximamente",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }
}
