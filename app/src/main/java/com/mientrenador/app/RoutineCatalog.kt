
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
    val ejercicios: List<EjercicioPlan>,
    val calentamiento: String = ""
)

object RoutineCatalog {

    private val cuerpoA = SesionPlan(
        id = "cuerpo_a",
        dia = "A",
        titulo = "Cuerpo completo A",
        enfoque = "Pecho, espalda, piernas, hombros y core",
        calentamiento = "5 minutos de paseo ligero o marcha en el sitio. Después, movilidad de hombros y caderas, 10 sentadillas suaves y 8 flexiones apoyadas en pared.",
        ejercicios = listOf(
            EjercicioPlan("sentadilla_a", "Sentadilla", 3, "10-15", 90, "Peso corporal o mochila", "Piernas", "Baja de forma controlada, mantén los pies apoyados y evita cualquier dolor de rodilla."),
            EjercicioPlan("flexiones_a", "Flexiones", 3, "8-12", 90, "Peso corporal", "Pecho y tríceps", "Puedes apoyar las manos en una superficie elevada o las rodillas. Mantén el cuerpo alineado."),
            EjercicioPlan("remo_a", "Remo con mochila", 3, "10-12", 90, "Mochila", "Espalda y bíceps", "Inclina el tronco desde la cadera, mantén la espalda neutra y lleva la mochila hacia la cintura."),
            EjercicioPlan("press_a", "Press de hombros", 2, "10-12", 60, "Botellas o mochila", "Hombros", "Empuja sin arquear la zona lumbar. Usa una carga que puedas controlar."),
            EjercicioPlan("deadbug_a", "Dead bug", 3, "8-10 por lado", 45, "Peso corporal", "Core", "Extiende brazo y pierna contrarios manteniendo el abdomen firme y la espalda estable.")
        )
    )

    private val cuerpoB = SesionPlan(
        id = "cuerpo_b",
        dia = "B",
        titulo = "Cuerpo completo B",
        enfoque = "Piernas, espalda, pecho, brazos y core",
        calentamiento = "5 minutos de paseo ligero o bicicleta suave. Después, movilidad de cadera y tobillos, círculos de brazos y 10 bisagras de cadera sin peso.",
        ejercicios = listOf(
            EjercicioPlan("zancada_b", "Zancada hacia delante", 2, "8-10 por pierna", 90, "Peso corporal", "Piernas y glúteos", "Da un paso controlado. Reduce el recorrido o sustituye por sentadillas si notas molestias en la rodilla."),
            EjercicioPlan("remo_barra_b", "Remo invertido", 3, "6-10", 90, "Barra baja firmemente anclada", "Espalda y bíceps", "Comprueba el anclaje antes de empezar. Mantén el cuerpo alineado y adapta la inclinación."),
            EjercicioPlan("flexiones_b", "Flexiones inclinadas", 3, "8-12", 75, "Superficie estable", "Pecho y tríceps", "Apoya las manos en una superficie firme. Mantén el cuerpo recto durante todo el movimiento."),
            EjercicioPlan("curl_b", "Curl de bíceps", 2, "10-12", 60, "Botellas o mochila", "Bíceps", "Flexiona los codos sin balancear el cuerpo."),
            EjercicioPlan("bird_b", "Bird dog", 3, "8-10 por lado", 45, "Peso corporal", "Core", "Extiende brazo y pierna contrarios sin girar la pelvis.")
        )
    )

    private val cuerpoC = SesionPlan(
        id = "cuerpo_c",
        dia = "C",
        titulo = "Cuerpo completo C",
        enfoque = "Trabajo global con énfasis en piernas, espalda y hombros",
        calentamiento = "5 minutos de caminata o marcha suave. Añade movilidad de hombros, cadera y tobillos y una serie ligera de los primeros ejercicios.",
        ejercicios = listOf(
            EjercicioPlan("sentadilla_c", "Sentadilla con pausa", 3, "10-12", 90, "Peso corporal o mochila", "Piernas", "Haz una pausa breve abajo solo si resulta cómoda. Mantén el control."),
            EjercicioPlan("remo_c", "Remo unilateral", 3, "10-12 por lado", 75, "Mochila o botella", "Espalda", "Apoya una mano, mantén la espalda neutra y lleva el peso hacia la cadera."),
            EjercicioPlan("aperturas_c", "Aperturas de pecho en el suelo", 2, "10-12", 60, "Botellas ligeras", "Pecho", "Usa poco peso y no fuerces el recorrido de los hombros."),
            EjercicioPlan("elevaciones_c", "Elevaciones laterales", 2, "12-15", 60, "Botellas ligeras", "Hombros", "Eleva los brazos hasta una altura cómoda, sin impulsos."),
            EjercicioPlan("plancha_c", "Plancha", 3, "20-30 segundos", 45, "Peso corporal", "Core", "Mantén el abdomen firme y evita hundir la zona lumbar.")
        )
    )

    private val superiorA = SesionPlan(
        id = "superior_a",
        dia = "Superior A",
        titulo = "Tren superior A",
        enfoque = "Pecho, espalda, hombros, bíceps y tríceps",
        calentamiento = "5 minutos de paseo o cardio suave. Después, círculos de brazos, movilidad escapular y una serie fácil de flexiones y remo.",
        ejercicios = listOf(
            EjercicioPlan("flexiones_sa", "Flexiones", 3, "8-12", 90, "Peso corporal", "Pecho y tríceps", "Adapta la inclinación a tu nivel y mantén el cuerpo alineado."),
            EjercicioPlan("remo_sa", "Remo invertido", 3, "6-10", 90, "Barra baja firmemente anclada", "Espalda y bíceps", "Comprueba el anclaje y adapta la inclinación para controlar cada repetición."),
            EjercicioPlan("press_sa", "Press de hombros", 2, "10-12", 60, "Botellas o mochila", "Hombros", "Evita arquear la espalda al empujar."),
            EjercicioPlan("curl_sa", "Curl de bíceps", 2, "10-12", 60, "Botellas o mochila", "Bíceps", "Mantén los codos cerca del cuerpo."),
            EjercicioPlan("triceps_sa", "Extensión de tríceps", 2, "10-12", 60, "Botella", "Tríceps", "Extiende los codos lentamente y controla la bajada.")
        )
    )

    private val inferiorA = SesionPlan(
        id = "inferior_a",
        dia = "Inferior A",
        titulo = "Tren inferior A",
        enfoque = "Cuádriceps, glúteos, isquiotibiales y core",
        calentamiento = "5 minutos de caminata suave. Añade movilidad de tobillos y cadera, 10 sentadillas sin peso y 10 bisagras de cadera.",
        ejercicios = listOf(
            EjercicioPlan("sentadilla_ia", "Sentadilla", 3, "10-15", 90, "Peso corporal o mochila", "Cuádriceps y glúteos", "Mantén los pies apoyados y baja solo hasta donde resulte cómodo."),
            EjercicioPlan("bisagra_ia", "Bisagra de cadera", 3, "10-12", 90, "Mochila", "Isquiotibiales y glúteos", "Lleva la cadera atrás con la espalda neutra. No fuerces el recorrido."),
            EjercicioPlan("zancada_ia", "Zancada hacia delante", 2, "8 por pierna", 90, "Peso corporal", "Piernas", "Realiza pasos cortos y controlados. Sustituye por sentadilla si molesta la rodilla."),
            EjercicioPlan("gemelos_ia", "Elevación de gemelos", 2, "12-15", 60, "Peso corporal", "Gemelos", "Sube y baja lentamente, sujetándote si necesitas equilibrio."),
            EjercicioPlan("deadbug_ia", "Dead bug", 3, "8 por lado", 45, "Peso corporal", "Core", "Mantén el abdomen activo y evita arquear la espalda.")
        )
    )

    private val superiorB = SesionPlan(
        id = "superior_b",
        dia = "Superior B",
        titulo = "Tren superior B",
        enfoque = "Espalda, pecho, hombros y brazos",
        calentamiento = "5 minutos de paseo o bicicleta suave. Movilidad de hombros y escápulas y una serie ligera de remo y flexiones inclinadas.",
        ejercicios = listOf(
            EjercicioPlan("remo_sb", "Remo unilateral", 3, "10-12 por lado", 90, "Mochila o botella", "Espalda y bíceps", "Apoya una mano y mantén la espalda neutra."),
            EjercicioPlan("flexiones_sb", "Flexiones inclinadas", 3, "8-12", 75, "Superficie estable", "Pecho y tríceps", "Usa una altura que permita completar las repeticiones con buena técnica."),
            EjercicioPlan("laterales_sb", "Elevaciones laterales", 2, "12-15", 60, "Botellas ligeras", "Hombros", "No balancees el tronco y usa poco peso."),
            EjercicioPlan("curl_sb", "Curl de bíceps", 2, "10-12", 60, "Botellas o mochila", "Bíceps", "Controla la subida y la bajada."),
            EjercicioPlan("triceps_sb", "Extensión de tríceps", 2, "10-12", 60, "Botella", "Tríceps", "Evita movimientos bruscos y mantén los codos estables.")
        )
    )

    private val inferiorB = SesionPlan(
        id = "inferior_b",
        dia = "Inferior B",
        titulo = "Tren inferior B",
        enfoque = "Piernas, glúteos, estabilidad y core",
        calentamiento = "5 minutos de caminata ligera. Movilidad de cadera y tobillos, marcha elevando ligeramente las rodillas y una serie suave de sentadillas.",
        ejercicios = listOf(
            EjercicioPlan("sentadilla_ib", "Sentadilla con pausa", 3, "10-12", 90, "Peso corporal o mochila", "Piernas", "Haz una pausa breve si no causa molestias. Mantén el control."),
            EjercicioPlan("bisagra_ib", "Bisagra de cadera", 3, "10-12", 90, "Mochila", "Glúteos e isquiotibiales", "Lleva la cadera atrás sin redondear la espalda."),
            EjercicioPlan("step_ib", "Subida a escalón bajo", 2, "8 por pierna", 75, "Escalón estable", "Piernas y glúteos", "Utiliza un escalón bajo y estable. Si molesta la rodilla, omite este ejercicio."),
            EjercicioPlan("gemelos_ib", "Elevación de gemelos", 2, "12-15", 60, "Peso corporal", "Gemelos", "Realiza el movimiento lentamente."),
            EjercicioPlan("bird_ib", "Bird dog", 3, "8 por lado", 45, "Peso corporal", "Core", "Mantén el tronco estable mientras extiendes brazo y pierna contrarios.")
        )
    )

    fun obtenerPlan(nivel: String, numeroDias: Int): List<SesionPlan> {
        val sesiones = when (numeroDias) {
            2 -> listOf(cuerpoA, cuerpoB)
            3 -> listOf(cuerpoA, cuerpoB, cuerpoC)
            4 -> listOf(superiorA, inferiorA, superiorB, inferiorB)
            else -> emptyList()
        }

        return sesiones.map { sesion ->
            val principiante = nivel.equals("Principiante", ignoreCase = true)
            sesion.copy(
                ejercicios = sesion.ejercicios.map { ejercicio ->
                    if (principiante) {
                        ejercicio.copy(
                            series = ejercicio.series.coerceAtMost(2),
                            repeticiones = when {
                                ejercicio.repeticiones.contains("segundos") ->
                                    "15-20 segundos"
                                ejercicio.repeticiones.contains("por lado") ->
                                    "6-8 por lado"
                                else -> "8-10"
                            },
                            descansoSegundos = (ejercicio.descansoSegundos + 15).coerceAtMost(120)
                        )
                    } else {
                        ejercicio
                    }
                }
            )
        }
    }

    fun obtenerTodas(): List<SesionPlan> {
        return listOf(cuerpoA, cuerpoB, cuerpoC, superiorA, inferiorA, superiorB, inferiorB)
    }

    fun obtenerPorId(id: String): SesionPlan? {
        return obtenerTodas().find { it.id == id }
    }

    fun obtenerPorDia(dia: String): SesionPlan? {
        return obtenerTodas().find {
            it.dia.equals(dia, ignoreCase = true)
        }
    }
}
