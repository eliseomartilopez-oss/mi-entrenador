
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
        val forma = GradientDrawable().apply {
            setColor(azul)
            cornerRadius = dp(12).toFloat()
        }

        val boton = TextView(this).apply {
            text = nombre
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            background = forma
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

        crearTexto(pantalla, "También podremos iniciar entrenamientos en otros días.")

        crearBoton(pantalla, "VOLVER AL INICIO") {
            mostrarInicio()
        }
    }

    private fun mostrarDia(dia: String) {
        val pantalla = prepararPantalla()

        crearTitulo(pantalla, dia)
        crearTexto(pantalla, "TU RUTINA DE ENTRENAMIENTO")
        crearTexto(
            pantalla,
            "Aquí aparecerán tus ejercicios, series, repeticiones y descansos."
        )

        crearTexto(
            pantalla,
            "Estamos preparando tu rutina para este día."
        )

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
