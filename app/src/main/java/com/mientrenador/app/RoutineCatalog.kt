package com.mientrenador.app

data class EjercicioPlan(
    val id: String,
    val nombre: String,
    val series: Int,
    val repeticiones: String,
    val descansoSegundos: Int,
    val material: String,
    val grupoMuscular: String,
    val instrucciones: String
)

data class SesionPlan(
    val id: String,
    val dia: String,
    val titulo: String,
    val enfoque: String,
    val ejercicios: List<EjercicioPlan>
)

object RoutineCatalog {

    val sesiones = listOf(

        // MARTES: EMPUJE + PIERNAS + CORE
        SesionPlan(
            id = "martes",
            dia = "Martes",
            titulo = "Empuje y piernas",
            enfoque = "Pecho, hombros, tríceps y abdomen",
            ejercicios = listOf(

                EjercicioPlan(
                    "flexiones",
                    "Flexiones",
                    3, "8-12", 90,
                    "Peso corporal",
                    "Pecho",
                    "Mantén el cuerpo recto y baja de forma controlada."
                ),

                EjercicioPlan(
                    "sentadillas",
                    "Sentadillas",
                    3, "12-15", 90,
                    "Peso corporal o mochila",
                    "Piernas",
                    "Baja controladamente y mantén los pies apoyados."
                ),

                EjercicioPlan(
                    "aperturas",
                    "Aperturas en el suelo",
                    3, "12-15", 60,
                    "Botellas o mancuernas",
                    "Pecho",
                    "Abre los brazos sin forzar los hombros."
                ),

                EjercicioPlan(
                    "triceps",
                    "Extensión de tríceps",
                    3, "10-12", 60,
                    "Botella o mancuerna",
                    "Tríceps",
                    "Extiende el codo manteniendo el brazo estable."
                ),

                EjercicioPlan(
                    "plancha",
                    "Plancha abdominal",
                    3, "20-40 segundos", 45,
                    "Peso corporal",
                    "Core",
                    "Mantén el abdomen firme y evita hundir la cadera."
                )
            )
        ),

        // JUEVES: ESPALDA + TIRON + CORE
        SesionPlan(
            id = "jueves",
            dia = "Jueves",
            titulo = "Espalda y tirón",
            enfoque = "Espalda, bíceps, tríceps y abdomen",
            ejercicios = listOf(

                EjercicioPlan(
                    "remo_mochila",
                    "Remo con mochila",
                    3, "10-12", 90,
                    "Mochila con peso",
                    "Espalda",
                    "Inclina el tronco manteniendo la espalda neutra y lleva la mochila hacia la cintura."
                ),

                EjercicioPlan(
                    "remo_barra",
                    "Remo en barra baja",
                    3, "6-10", 90,
                    "Barra baja",
                    "Espalda",
                    "Comprueba que la barra esté firmemente anclada antes de utilizarla."
                ),

                EjercicioPlan(
                    "curl_biceps",
                    "Curl de bíceps",
                    3, "10-12", 60,
                    "Botellas o mochila",
                    "Bíceps",
                    "Flexiona los codos sin balancear el cuerpo."
                ),

                EjercicioPlan(
                    "flexiones_cerradas",
                    "Flexiones con manos juntas",
                    2, "6-10", 75,
                    "Peso corporal",
                    "Tríceps",
                    "Mantén los codos cerca del cuerpo. Adapta la dificultad si es necesario."
                ),

                EjercicioPlan(
                    "dead_bug",
                    "Dead bug",
                    3, "10 por lado", 45,
                    "Peso corporal",
                    "Core",
                    "Extiende brazo y pierna contrarios sin despegar la zona lumbar del suelo."
                )
            )
        ),

        // SABADO: PIERNAS + HOMBROS + BRAZOS
        SesionPlan(
            id = "sabado",
            dia = "Sábado",
            titulo = "Piernas y hombros",
            enfoque = "Piernas, hombros, brazos y core",
            ejercicios = listOf(

                EjercicioPlan(
                    "zancadas",
                    "Zancadas hacia delante",
                    3, "10 por pierna", 90,
                    "Peso corporal o mochila",
                    "Piernas",
                    "Da un paso controlado y baja manteniendo el equilibrio."
                ),

                EjercicioPlan(
                    "bisagra",
                    "Peso muerto rumano",
                    3, "10-12", 90,
                    "Mochila o mancuernas",
                    "Piernas",
                    "Lleva la cadera hacia atrás con la espalda neutra."
                ),

                EjercicioPlan(
                    "press_hombros",
                    "Press de hombros",
                    3, "10-12", 60,
                    "Botellas o mancuernas",
                    "Hombros",
                    "Empuja hacia arriba sin arquear la espalda."
                ),

                EjercicioPlan(
                    "extension_triceps",
                    "Extensión de tríceps",
                    3, "10-12", 60,
                    "Botella o mancuerna",
                    "Tríceps",
                    "Realiza el movimiento lentamente y controla la bajada."
                ),

                EjercicioPlan(
                    "bird_dog",
                    "Bird dog",
                    3, "10 por lado", 45,
                    "Peso corporal",
                    "Core",
                    "Extiende brazo y pierna contrarios manteniendo el tronco estable."
                )
            )
        )
    )

    fun obtenerTodas(): List<SesionPlan> {
        return sesiones
    }

    fun obtenerPorId(id: String): SesionPlan? {
        return sesiones.find { it.id == id }
    }

    fun obtenerPorDia(dia: String): SesionPlan? {
        return sesiones.find {
            it.dia.equals(dia, ignoreCase = true)
        }
    }
}
