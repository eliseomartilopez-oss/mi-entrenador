
package com.mientrenador.app

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val fondo = Color.rgb(18, 22, 30)
    private val azul = Color.rgb(38, 91, 125)
    private val verde = Color.rgb(35, 120, 75)

    private var descanso = 60
    private var temporizador: CountDownTimer? = null
    private var textoCronometro: TextView? = null
    private var seriesCompletadas = 0

    private val preferencias by lazy {
        getSharedPreferences("MiEntrenador", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo

        mostrarInicio()
    }

    override fun onDestroy() {
        temporizador?.cancel()
        super.onDestroy()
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
                    seriesCompletadas++
                    text = "✓ SERIE $numero COMPLETADA"
                    background = forma(verde)
                } else {
                    seriesCompletadas--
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
        detenerCronometro()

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
            mostrarHistorial()
        }

        crearBoton(pantalla, "CONFIGURACIÓN") {
            mensajePendiente("Configuración")
        }

        crearTexto(pantalla, "FUERZA · CONSTANCIA · PROGRESO")
    }

    private fun mostrarEntrenamientos() {
        detenerCronometro()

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
        detenerCronometro()
        seriesCompletadas = 0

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

            crearTexto(pantalla, "Pulsa cada serie al terminarla.")

            crearCronometro(pantalla)

            crearBoton(pantalla, "FINALIZAR ENTRENAMIENTO") {
                finalizarEntrenamiento(dia)
            }

        } else {
            crearTexto(pantalla, "Estamos preparando esta rutina.")
        }

        crearBoton(pantalla, "VOLVER A ENTRENAMIENTOS") {
            mostrarEntrenamientos()
        }
    }

    private fun finalizarEntrenamiento(dia: String) {
        if (seriesCompletadas == 0) {
            Toast.makeText(
                this,
                "Marca al menos una serie antes de finalizar.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        detenerCronometro()

        val fecha = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale("es", "ES")
        ).format(Date())

        val registro = "$fecha — $dia — $seriesCompletadas de 6 series"

        val anterior = preferencias.getString("historial", "") ?: ""

        val nuevo = if (anterior.isEmpty()) {
            registro
        } else {
            "$anterior\n$registro"
        }

        preferencias.edit()
            .putString("historial", nuevo)
            .apply()

        Toast.makeText(
            this,
            "¡Entrenamiento guardado!",
            Toast.LENGTH_LONG
        ).show()

        mostrarHistorial()
    }

    private fun mostrarHistorial() {
        detenerCronometro()

        val pantalla = prepararPantalla()

        crearTitulo(pantalla, "MI HISTORIAL")

        val historial = preferencias.getString("historial", "") ?: ""

        if (historial.isBlank()) {
            crearTexto(pantalla, "Todavía no tienes entrenamientos guardados.")
        } else {
            val registros = historial.split("\n").filter { it.isNotBlank() }

            for (registro in registros.reversed()) {
                val elemento = TextView(this).apply {
                    text = registro
                    textSize = 15f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    background = forma(azul)
                    setPadding(dp(12), dp(14), dp(12), dp(14))
                }

                val parametros = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                parametros.setMargins(0, dp(5), 0, dp(5))
                pantalla.addView(elemento, parametros)
            }
        }

        crearBoton(pantalla, "VOLVER AL INICIO") {
            mostrarInicio()
        }
    }

    private fun crearCronometro(pantalla: LinearLayout) {
        crearTexto(pantalla, "DESCANSO ENTRE SERIES")

        textoCronometro = TextView(this).apply {
            text = formatoTiempo(descanso)
            textSize = 38f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(12), 0, dp(12))
        }
        pantalla.addView(textoCronometro)

        crearTexto(pantalla, "ELIGE EL TIEMPO")

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        for (segundos in listOf(30, 60, 90, 120)) {
            val boton = TextView(this).apply {
                text = "${segundos}s"
                textSize = 14f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = forma(
                    if (descanso == segundos) verde else azul
                )

                setOnClickListener {
                    temporizador?.cancel()
                    temporizador = null
                    descanso = segundos
                    textoCronometro?.text = formatoTiempo(descanso)

                    for (i in 0 until fila.childCount) {
                        val elemento = fila.getChildAt(i) as TextView
                        val valor = elemento.text.toString()
                            .replace("s", "").toInt()

                        elemento.background = forma(
                            if (valor == descanso) verde else azul
                        )
                    }
                }
            }

            val parametros = LinearLayout.LayoutParams(
                0,
                dp(42),
                1f
            )
            parametros.setMargins(dp(3), dp(4), dp(3), dp(4))
            fila.addView(boton, parametros)
        }

        pantalla.addView(fila)

        crearBoton(pantalla, "INICIAR DESCANSO") {
            iniciarCronometro()
        }

        crearBoton(pantalla, "DETENER") {
            detenerCronometro()
        }
    }

    private fun iniciarCronometro() {
        temporizador?.cancel()

        val duracion = descanso * 1000L

        temporizador = object : CountDownTimer(duracion, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                val segundos = (millisUntilFinished + 999) / 1000
                textoCronometro?.text = formatoTiempo(segundos.toInt())
            }

            override fun onFinish() {
                textoCronometro?.text = "¡DESCANSO TERMINADO!"

                try {
                    val sonido = ToneGenerator(
                        AudioManager.STREAM_ALARM,
                        100
                    )
                    sonido.startTone(
                        ToneGenerator.TONE_PROP_BEEP,
                        800
                    )
                    textoCronometro?.postDelayed({
                        sonido.release()
                    }, 1000)
                } catch (_: Exception) {
                }

                temporizador = null
            }
        }.start()
    }

    private fun detenerCronometro() {
        temporizador?.cancel()
        temporizador = null
        textoCronometro?.text = formatoTiempo(descanso)
    }

    private fun formatoTiempo(segundos: Int): String {
        val minutos = segundos / 60
        val resto = segundos % 60
        return String.format("%02d:%02d", minutos, resto)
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
