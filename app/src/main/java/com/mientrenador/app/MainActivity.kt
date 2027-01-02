
package com.mientrenador.app

import android.app.Activity
import android.app.Dialog
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.text.InputType
import android.view.Gravity
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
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

    private val fondo = Color.rgb(10, 13, 17)
    private val azul = Color.rgb(35, 44, 53)
    private val verde = Color.rgb(55, 145, 75)
    private val verdeElectrico = Color.rgb(126, 255, 0)
    private val panel = Color.rgb(22, 28, 35)

    private var temporizador: CountDownTimer? = null
    private var dialogoDescanso: Dialog? = null
    private var textoDescanso: TextView? = null
    private var tiempoRestanteMs = 0L

    private val preferencias by lazy {
        getSharedPreferences("MiEntrenador", MODE_PRIVATE)
    }

    private data class EjercicioRegistro(
        val nombre: String,
        val repeticiones: MutableList<Int>,
        val completadas: MutableList<Boolean>
    )

    private val ejerciciosActuales = mutableListOf<EjercicioRegistro>()
    private val mesCalendario = java.util.Calendar.getInstance()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo

        mostrarInicio()
    }

    override fun onDestroy() {
        detenerCronometro()
        super.onDestroy()
    }

    private fun prepararPantalla(centrarVerticalmente: Boolean = false): LinearLayout {
        val contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = (if (centrarVerticalmente) Gravity.CENTER_VERTICAL else Gravity.TOP) or Gravity.CENTER_HORIZONTAL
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
            textSize = 24f
            setTextColor(verdeElectrico)
            gravity = Gravity.START
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(12), 0, dp(18))
        }
        pantalla.addView(titulo)
    }

    private fun crearTexto(pantalla: LinearLayout, texto: String) {
        val mensaje = TextView(this).apply {
            text = texto
            textSize = 15f
            setTextColor(Color.rgb(190, 199, 205))
            gravity = Gravity.START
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
            textSize = 15f
            val secundario = nombre.startsWith("VOLVER")
            setTextColor(if (secundario) Color.WHITE else Color.rgb(10, 15, 10))
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            background = forma(if (secundario) panel else verdeElectrico)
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
        numeroSeries: Int = 3,
        descansoSegundos: Int = 60,
        grupoMuscular: String = "Entrenamiento",
        instrucciones: String = "Realiza el movimiento de forma controlada.",
        material: String = "Peso corporal"
    ) {
        val tarjeta = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                setColor(panel)
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), Color.rgb(48, 65, 53))
            }
        }

        val parametrosTarjeta = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        parametrosTarjeta.setMargins(0, dp(9), 0, dp(9))
        pantalla.addView(tarjeta, parametrosTarjeta)

        val titulo = TextView(this).apply {
            text = nombre
            textSize = 19f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.START
            setPadding(0, 0, 0, dp(5))
        }
        tarjeta.addView(titulo)

        val musculo = TextView(this).apply {
            text = "MÚSCULO PRINCIPAL  ·  $grupoMuscular"
            textSize = 12f
            setTextColor(verdeElectrico)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.START
            setPadding(0, 0, 0, dp(12))
        }
        tarjeta.addView(musculo)

        val etiquetaInstrucciones = TextView(this).apply {
            text = "CÓMO HACERLO"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setTypeface(null, Typeface.BOLD)
        }
        tarjeta.addView(etiquetaInstrucciones)

        val textoInstrucciones = TextView(this).apply {
            text = instrucciones
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.START
            setPadding(0, dp(5), 0, dp(13))
        }
        tarjeta.addView(textoInstrucciones)

        val prescripcion = TextView(this).apply {
            text = "$numeroSeries SERIES  ·  $detalle"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.START
            setPadding(0, 0, 0, dp(7))
        }
        tarjeta.addView(prescripcion)

        val textoMaterial = TextView(this).apply {
            text = "MATERIAL  ·  $material"
            textSize = 13f
            setTextColor(Color.rgb(180, 195, 210))
            gravity = Gravity.START
            setPadding(0, 0, 0, dp(12))
        }
        tarjeta.addView(textoMaterial)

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
                setPadding(dp(7), dp(4), dp(7), dp(4))
                background = forma(Color.rgb(30, 38, 44))
            }

            val numero = TextView(this).apply {
                text = "SERIE ${i + 1}"
                textSize = 13f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            }

            fila.addView(
                numero,
                LinearLayout.LayoutParams(0, dp(46), 1f)
            )

            val campo = EditText(this).apply {
                setText(repeticiones.toString())
                textSize = 16f
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
                hint = "Cantidad"
                gravity = Gravity.CENTER
                inputType = InputType.TYPE_CLASS_NUMBER
                background = forma(Color.rgb(39, 48, 55))
                setPadding(dp(5), 0, dp(5), 0)
                selectAll()
            }

            val parametrosCampo = LinearLayout.LayoutParams(
                dp(75),
                dp(44)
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

            fila.addView(
                boton,
                LinearLayout.LayoutParams(dp(108), dp(44))
            )

            boton.setOnClickListener {
                val valor = campo.text.toString().toIntOrNull()

                if (valor == null || valor <= 0) {
                    Toast.makeText(
                        this,
                        "Introduce una cantidad válida.",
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
                    mostrarDescansoAutomatico(descansoSegundos)
                } else {
                    boton.text = "COMPLETAR"
                    boton.background = forma(verdeElectrico)
                    campo.isEnabled = true
                    campo.setTextColor(Color.WHITE)
                }
            }

            val parametrosFila = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            parametrosFila.setMargins(0, dp(3), 0, dp(3))
            tarjeta.addView(fila, parametrosFila)
        }
    }

    private fun mostrarInicio() {
        detenerCronometro()

        val pantalla = prepararPantalla(centrarVerticalmente = true)

        val marca = TextView(this).apply {
            text = "MI ENTRENADOR"
            textSize = 14f
            letterSpacing = 0.22f
            setTextColor(verdeElectrico)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(8))
        }
        pantalla.addView(marca)

        val lema = TextView(this).apply {
            text = "TU CASA. TU ENTRENAMIENTO. TU PROGRESO."
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(165, 176, 185))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(18))
        }
        pantalla.addView(lema)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(22), dp(26), dp(22), dp(24))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(31, 48, 39),
                    Color.rgb(17, 24, 27),
                    Color.rgb(14, 18, 24)
                )
            ).apply {
                cornerRadius = dp(22).toFloat()
            }
        }

        val heroParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        heroParams.setMargins(0, 0, 0, dp(16))
        pantalla.addView(hero, heroParams)
        val imagenPortada = ImageView(this).apply {
            setImageResource(R.drawable.portada_mi_entrenador)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Portada deportiva de Mi Entrenador"
        }

        val imagenPortadaParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(190)
        )
        imagenPortadaParams.setMargins(0, 0, 0, dp(18))
        hero.addView(imagenPortada, imagenPortadaParams)
        val acento = TextView(this).apply {
            text = "●  ENTRENA A TU MANERA"
            textSize = 11f
            letterSpacing = 0.08f
            setTextColor(verdeElectrico)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        hero.addView(acento)

        val titular = TextView(this).apply {
            text = "HOY ES\nTU DÍA."
            textSize = 38f
            setLineSpacing(0f, 0.92f)
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(8))
        }
        hero.addView(titular)

        val descripcion = TextView(this).apply {
            text = "Construye fuerza. Gana confianza.\nUn entrenamiento cada vez."
            textSize = 14f
            setTextColor(Color.rgb(195, 205, 199))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(20))
        }
        hero.addView(descripcion)

        val empezar = TextView(this).apply {
            text = "EMPEZAR A ENTRENAR   ›"
            textSize = 15f
            letterSpacing = 0.04f
            setTextColor(Color.rgb(10, 15, 10))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(verdeElectrico)
                cornerRadius = dp(14).toFloat()
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { mostrarEntrenamientos() }
        }
        hero.addView(
            empezar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56)
            )
        )

        val seccion = TextView(this).apply {
            text = "TU ESPACIO DE ENTRENAMIENTO"
            textSize = 10f
            letterSpacing = 0.14f
            setTextColor(Color.rgb(139, 153, 160))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(3), 0, dp(9))
        }
        pantalla.addView(seccion)

        val accesos = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        pantalla.addView(accesos)

        fun acceso(etiqueta: String, detalle: String, accion: () -> Unit) {
            val tarjeta = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(14), dp(8), dp(14))
                background = GradientDrawable().apply {
                    setColor(panel)
                    cornerRadius = dp(14).toFloat()
                    setStroke(dp(1), Color.rgb(48, 62, 54))
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { accion() }
            }

            val nombre = TextView(this).apply {
                text = etiqueta
                textSize = 12f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            }
            tarjeta.addView(nombre)

            val subtitulo = TextView(this).apply {
                text = detalle
                textSize = 10f
                setTextColor(Color.rgb(145, 159, 151))
                gravity = Gravity.CENTER
                setPadding(0, dp(5), 0, 0)
            }
            tarjeta.addView(subtitulo)

            val lp = LinearLayout.LayoutParams(0, dp(76), 1f)
            lp.setMargins(dp(4), 0, dp(4), 0)
            accesos.addView(tarjeta, lp)
        }

        acceso("MI SEMANA", "Plan de días") {
            mostrarEntrenamientos()
        }
        acceso("MI PROGRESO", "Tu evolución") {
            mostrarProgreso()
        }
                crearBoton(pantalla, "ACTIVIDADES SUAVES") {
            mostrarActividadesSuaves()
                }
        crearBoton(pantalla, "HISTORIAL") {
            mostrarHistorial()
        }

        val pie = TextView(this).apply {
            text = "FUERZA  ·  CONSTANCIA  ·  PROGRESO"
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(112, 128, 119))
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, 0)
        }
        pantalla.addView(pie)
    }

        private fun mostrarEntrenamientos() {
    detenerCronometro()

    val pantalla = prepararPantalla()

    crearTitulo(pantalla, "ENTRENAMIENTOS")
    crearTexto(pantalla, "Organiza tu semana de entrenamiento")
        val nivelActual = preferencias.getString(
        "nivel_entrenamiento", "Principiante"
    ) ?: "Principiante"

    crearBoton(pantalla, "NIVEL: ${nivelActual.uppercase()}") {
        mostrarSelectorNivel()
    }
    crearBoton(pantalla, "PLANIFICAR MIS DÍAS") {
        mostrarPlanificacion()
    }

    val diasSemana = listOf(
        "Lunes", "Martes", "Miércoles", "Jueves",
        "Viernes", "Sábado", "Domingo"
    )

    val guardados = preferencias.getStringSet(
        "dias_planificados", emptySet()
    ) ?: emptySet()

    val diasSeleccionados = diasSemana.filter {
        it in guardados
    }

    if (diasSeleccionados.isEmpty()) {
        crearTexto(pantalla, "Primero elige tus días de entrenamiento.")
    } else {
        crearTexto(pantalla, "Selecciona el día que quieres entrenar")

        val nivel = preferencias.getString(
            "nivel_entrenamiento", "Principiante"
        ) ?: "Principiante"

        val sesiones = RoutineCatalog.obtenerPlan(
            nivel,
            diasSeleccionados.size
        )

        diasSeleccionados.forEachIndexed { indice, dia ->
            val sesion = sesiones.getOrNull(indice)

            if (sesion != null) {
                crearBoton(pantalla, dia.uppercase()) {
                    mostrarDia(dia.uppercase(), sesion)
                }
            }
        }
    }

    crearBoton(pantalla, "VOLVER AL INICIO") {
        mostrarInicio()
    }
}

        private fun mostrarDia(dia: String, sesion: SesionPlan) {
        detenerCronometro()
        ejerciciosActuales.clear()

        val pantalla = prepararPantalla()

        crearTitulo(pantalla, dia)

        if (sesion == null) {
            crearTexto(pantalla, "No hay una rutina configurada para este día.")
        } else {
            crearTexto(pantalla, sesion.titulo.uppercase(Locale.getDefault()))
            crearTexto(pantalla, sesion.enfoque)
            crearTexto(pantalla, "CALENTAMIENTO")
            crearTexto(pantalla, sesion.calentamiento)
            sesion.ejercicios.forEach { ejercicio ->
                val repeticionesIniciales = Regex("\\d+")
                    .find(ejercicio.repeticiones)
                    ?.value
                    ?.toIntOrNull() ?: 10

                val detalle =
                    "${ejercicio.repeticiones} · Descanso: ${ejercicio.descansoSegundos}s"

                crearEjercicio(
                    pantalla,
                    ejercicio.nombre.uppercase(Locale.getDefault()),
                    detalle,
                    repeticionesIniciales,
                    ejercicio.series,
                    ejercicio.descansoSegundos,
                    ejercicio.grupoMuscular,
                    ejercicio.instrucciones,
                    ejercicio.material
                )
            }

            crearTexto(
                pantalla,
                "Puedes ajustar la cantidad de cada serie."
            )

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

    private fun mostrarDescansoAutomatico(segundos: Int) {
        detenerCronometro()

        val duracion = segundos.coerceAtLeast(1)
        val dialogo = Dialog(this)
        dialogo.setCancelable(false)

        val tarjeta = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(20))
            background = GradientDrawable().apply {
                setColor(panel)
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), Color.rgb(62, 85, 59))
            }
        }

        val encabezado = TextView(this).apply {
            text = "DESCANSO"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        tarjeta.addView(encabezado)

        val contador = TextView(this).apply {
            text = formatoTiempo(duracion)
            textSize = 54f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(18))
        }
        textoDescanso = contador
        tarjeta.addView(contador)

        val ayuda = TextView(this).apply {
            text = "Recupera y prepárate para la siguiente serie"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(14))
        }
        tarjeta.addView(ayuda)

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        fun botonDescanso(etiqueta: String, accion: () -> Unit): TextView {
            return TextView(this).apply {
                text = etiqueta
                textSize = 15f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                background = forma(azul)
                isClickable = true
                isFocusable = true
                setOnClickListener { accion() }
            }
        }

        val menos = botonDescanso("−15 s") {
            ajustarDescanso(-15)
        }

        val mas = botonDescanso("+15 s") {
            ajustarDescanso(15)
        }

        val parametros = LinearLayout.LayoutParams(0, dp(48), 1f)
        parametros.setMargins(dp(4), 0, dp(4), 0)
        fila.addView(menos, parametros)
        fila.addView(mas, parametros)
        tarjeta.addView(fila)

        val saltar = botonDescanso("SALTAR DESCANSO") {
            detenerCronometro()
            dialogo.dismiss()
        }

        val parametrosSaltar = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(48)
        )
        parametrosSaltar.setMargins(0, dp(14), 0, 0)
        tarjeta.addView(saltar, parametrosSaltar)

        dialogo.setContentView(tarjeta)
        dialogo.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogo.show()
        dialogo.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.88f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        dialogoDescanso = dialogo

        dialogo.setOnDismissListener {
            if (dialogoDescanso === dialogo) {
                dialogoDescanso = null
                textoDescanso = null
            }
        }

        iniciarDescanso(duracion)
    }

    private fun iniciarDescanso(segundos: Int) {
        temporizador?.cancel()
        tiempoRestanteMs = segundos.coerceAtLeast(1) * 1000L
        actualizarTextoDescanso()

        temporizador = object : CountDownTimer(tiempoRestanteMs, 250L) {
            override fun onTick(millisUntilFinished: Long) {
                tiempoRestanteMs = millisUntilFinished
                actualizarTextoDescanso()
            }

            override fun onFinish() {
                tiempoRestanteMs = 0L
                actualizarTextoDescanso()
                temporizador = null
                sonarFinDescanso()
                dialogoDescanso?.dismiss()
            }
        }.start()
    }

    private fun ajustarDescanso(segundos: Int) {
        val actual = ((tiempoRestanteMs + 999L) / 1000L).toInt()
        val nuevo = (actual + segundos).coerceAtLeast(1)
        iniciarDescanso(nuevo)
    }

    private fun actualizarTextoDescanso() {
        val segundos = ((tiempoRestanteMs + 999L) / 1000L).toInt()
        textoDescanso?.text = formatoTiempo(segundos)
    }

    private fun sonarFinDescanso() {
        try {
            val sonido = ToneGenerator(AudioManager.STREAM_ALARM, 85)
            sonido.startTone(ToneGenerator.TONE_PROP_BEEP, 500)
            textoDescanso?.postDelayed({ sonido.release() }, 700)
                ?: window.decorView.postDelayed({ sonido.release() }, 700)
        } catch (_: Exception) {
        }
    }

    private fun detenerCronometro() {
        temporizador?.cancel()
        temporizador = null
        tiempoRestanteMs = 0L
        dialogoDescanso?.setOnDismissListener(null)
        dialogoDescanso?.dismiss()
        dialogoDescanso = null
        textoDescanso = null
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
    
    private fun mostrarSelectorNivel() {
        val niveles = arrayOf("Principiante", "Intermedio")

        val nivelActual = preferencias.getString(
            "nivel_entrenamiento", "Principiante"
        ) ?: "Principiante"

        val seleccionado = niveles.indexOf(nivelActual)
            .let { if (it >= 0) it else 0 }

        val dialogo = android.app.AlertDialog.Builder(this)
            .setTitle("ELIGE TU NIVEL")
            .setSingleChoiceItems(
                niveles,
                seleccionado
            ) { ventana, cual ->

                preferencias.edit()
                    .putString("nivel_entrenamiento", niveles[cual])
                    .apply()

                ventana.dismiss()
                mostrarEntrenamientos()
            }
            .setNegativeButton("CANCELAR", null)
            .create()

        dialogo.show()
    }

    
    private fun mostrarPlanificacion() {
    val dias = arrayOf(
        "Lunes", "Martes", "Miércoles", "Jueves",
        "Viernes", "Sábado", "Domingo"
    )

    val guardados = preferencias.getStringSet(
        "dias_planificados", emptySet()
    ) ?: emptySet()

    val seleccionados = guardados
        .filter { it in dias }
        .take(4)
        .toMutableSet()

    val marcados = BooleanArray(dias.size) { i ->
        dias[i] in seleccionados
    }

    val dialogo = android.app.AlertDialog.Builder(this)
        .setTitle("ELIGE 2, 3 O 4 DÍAS DE FUERZA")
        .setMultiChoiceItems(
            dias,
            marcados
        ) { ventana, cual, marcado ->

            if (marcado) {
                if (seleccionados.size >= 4) {
                    (ventana as android.app.AlertDialog)
                        .listView.setItemChecked(cual, false)

                    android.widget.Toast.makeText(
                        this,
                        "Puedes elegir un máximo de 4 días",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                } else {
                    seleccionados.add(dias[cual])
                }
            } else {
                seleccionados.remove(dias[cual])
            }
        }
        .setPositiveButton("GUARDAR", null)
        .setNegativeButton("CANCELAR", null)
        .create()

    dialogo.setOnShowListener {
        dialogo.getButton(
            android.app.AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener {

            if (seleccionados.size < 2) {
                android.widget.Toast.makeText(
                    this,
                    "Selecciona al menos 2 días",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            } else {
                preferencias.edit()
                    .putStringSet(
                        "dias_planificados",
                        HashSet(seleccionados)
                    )
                    .apply()

                dialogo.dismiss()
                mostrarEntrenamientos()
            }
        }
    }

    dialogo.show()
}
    private fun mostrarCalendario(pantalla: LinearLayout) {
    val historial = try {
        JSONArray(preferencias.getString("historial_detallado", "[]") ?: "[]")
    } catch (_: Exception) {
        JSONArray()
    }

    val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val mes = mesCalendario.clone() as java.util.Calendar
    mes.set(java.util.Calendar.DAY_OF_MONTH, 1)

    val cabecera = LinearLayout(this)
    cabecera.orientation = LinearLayout.HORIZONTAL
    cabecera.gravity = Gravity.CENTER

    val anterior = TextView(this)
    anterior.text = "  ‹  "
    anterior.textSize = 28f
    anterior.setTextColor(verdeElectrico)
    anterior.setOnClickListener {
        mesCalendario.add(java.util.Calendar.MONTH, -1)
        mostrarProgreso()
    }

    val nombreMes = TextView(this)
    nombreMes.text = SimpleDateFormat("MMMM yyyy", Locale("es", "ES"))
        .format(mes.time).uppercase(Locale("es", "ES"))
    nombreMes.textSize = 18f
    nombreMes.setTextColor(Color.WHITE)
    nombreMes.gravity = Gravity.CENTER
    
    val siguiente = TextView(this)
    siguiente.text = "  ›  "
    siguiente.textSize = 28f

    val mesActual = java.util.Calendar.getInstance()
    val puedeAvanzar =
        mes.get(java.util.Calendar.YEAR) < mesActual.get(java.util.Calendar.YEAR) ||
        (mes.get(java.util.Calendar.YEAR) == mesActual.get(java.util.Calendar.YEAR) &&
         mes.get(java.util.Calendar.MONTH) < mesActual.get(java.util.Calendar.MONTH))

    siguiente.setTextColor(if (puedeAvanzar) verdeElectrico else Color.GRAY)
    siguiente.isEnabled = puedeAvanzar
    siguiente.setOnClickListener {
        if (puedeAvanzar) {
            mesCalendario.add(java.util.Calendar.MONTH, 1)
            mostrarProgreso()
        }
    }

    cabecera.addView(anterior)
    cabecera.addView(nombreMes, LinearLayout.LayoutParams(0, dp(48), 1f))
    cabecera.addView(siguiente)
    pantalla.addView(cabecera)

    val diasSemana = listOf("L", "M", "X", "J", "V", "S", "D")
    val filaDias = LinearLayout(this)
    filaDias.orientation = LinearLayout.HORIZONTAL

    for (dia in diasSemana) {
        val texto = TextView(this)
        texto.text = dia
        texto.gravity = Gravity.CENTER
        texto.setTextColor(verdeElectrico)
        filaDias.addView(texto, LinearLayout.LayoutParams(0, dp(35), 1f))
    }
    pantalla.addView(filaDias)

    val primerDia = (mes.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7
    val diasMes = mes.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)

    val fechasEntrenadas = mutableSetOf<String>()
    for (i in 0 until historial.length()) {
        val fecha = historial.getJSONObject(i).optString("fecha")
        if (fecha.length >= 10) {
            fechasEntrenadas.add(fecha.substring(0, 10))
        }
    }

    val totalCeldas = ((primerDia + diasMes + 6) / 7) * 7

    for (fila in 0 until totalCeldas / 7) {
        val linea = LinearLayout(this)
        linea.orientation = LinearLayout.HORIZONTAL

        for (columna in 0..6) {
            val numero = fila * 7 + columna - primerDia + 1
            val celda = TextView(this)
            celda.gravity = Gravity.CENTER
            celda.textSize = 15f

            if (numero in 1..diasMes) {
                val fecha = mes.clone() as java.util.Calendar
                fecha.set(java.util.Calendar.DAY_OF_MONTH, numero)
                val clave = formato.format(fecha.time)

                celda.text = numero.toString()
                val entrenado = fechasEntrenadas.contains(clave)
                celda.setTextColor(if (entrenado) Color.BLACK else Color.WHITE)
                celda.background = GradientDrawable().apply {
                    setColor(if (entrenado) verdeElectrico else panel)
                    cornerRadius = dp(8).toFloat()
                }
                celda.setOnClickListener {
                    mostrarDetalleFecha(clave)
                }
            }

            val parametros = LinearLayout.LayoutParams(0, dp(42), 1f)
            parametros.setMargins(dp(2), dp(2), dp(2), dp(2))
            linea.addView(celda, parametros)
        }
                pantalla.addView(linea)
    }

    val leyenda = LinearLayout(this)
    leyenda.orientation = LinearLayout.HORIZONTAL
    leyenda.gravity = Gravity.CENTER
    leyenda.setPadding(0, dp(12), 0, dp(12))

    val entrenado = TextView(this)
    entrenado.text = "■ Entrenado"
    entrenado.setTextColor(verdeElectrico)
    entrenado.textSize = 13f

    val pendiente = TextView(this)
    pendiente.text = "    ■ Sin entrenamiento"
    pendiente.setTextColor(Color.WHITE)
    pendiente.textSize = 13f

    leyenda.addView(entrenado)
    leyenda.addView(pendiente)
    pantalla.addView(leyenda)
}
    private fun mostrarDetalleFecha(fechaSeleccionada: String) {
    val pantalla = prepararPantalla()
    crearTitulo(pantalla, fechaSeleccionada)

    val historial = try {
        JSONArray(preferencias.getString("historial_detallado", "[]") ?: "[]")
    } catch (_: Exception) {
        JSONArray()
    }

    var encontrado = false

    for (i in 0 until historial.length()) {
        val registro = historial.getJSONObject(i)

        if (registro.optString("fecha").startsWith(fechaSeleccionada)) {
            encontrado = true
            crearTexto(pantalla, registro.optString("dia"))

            val ejercicios = registro.optJSONArray("ejercicios") ?: JSONArray()

            for (j in 0 until ejercicios.length()) {
                val ejercicio = ejercicios.getJSONObject(j)
                crearTexto(pantalla, ejercicio.optString("nombre"))

                val series = ejercicio.optJSONArray("series") ?: JSONArray()
                for (k in 0 until series.length()) {
                    val serie = series.getJSONObject(k)
                    if (serie.optBoolean("completada")) {
                        crearTexto(
                            pantalla,
                            "Serie ${serie.optInt("numero")}: ${serie.optInt("repeticiones")} repeticiones"
                        )
                    }
                }
            }
        }
    }

    if (!encontrado) {
        crearTexto(pantalla, "No hay entrenamientos registrados este día.")
    }

    crearBoton(pantalla, "VOLVER") {
        mostrarProgreso()
    }
}
    
    private fun mostrarSiguienteReto(pantalla: LinearLayout, historial: JSONArray) {
        crearTitulo(pantalla, "TU SIGUIENTE RETO")

        crearTexto(
            pantalla,
            "Tu progreso se analiza a partir de tus entrenamientos guardados."
        )

        val sesionesValidas = mutableListOf<JSONObject>()

        for (i in 0 until historial.length()) {
            val registro = historial.optJSONObject(i) ?: continue
            val ejercicios = registro.optJSONArray("ejercicios") ?: JSONArray()
            var tieneTrabajo = false

            for (j in 0 until ejercicios.length()) {
                val series = ejercicios.optJSONObject(j)
                    ?.optJSONArray("series") ?: JSONArray()

                for (k in 0 until series.length()) {
                    if (series.optJSONObject(k)?.optBoolean("completada") == true) {
                        tieneTrabajo = true
                        break
                    }
                }
                if (tieneTrabajo) break
            }

            if (tieneTrabajo) sesionesValidas.add(registro)
        }

        val total = sesionesValidas.size

        val siguienteHito = when {
            total < 5 -> 5
            total < 10 -> 10
            total < 20 -> 20
            total < 30 -> 30
            else -> ((total / 10) + 1) * 10
        }

        if (total == 0) {
            crearTexto(
                pantalla,
                "RETO INICIAL · Completa tu primer entrenamiento."
            )
            return
        }

        crearTexto(
            pantalla,
            "CONSTANCIA · $total entrenamientos completados."
        )

        crearTexto(
            pantalla,
            "SIGUIENTE HITO · $siguienteHito entrenamientos."
        )
                crearTitulo(pantalla, "TUS INSIGNIAS")

        val insignias = listOf(
            1 to "PRIMER PASO",
            5 to "CONSTANCIA",
            10 to "DISCIPLINA",
            20 to "IMPARABLE",
            30 to "ATLETA"
        )

        insignias.forEach { (objetivo, nombre) ->
            val estado = if (total >= objetivo) {
                "CONSEGUIDA"
            } else {
                "BLOQUEADA · FALTAN ${objetivo - total} ENTRENAMIENTOS"
            }

            crearTexto(
                pantalla,
                "$nombre · $estado"
            )
        }
                crearTitulo(pantalla, "RETO DE ESTA SEMANA")

        val diasPlanificados = preferencias.getStringSet(
            "dias_planificados",
            emptySet()
        ) ?: emptySet()

        val objetivoSemanal = diasPlanificados.size

        if (objetivoSemanal == 0) {
            crearTexto(
                pantalla,
                "Configura tus días de entrenamiento para activar tu reto semanal."
            )
        } else {
            val calendarioActual = java.util.Calendar.getInstance()
            val semanaActual = calendarioActual.get(
                java.util.Calendar.WEEK_OF_YEAR
            )
            val anioActual = calendarioActual.get(
                java.util.Calendar.YEAR
            )

            var entrenamientosSemana = 0

            for (registro in sesionesValidas) {
                try {
                    val fecha = SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale("es", "ES")
                    ).parse(registro.optString("fecha"))

                    if (fecha != null) {
                        val calendarioRegistro =
                            java.util.Calendar.getInstance()

                        calendarioRegistro.time = fecha

                        if (
                            calendarioRegistro.get(
                                java.util.Calendar.WEEK_OF_YEAR
                            ) == semanaActual &&
                            calendarioRegistro.get(
                                java.util.Calendar.YEAR
                            ) == anioActual
                        ) {
                            entrenamientosSemana++
                        }
                    }
                } catch (_: Exception) {
                }
            }

            val progresoSemanal = entrenamientosSemana
                .coerceAtMost(objetivoSemanal)

            crearTexto(
                pantalla,
                "OBJETIVO: $objetivoSemanal entrenamientos"
            )

            crearTexto(
                pantalla,
                "COMPLETADOS: $progresoSemanal de $objetivoSemanal"
            )

            crearTexto(
                pantalla,
                if (progresoSemanal >= objetivoSemanal) {
                    "¡RETO SEMANAL CONSEGUIDO!"
                } else {
                    "TE FALTAN ${objetivoSemanal - progresoSemanal} ENTRENAMIENTOS"
                }
            )
        }
        val rendimiento = linkedMapOf<String, MutableList<Int>>()

        for (registro in sesionesValidas) {
            val ejercicios = registro.optJSONArray("ejercicios") ?: JSONArray()

            for (j in 0 until ejercicios.length()) {
                val ejercicio = ejercicios.optJSONObject(j) ?: continue
                val nombre = ejercicio.optString("nombre", "Ejercicio")
                val series = ejercicio.optJSONArray("series") ?: JSONArray()

                var repeticiones = 0
                var completadas = 0

                for (k in 0 until series.length()) {
                    val serie = series.optJSONObject(k) ?: continue

                    if (serie.optBoolean("completada")) {
                        repeticiones += serie.optInt("repeticiones").coerceAtLeast(0)
                        completadas++
                    }
                }

                if (completadas > 0) {
                    rendimiento.getOrPut(nombre) { mutableListOf() }
                        .add(repeticiones)
                }
            }
        }

        crearTitulo(pantalla, "TUS MARCAS PERSONALES")

        rendimiento.forEach { (nombre, resultados) ->
            val mejor = resultados.maxOrNull() ?: 0
            val ultimo = resultados.lastOrNull() ?: 0

            crearTexto(
                pantalla,
                "$nombre\n" +
                    "Mejor marca: $mejor repeticiones totales\n" +
                    "Último registro: $ultimo\n" +
                    "Próximo objetivo: $mejor + 1"
            )
        }

        crearTexto(
            pantalla,
            "PROGRESIÓN INTELIGENTE · Mejora solo si mantienes " +
                "una técnica correcta, sin dolor y con buena recuperación. " +
                "Si no, repite el mismo objetivo."
        )
    }

    private fun mostrarProgreso() {
    val pantalla = prepararPantalla()
    crearTitulo(pantalla, "MI PROGRESO")

    val historial = try {
        JSONArray(
            preferencias.getString("historial_detallado", "[]") ?: "[]"
        )
    } catch (_: Exception) {
        JSONArray()
    }

    var entrenamientos = 0
    var series = 0
    var repeticiones = 0

    val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "ES"))
    val meses = mutableMapOf<String, Int>()

    val calendario = java.util.Calendar.getInstance()
    calendario.set(java.util.Calendar.DAY_OF_MONTH, 1)
    calendario.set(java.util.Calendar.HOUR_OF_DAY, 0)
    calendario.set(java.util.Calendar.MINUTE, 0)
    calendario.set(java.util.Calendar.SECOND, 0)

    val clavesMeses = mutableListOf<String>()
    val nombresMeses = mutableListOf<String>()

    for (i in 0 until 6) {
        val clave = SimpleDateFormat("MM/yyyy", Locale.getDefault())
            .format(calendario.time)
        val nombre = SimpleDateFormat("MMM yy", Locale("es", "ES"))
            .format(calendario.time)

        clavesMeses.add(0, clave)
        nombresMeses.add(0, nombre)
        meses[clave] = 0

        calendario.add(java.util.Calendar.MONTH, -1)
    }

    for (i in 0 until historial.length()) {
        val registro = historial.getJSONObject(i)
        val ejercicios = registro.optJSONArray("ejercicios") ?: JSONArray()

        var sesionCompletada = false

        for (j in 0 until ejercicios.length()) {
            val lista = ejercicios.getJSONObject(j)
                .optJSONArray("series") ?: JSONArray()

            for (k in 0 until lista.length()) {
                val serie = lista.getJSONObject(k)

                if (serie.optBoolean("completada")) {
                    sesionCompletada = true
                    series++
                    repeticiones += serie.optInt("repeticiones")
                }
            }
        }

        if (sesionCompletada) {
            entrenamientos++

            try {
                val fecha = formato.parse(registro.optString("fecha"))
                if (fecha != null) {
                    val clave = SimpleDateFormat(
                        "MM/yyyy",
                        Locale.getDefault()
                    ).format(fecha)

                    if (meses.containsKey(clave)) {
                        meses[clave] = (meses[clave] ?: 0) + 1
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    crearTexto(pantalla, "ENTRENAMIENTOS: $entrenamientos")
    crearTexto(pantalla, "SERIES COMPLETADAS: $series")
    crearTexto(pantalla, "REPETICIONES: $repeticiones")
    mostrarSiguienteReto(pantalla, historial)
    crearBoton(pantalla, "PLANIFICAR DÍAS DE ENTRENAMIENTO") {
    mostrarPlanificacion()
}
    crearTitulo(pantalla, "CALENDARIO DE ENTRENAMIENTOS")
    mostrarCalendario(pantalla)
    crearTitulo(pantalla, "EVOLUCIÓN · 6 MESES")

    val maximo = (meses.values.maxOrNull() ?: 0).coerceAtLeast(1)

    for (i in clavesMeses.indices) {
        val cantidad = meses[clavesMeses[i]] ?: 0
        val barras = "█".repeat((cantidad * 12 / maximo).coerceAtLeast(
            if (cantidad > 0) 1 else 0
        ))

        crearTexto(
            pantalla,
            "${nombresMeses[i]}   $barras   $cantidad"
        )
    }

    crearBoton(pantalla, "VOLVER") {
        mostrarInicio()
    }
}
    private fun mostrarActividadesSuaves() {
        detenerCronometro()

        val pantalla = prepararPantalla()
        crearTitulo(pantalla, "ACTIVIDADES SUAVES")
        crearTexto(
            pantalla,
            "Registra paseos, caminatas, bicicleta y cardio ligero."
        )

        crearBoton(pantalla, "REGISTRAR ACTIVIDAD") {
            val tipos = arrayOf(
                "Paseo",
                "Caminata",
                "Bicicleta",
                "Cardio suave"
            )

            android.app.AlertDialog.Builder(this)
                .setTitle("TIPO DE ACTIVIDAD")
                .setItems(tipos) { _, cual ->

                    val campoDuracion = EditText(this).apply {
                        hint = "Duración en minutos"
                        inputType = InputType.TYPE_CLASS_NUMBER
                    }

                    android.app.AlertDialog.Builder(this)
                        .setTitle(tipos[cual])
                        .setMessage("¿Cuántos minutos has realizado?")
                        .setView(campoDuracion)
                        .setPositiveButton("GUARDAR") { _, _ ->

                            val duracion = campoDuracion.text
                                .toString()
                                .toIntOrNull()

                            if (duracion == null || duracion <= 0) {
                                Toast.makeText(
                                    this,
                                    "Introduce una duración válida.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                val actividades = try {
                                    JSONArray(
                                        preferencias.getString(
                                            "actividades_suaves",
                                            "[]"
                                        ) ?: "[]"
                                    )
                                } catch (_: Exception) {
                                    JSONArray()
                                }

                                val registro = JSONObject()
                                registro.put(
                                    "fecha",
                                    SimpleDateFormat(
                                        "dd/MM/yyyy HH:mm",
                                        Locale("es", "ES")
                                    ).format(Date())
                                )
                                registro.put("tipo", tipos[cual])
                                registro.put("duracion", duracion)

                                actividades.put(registro)

                                preferencias.edit()
                                    .putString(
                                        "actividades_suaves",
                                        actividades.toString()
                                    )
                                    .apply()

                                Toast.makeText(
                                    this,
                                    "Actividad guardada.",
                                    Toast.LENGTH_SHORT
                                ).show()

                                mostrarActividadesSuaves()
                            }
                        }
                        .setNegativeButton("CANCELAR", null)
                        .show()
                }
                .setNegativeButton("CANCELAR", null)
                .show()
        }

        val actividades = try {
            JSONArray(
                preferencias.getString(
                    "actividades_suaves",
                    "[]"
                ) ?: "[]"
            )
        } catch (_: Exception) {
            JSONArray()
        }

        if (actividades.length() == 0) {
            crearTexto(pantalla, "Todavía no tienes actividades registradas.")
        } else {
            crearTexto(pantalla, "HISTORIAL DE ACTIVIDADES")

            for (i in actividades.length() - 1 downTo 0) {
                val actividad = actividades.getJSONObject(i)

                crearTexto(
                    pantalla,
                    "${actividad.optString("tipo")} · " +
                    "${actividad.optInt("duracion")} minutos\n" +
                    actividad.optString("fecha")
                )
            }
        }

        crearBoton(pantalla, "VOLVER AL INICIO") {
            mostrarInicio()
        }
    }

}
