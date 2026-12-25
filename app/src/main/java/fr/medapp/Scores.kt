package fr.medapp

data class Mesure(
    val heure: Long,
    val fc: Int? = null, val pas: Int? = null, val fr: Int? = null, val spo2: Int? = null,
    val y: Int? = null, val v: Int? = null, val m: Int? = null,
    val uid: String = java.util.UUID.randomUUID().toString(),
) {
    val gcs: Int? get() = if (y != null && v != null && m != null) y + v + m else null
    val indiceChoc: Double? get() = if (fc != null && pas != null && pas > 0) fc.toDouble() / pas else null
}

/** MGAP (Sartorius 2010) : 3 à 29 ; >= 23 risque faible, 18-22 intermédiaire, < 18 élevé. */
fun mgap(gcs: Int?, pas: Int?, age: Int?, penetrant: Boolean?): Int? {
    if (gcs == null || pas == null || age == null || penetrant == null) return null
    return gcs + (if (pas > 120) 5 else if (pas >= 60) 3 else 0) +
        (if (age < 60) 5 else 0) + (if (penetrant) 0 else 4)
}

/** Surface cutanée brûlée adulte, règle des 9 de Wallace (%). */
val ZONES = linkedMapOf(
    "Tête et cou" to 9, "Thorax / abdomen" to 18, "Dos / fesses" to 18,
    "Bras droit" to 9, "Bras gauche" to 9, "Jambe droite" to 18, "Jambe gauche" to 18, "Périnée" to 1,
)

fun scb(zones: Set<String>): Int = zones.sumOf { ZONES[it] ?: 0 }
