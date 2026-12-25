package fr.medapp

/** Référentiel SC V4 (09/07/2025). */
enum class Categorie(val libelle: String) {
    ALPHA("ALPHA"), BRAVO("BRAVO"), CHARLIE("CHARLIE"), DEPASSE("DÉPASSÉ")
}

/** Réponses START X-ABC ; null = pas encore évalué. */
data class Start(
    val valide: Boolean? = null,
    val hemorragieNonTraitee: Boolean? = null,
    val respire: Boolean? = null,
    val respireApresLva: Boolean? = null,
    val frAnormale: Boolean? = null,
    val poulsRadial: Boolean? = null,
    val conscient: Boolean? = null,
)

/** Arbre décisionnel p. 18 ; null = triage incomplet. */
fun trier(s: Start): Categorie? = when {
    s.valide == null -> null
    s.valide -> Categorie.CHARLIE
    s.hemorragieNonTraitee == null -> null
    s.hemorragieNonTraitee -> Categorie.ALPHA
    s.respire == null -> null
    !s.respire -> s.respireApresLva?.let { if (it) Categorie.ALPHA else Categorie.DEPASSE }
    s.frAnormale == null -> null
    s.frAnormale -> Categorie.ALPHA
    s.poulsRadial == null -> null
    !s.poulsRadial -> Categorie.ALPHA
    s.conscient == null -> null
    s.conscient -> Categorie.BRAVO
    else -> Categorie.ALPHA
}

/** Actions de la check-list de la fiche médicale de l'avant. */
val ACTIONS = linkedMapOf(
    "M" to listOf("Garrot", "Pansement compressif / packing", "Ceinture pelvienne", "Repositionnement garrot", "Conversion garrot"),
    "A" to listOf("Libération des voies aériennes", "Coniotomie", "Intubation"),
    "R" to listOf("Pansement 3 côtés / à valve", "Exsufflation", "Thoracostomie", "Drain thoracique", "Ventilation mécanique"),
    "C" to listOf("VVP / IO", "Exacyl 2 g", "PLyo", "CGR / STOD", "Amines"),
    "H" to listOf("Prévention hypothermie", "GCS / examen neuro", "Osmothérapie"),
    "E" to listOf("Message MIST", "Brancardage"),
    "RYAN" to listOf("Réévaluation", "Protection oculaire", "Analgésie", "Antibiotiques"),
)
