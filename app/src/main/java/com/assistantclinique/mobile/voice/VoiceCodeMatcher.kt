package com.assistantclinique.mobile.voice

import com.assistantclinique.mobile.data.codes.ClinicalCodeRegistry
import com.assistantclinique.mobile.data.codes.CodeDef
import java.text.Normalizer

/**
 * Routage par mots-clés (local, sans réseau ni ML) du texte confirmé d'une
 * dictée vers un code du référentiel clinique. Volontairement simple et
 * explicable : une liste de synonymes par code, pas un modèle de langage.
 * Si rien ne correspond, l'appelant garde le comportement par défaut
 * (symptôme texte libre, code DICTEE).
 */
object VoiceCodeMatcher {

    data class MatchResult(val code: CodeDef, val extractedNumericValue: String?)

    // Synonymes volontairement larges (variantes orales courantes) ; une liste
    // qui grossit avec l'usage réel plutôt qu'un essai d'exhaustivité initiale.
    private val SYNONYMS: Map<String, List<String>> = mapOf(
        "FC" to listOf("frequence cardiaque", "pouls", "frequence du pouls", "battements"),
        "FR" to listOf("frequence respiratoire", "respire", "respiration par minute"),
        "SPO2" to listOf("saturation", "spo2", "sat o2", "oxymetrie"),
        "PAS" to listOf("tension", "pression arterielle", "systolique"),
        "PAD" to listOf("diastolique"),
        "TEMP" to listOf("temperature", "fievre", "degres"),
        "GLYCEMIE" to listOf("glycemie", "sucre dans le sang", "dextro"),
        "EVA" to listOf("echelle de douleur", "eva", "douleur sur dix"),
        "GARROT" to listOf("garrot"),
        "PANSEMENT_COMPRESSIF" to listOf("pansement compressif"),
        "VVP" to listOf("voie veineuse", "perfusion posee", "vvp"),
        "VIO" to listOf("voie intra-osseuse", "intraosseuse"),
        "INTUBATION" to listOf("intubation", "intube"),
        "EXSUFFLATION" to listOf("exsufflation"),
        "IMMOBILISATION" to listOf("immobilisation", "attelle"),
        "OXYGENOTHERAPIE" to listOf("oxygene", "masque a oxygene", "lunettes a oxygene"),
        "ANTALGIQUE" to listOf("antalgique", "morphine", "contre la douleur"),
        "ANTIBIOTIQUE" to listOf("antibiotique"),
        "SOLUTE" to listOf("solute", "remplissage", "perfusion de"),
        "ANTIEMETIQUE" to listOf("antiemetique", "contre les vomissements"),
        "DOULEUR" to listOf("a mal", "douleur", "souffre"),
        "DYSPNEE" to listOf("dyspnee", "essouffle", "difficulte a respirer", "manque d'air"),
        "HEMORRAGIE" to listOf("hemorragie", "saigne", "saignement"),
        "NAUSEE" to listOf("nausee", "vomi", "vomissement"),
        "CONFUSION" to listOf("confus", "agite", "desoriente"),
        "DERNIER_REPAS" to listOf("dernier repas", "mange", "a mange"),
    )

    private val NUMBER_REGEX = Regex("""\d+(?:[.,]\d+)?""")

    fun match(recognizedText: String): MatchResult? {
        val normalized = normalize(recognizedText)
        for ((code, synonyms) in SYNONYMS) {
            if (synonyms.any { normalized.contains(normalize(it)) }) {
                val codeDef = ClinicalCodeRegistry.byCode(code) ?: continue
                val numeric = if (codeDef.isNumeric) {
                    NUMBER_REGEX.find(normalized)?.value?.replace(',', '.')
                } else null
                return MatchResult(codeDef, numeric)
            }
        }
        return null
    }

    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{Mn}+"), "") // retire les accents
    }
}
