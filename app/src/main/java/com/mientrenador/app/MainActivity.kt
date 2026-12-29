
package com.mientrenador.app

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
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

    private val preferencias by lazy {
        getSharedPreferences("MiEntrenador", MODE_PRIVATE)
    }

    private data class EjercicioRegistro(
        val nombre: String,
        val repeticiones: MutableList<Int>,
        val completadas: MutableList<Boolean>
    )

    private val ejerciciosActuales = mutableListOf<EjercicioRegistro>()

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

    private fun crearEjercicio(
        pantalla: LinearLayout,
        nombre: String,
        detalle: String,
        repeticiones: Int,
        numeroSeries: Int = 3
    ) {
        crearTexto(pantalla, nombre)
        crearTexto(pantalla, detalle)

        val ejercicio = EjercicioRegistro(
            nombre,
            MutableList(numeroSeries) { repeticiones },
            MutableList(numeroSeries) { false }
        )

        ejerciciosActuales.add(ejercicio)

        for (i in 0 until numeroSeries) {
            val fila = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(3), 0, dp(3))
            }

            val numero = TextView(this).apply {
                text = "SERIE ${i + 1}"
                textSize = 14f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            }

            val parametrosNumero = LinearLayout.LayoutParams(
                0,
                dp(46),
                1f
            )
            fila.addView(numero, parametrosNumero)

            val campo = EditText(this).apply {
                setText(repeticiones.toString())
                textSize = 16f
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
                hint = "Reps"
                gravity = Gravity.CENTER
                inputType = InputType.TYPE_CLASS_NUMBER
                background = forma(Color.rgb(55, 62, 75))
                setPadding(dp(5), 0, dp(5), 0)
                selectAll()
            }

            val parametrosCampo = LinearLayout.LayoutParams(
                dp(75),
                dp(46)
            )
            parametrosCampo.setMargins(dp(5), 0, dp(8), 0)
            fila.addView(campo, parametrosCampo)

            val boton = TextView(this).apply {
                text = "COMPLETAR"
                textSize = 12f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                background = forma(azul)
                isClickable = true
                isFocusable = true
            }

            val parametrosBoton = LinearLayout.LayoutParams(
                dp(112),
                dp(46)
            )
            fila.addView(boton, parametrosBoton)

            boton.setOnClickListener {
                val valor = campo.text.toString().toIntOrNull()

                if (valor == null || valor <= 0) {
                    Toast.makeText(
                        this,
                        "Introduce un número de repeticiones válido.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                ejercicio.repeticiones[i] = valor
                ejercicio.completadas[i] = !ejercicio.completadas[i]

                if (ejercicio.completadas[i]) {
                    boton.text = "✓ HECHA"
                    boton.background = forma(verde)
                    campo.isEnabled = false
                    campo.setTextColor(Color.LTGRAY)
                } else {
                    boton.text = "COMPLETAR"
                    boton.background = forma(azul)
                    campo.isEnabled = true
                    campo.setTextColor(Color.WHITE)
                }
            }

            val parametrosFila = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            parametrosFila.setMargins(0, dp(2), 0, dp(2))

            fila.background = forma(Color.rgb(30, 36, 47))
            pantalla.addView(fila, parametrosFila)
        }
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
        ejerciciosActuales.clear()

        val pantalla = prepararPantalla()
        val sesion = RoutineCatalog.obtenerPorDia(dia)

        crearTitulo(pantalla, dia)

        if (sesion == null) {
            crearTexto(pantalla, "No hay una rutina configurada para este día.")
        } else {
            crearTexto(pantalla, sesion.titulo.uppercase(Locale.getDefault()))
            crearTexto(pantalla, sesion.enfoque)

            sesion.ejercicios.forEach { ejercicio ->
                val repeticionesIniciales = Regex("\\d+")
                    .find(ejercicio.repeticiones)
                    ?.value
                    ?.toIntOrNull() ?: 10

                val detalle = "${ejercicio.series} series · ${ejercicio.repeticiones} · Descanso: ${ejercicio.descansoSegundos}s\nMaterial: ${ejercicio.material}"

                crearEjercicio(
                    pantalla,
                    ejercicio.nombre.uppercase(Locale.getDefault()),
                    detalle,
                    repeticionesIniciales,
                    ejercicio.series
                )
            }

            crearTexto(
                pantalla,
                "Puedes ajustar las repeticiones de cada serie."
            )

            descanso = sesion.ejercicios.firstOrNull()?.descansoSegundos ?: 60
            crearCronometro(pantalla)

            crearBoton(pantalla, "FINALIZAR ENTRENAMIENTO") {
                finalizarEntrenamiento(dia)
            }
        }

        crearBoton(pantalla, "VOLVER A ENTRENAMIENTOS") {
            mostrarEntrenamientos()
        }
    }

    private fun finalizarEntrenamiento(dia: String) {
        val haySeries = ejerciciosActuales.any { ejercicio ->
            ejercicio.completadas.any { it }
        }

        if (!haySeries) {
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

        val registro = JSONObject()
        registro.put("fecha", fecha)
        registro.put("dia", dia)

        val listaEjercicios = JSONArray()

        for (ejercicio in ejerciciosActuales) {
            val ejercicioJson = JSONObject()
            ejercicioJson.put("nombre", ejercicio.nombre)

            val listaSeries = JSONArray()

            for (i in ejercicio.repeticiones.indices) {
                val serie = JSONObject()
                serie.put("numero", i + 1)
                serie.put("repeticiones", ejercicio.repeticiones[i])
                serie.put("completada", ejercicio.completadas[i])
                listaSeries.put(serie)
            }

            ejercicioJson.put("series", listaSeries)
            listaEjercicios.put(ejercicioJson)
        }

        registro.put("ejercicios", listaEjercicios)

        val historial = try {
            JSONArray(
                preferencias.getString("historial_detallado", "[]") ?: "[]"
            )
        } catch (_: Exception) {
            JSONArray()
        }

        historial.put(registro)

        preferencias.edit()
            .putString("historial_detallado", historial.toString())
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

        val historialAntiguo =
            preferencias.getString("historial", "") ?: ""

        val historialNuevo = try {
            JSONArray(
                preferencias.getString("historial_detallado", "[]") ?: "[]"
            )
        } catch (_: Exception) {
            JSONArray()
        }

        if (historialAntiguo.isBlank() && historialNuevo.length() == 0) {
            crearTexto(pantalla, "Todavía no tienes entrenamientos guardados.")
        }

        for (i in historialNuevo.length() - 1 downTo 0) {
            val registro = historialNuevo.getJSONObject(i)

            crearTexto(
                pantalla,
                "${registro.optString("dia")} · ${registro.optString("fecha")}"
            )

            val ejercicios = registro.optJSONArray("ejercicios")
                ?: JSONArray()

            for (j in 0 until ejercicios.length()) {
                val ejercicio = ejercicios.getJSONObject(j)

                val nombre = ejercicio.optString("nombre")
                val series = ejercicio.optJSONArray("series")
                    ?: JSONArray()

                crearTexto(pantalla, nombre)

                for (k in 0 until series.length()) {
                    val serie = series.getJSONObject(k)

                    val numero = serie.optInt("numero")
                    val reps = serie.optInt("repeticiones")
                    val completada = serie.optBoolean("completada")

                    val estado = if (completada) {
                        "✓ COMPLETADA"
                    } else {
                        "No completada"
                    }

                    val elemento = TextView(this).apply {
                        text = "Serie $numero: $reps repeticiones · $estado"
                        textSize = 14f
                        setTextColor(Color.WHITE)
                        gravity = Gravity.CENTER
                        background = forma(
                            if (completada) verde else azul
                        )
                        setPadding(dp(8), dp(10), dp(8), dp(10))
                    }

                    val parametros = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    parametros.setMargins(0, dp(3), 0, dp(3))
                    pantalla.addView(elemento, parametros)
                }
            }
        }

        if (historialAntiguo.isNotBlank()) {
            crearTexto(pantalla, "ENTRENAMIENTOS ANTERIORES")

            val registros = historialAntiguo
                .split("\n")
                .filter { it.isNotBlank() }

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
