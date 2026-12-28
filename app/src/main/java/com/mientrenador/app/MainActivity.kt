
package com.mientrenador.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pantalla = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            setBackgroundColor(Color.rgb(18, 22, 30))
        }

        val titulo = TextView(this).apply {
            text = "MI ENTRENADOR"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitulo = TextView(this).apply {
            text = "Tu progreso empieza hoy"
            textSize = 18f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val bienvenida = TextView(this).apply {
            text = "\nENTRENAMIENTO\n\nMARTES · JUEVES · SÁBADO\n\nFUERZA · CONSTANCIA · PROGRESO"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        pantalla.addView(titulo)
        pantalla.addView(subtitulo)
        pantalla.addView(bienvenida)

        setContentView(pantalla)
    }
}
