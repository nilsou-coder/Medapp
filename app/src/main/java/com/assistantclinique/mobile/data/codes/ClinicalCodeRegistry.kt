package com.assistantclinique.mobile.data.codes

import com.assistantclinique.mobile.data.db.entities.EventType

/**
 * Référentiel de codes standardisés utilisés dans TimelineEventEntity.code.
 * v1 : liste interne restreinte, suffisante pour MASCAL/dégradé terrain.
 * Un mapping vers un référentiel externe (LOINC/CCAM) pourra être ajouté
 * sans changer ce contrat (CodeDef.externalCode).
 */
data class CodeDef(
    val code: String,
    val displayName: String,
    val type: EventType,
    val unit: String? = null,
    val isNumeric: Boolean = true,
    val externalCode: String? = null, // LOINC/CCAM, non rempli en v1
)

object ClinicalCodeRegistry {
    val CONSTANTES = listOf(
        CodeDef("FC", "Fréquence cardiaque", EventType.CONSTANTE, "bpm"),
        CodeDef("FR", "Fréquence respiratoire", EventType.CONSTANTE, "/min"),
        CodeDef("SPO2", "Saturation en oxygène", EventType.CONSTANTE, "%"),
        CodeDef("PAS", "Pression artérielle systolique", EventType.CONSTANTE, "mmHg"),
        CodeDef("PAD", "Pression artérielle diastolique", EventType.CONSTANTE, "mmHg"),
        CodeDef("TEMP", "Température", EventType.CONSTANTE, "°C"),
        CodeDef("GCS_OCULAIRE", "Glasgow — ouverture oculaire", EventType.CONSTANTE),
        CodeDef("GCS_VERBAL", "Glasgow — réponse verbale", EventType.CONSTANTE),
        CodeDef("GCS_MOTEUR", "Glasgow — réponse motrice", EventType.CONSTANTE),
        CodeDef("GLYCEMIE", "Glycémie capillaire", EventType.CONSTANTE, "mmol/L"),
        CodeDef("EVA", "Échelle visuelle analogique (douleur)", EventType.CONSTANTE, "/10"),
    )

    val ACTES = listOf(
        CodeDef("GARROT", "Pose de garrot", EventType.ACTE, isNumeric = false),
        CodeDef("PANSEMENT_COMPRESSIF", "Pansement compressif", EventType.ACTE, isNumeric = false),
        CodeDef("VVP", "Voie veineuse périphérique", EventType.ACTE, isNumeric = false),
        CodeDef("VIO", "Voie intra-osseuse", EventType.ACTE, isNumeric = false),
        CodeDef("INTUBATION", "Intubation oro-trachéale", EventType.ACTE, isNumeric = false),
        CodeDef("EXSUFFLATION", "Exsufflation à l'aiguille", EventType.ACTE, isNumeric = false),
        CodeDef("IMMOBILISATION", "Immobilisation", EventType.ACTE, isNumeric = false),
        CodeDef("OXYGENOTHERAPIE", "Oxygénothérapie", EventType.ACTE, unit = "L/min"),
    )

    val TRAITEMENTS = listOf(
        CodeDef("ANTALGIQUE", "Antalgique administré", EventType.TRAITEMENT, "mg", isNumeric = false),
        CodeDef("ANTIBIOTIQUE", "Antibiotique administré", EventType.TRAITEMENT, "mg", isNumeric = false),
        CodeDef("SOLUTE", "Soluté de remplissage", EventType.TRAITEMENT, "mL", isNumeric = false),
        CodeDef("ANTIEMETIQUE", "Antiémétique administré", EventType.TRAITEMENT, "mg", isNumeric = false),
    )

    val SYMPTOMES = listOf(
        CodeDef("DOULEUR", "Douleur", EventType.SYMPTOME, isNumeric = false),
        CodeDef("DYSPNEE", "Dyspnée", EventType.SYMPTOME, isNumeric = false),
        CodeDef("HEMORRAGIE", "Hémorragie", EventType.SYMPTOME, isNumeric = false),
        CodeDef("NAUSEE", "Nausée/vomissement", EventType.SYMPTOME, isNumeric = false),
        CodeDef("CONFUSION", "Confusion/agitation", EventType.SYMPTOME, isNumeric = false),
        CodeDef("DERNIER_REPAS", "Dernier repas (SAMPLE)", EventType.SYMPTOME, isNumeric = false),
    )

    val ALL: List<CodeDef> = CONSTANTES + ACTES + TRAITEMENTS + SYMPTOMES

    fun byCode(code: String): CodeDef? = ALL.firstOrNull { it.code == code }
    fun forType(type: EventType): List<CodeDef> = ALL.filter { it.type == type }
}
