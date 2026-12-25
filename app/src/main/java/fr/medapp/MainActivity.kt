package fr.medapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Acte(val nom: String, val heure: Long, val uid: String = java.util.UUID.randomUUID().toString())
data class Blesse(
    val id: Int,
    val start: Start = Start(),
    val heureBlessure: String = "",
    val age: String = "",
    val mecanisme: String = "",
    val lesions: String = "",
    val symptomes: String = "",
    val actes: List<Acte> = emptyList(),
    val nom: String = "",
    val mesures: List<Mesure> = emptyList(),
    val zones: Set<String> = emptySet(),
    val penetrant: Boolean? = null,
    val uid: String = java.util.UUID.randomUUID().toString(),
)

private fun h(t: Long) = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(t))

private val CHAMPS_START = listOf(
    "Valide (marche) ?", "Hémorragie massive non traitée ?", "Respire ?",
    "Respire après libération des VA ?", "FR > 30 ou < 8 ?", "Pouls radial ?", "Conscient ?",
)
private fun Start.liste() = listOf(valide, hemorragieNonTraitee, respire, respireApresLva, frAnormale, poulsRadial, conscient)
private fun start(v: List<Boolean?>) = Start(v[0], v[1], v[2], v[3], v[4], v[5], v[6])

private fun sauver(c: Context, l: List<Blesse>) {
    val a = JSONArray()
    l.forEach { b ->
        a.put(JSONObject()
            .put("id", b.id)
            .put("start", JSONArray(b.start.liste().map { it?.toString() ?: "" }))
            .put("hb", b.heureBlessure).put("age", b.age).put("mec", b.mecanisme)
            .put("les", b.lesions).put("sym", b.symptomes)
            .put("actes", JSONArray(b.actes.map { JSONObject().put("n", it.nom).put("h", it.heure).put("u", it.uid) }))
            .put("nom", b.nom).put("uid", b.uid).put("pen", b.penetrant)
            .put("zones", JSONArray(b.zones.toList()))
            .put("mes", JSONArray(b.mesures.map { JSONObject().put("h", it.heure).put("u", it.uid)
                .put("fc", it.fc).put("pas", it.pas).put("fr", it.fr).put("spo2", it.spo2)
                .put("y", it.y).put("v", it.v).put("m", it.m) })))
    }
    c.getSharedPreferences("blesses", Context.MODE_PRIVATE).edit().putString("l", Coffre.chiffrer(a.toString())).apply()
}

private fun charger(c: Context): List<Blesse> {
    val brut = c.getSharedPreferences("blesses", Context.MODE_PRIVATE).getString("l", null) ?: return emptyList()
    // Les données de la version 0.1 étaient en clair ; elles seront chiffrées à la prochaine écriture.
    val a = JSONArray(if (brut.startsWith("[")) brut else Coffre.dechiffrer(brut))
    return List(a.length()) { i ->
        val o = a.getJSONObject(i)
        val s = o.getJSONArray("start")
        val x = o.getJSONArray("actes")
        Blesse(
            o.getInt("id"), start(List(7) { s.getString(it).toBooleanStrictOrNull() }),
            o.getString("hb"), o.getString("age"), o.getString("mec"), o.getString("les"), o.getString("sym"),
            List(x.length()) { x.getJSONObject(it).run { Acte(getString("n"), getLong("h"), optString("u")) } },
            o.optString("nom"),
            o.optJSONArray("mes").let { m -> List(m?.length() ?: 0) { j ->
                val q = m!!.getJSONObject(j)
                fun n(k: String) = if (q.has(k)) q.getInt(k) else null
                Mesure(q.getLong("h"), n("fc"), n("pas"), n("fr"), n("spo2"), n("y"), n("v"), n("m"), q.getString("u"))
            } },
            o.optJSONArray("zones").let { z -> List(z?.length() ?: 0) { z!!.getString(it) }.toSet() },
            if (o.has("pen")) o.getBoolean("pen") else null,
            o.optString("uid").ifEmpty { java.util.UUID.randomUUID().toString() },
        )
    }
}

private fun couleur(c: Categorie?) = when (c) {
    Categorie.ALPHA -> Color(0xFFB71C1C)
    Categorie.BRAVO -> Color(0xFFF9A825)
    Categorie.CHARLIE -> Color(0xFF2E7D32)
    Categorie.DEPASSE -> Color(0xFF000000)
    null -> Color(0xFF455A64)
}

/** Lignes santé (3, 4, 5). Correspondance ALPHA/BRAVO/CHARLIE -> P1/P2/P3 à valider. */
fun nineLine(l: List<Blesse>): String {
    val evac = l.filter { trier(it.start).let { c -> c != null && c != Categorie.DEPASSE } }
    fun n(c: Categorie) = evac.count { trier(it.start) == c }
    val marchent = evac.count { it.start.valide == true }
    return "3. P1=${n(Categorie.ALPHA)} P2=${n(Categorie.BRAVO)} P3=${n(Categorie.CHARLIE)}\n" +
        "4. Équipement : à préciser\n" +
        "5. S=${evac.size - marchent} W=$marchent"
}

fun mist(b: Blesse) = buildString {
    appendLine("Blessé ${b.id} - ${trier(b.start)?.libelle ?: "non trié"}")
    appendLine("M : ${b.mecanisme}")
    appendLine("I : ${b.lesions}")
    appendLine("S : ${b.symptomes}")
    b.mesures.lastOrNull()?.let { appendLine("Constantes ${h(it.heure)} : ${resume(it)}") }
    if (b.zones.isNotEmpty()) appendLine("Brûlure : ${scb(b.zones)} %")
    appendLine("T : " + b.actes.joinToString { "${it.nom} ${h(it.heure)}" })
    appendLine("A : ${b.age}")
    append("T : ${b.heureBlessure}")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) { App(this) }
            }
        }
    }
}

@Composable
fun App(c: Context) {
    var liste by remember { mutableStateOf(charger(c)) }
    var ouvert by remember { mutableStateOf<Int?>(null) }
    var effacer by remember { mutableStateOf(false) }
    fun maj(l: List<Blesse>) { liste = l; sauver(c, l) }
    val b = liste.find { it.id == ouvert }
    if (b != null) {
        BackHandler { ouvert = null }
        Fiche(b) { n -> maj(liste.map { if (it.id == n.id) n else it }) }
        return
    }
    LazyColumn(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Button({
                val id = (liste.maxOfOrNull { it.id } ?: 0) + 1
                maj(liste + Blesse(id)); ouvert = id
            }, Modifier.fillMaxWidth()) { Text("Nouveau blessé") }
        }
        // ALPHA d'abord, puis BRAVO, CHARLIE, DÉPASSÉ ; non triés en tête.
        items(liste.sortedBy { trier(it.start)?.ordinal ?: -1 }, key = { it.id }) { x ->
            val cat = trier(x.start)
            Card(Modifier.fillMaxWidth().clickable { ouvert = x.id },
                colors = CardDefaults.cardColors(containerColor = couleur(cat), contentColor = if (cat == Categorie.BRAVO) Color.Black else Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Blessé ${x.id} ${x.nom} - ${cat?.libelle ?: "à trier"}", style = MaterialTheme.typography.titleLarge)
                    x.actes.filter { it.nom == "Garrot" }.forEach { Text("Garrot posé à ${h(it.heure)}") }
                }
            }
        }
        if (liste.isNotEmpty()) {
            item { Text("9-line (lignes santé)\n" + nineLine(liste)) }
            item { TextButton({ effacer = true }) { Text("Effacer tous les blessés") } }
        }
    }
    if (effacer) AlertDialog(
        onDismissRequest = { effacer = false },
        title = { Text("Tout effacer ?") },
        text = { Text("Cette action est définitive.") },
        confirmButton = { TextButton({ maj(emptyList()); effacer = false }) { Text("Effacer") } },
        dismissButton = { TextButton({ effacer = false }) { Text("Annuler") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Fiche(b: Blesse, maj: (Blesse) -> Unit) {
    val cat = trier(b.start)
    LazyColumn(Modifier.padding(12.dp).imePadding(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Blessé ${b.id} - ${cat?.libelle ?: "à trier"}", color = if (cat == Categorie.DEPASSE) Color.White else couleur(cat), style = MaterialTheme.typography.headlineSmall) }
        item { Champ("Nom (facultatif)", b.nom) { maj(b.copy(nom = it)) } }
        item { Text("START X-ABC", style = MaterialTheme.typography.titleMedium) }
        val v = b.start.liste()
        CHAMPS_START.forEachIndexed { i, q ->
            // Une question n'apparaît que si l'arbre en a besoin.
            val precedentes = start(v.mapIndexed { j, r -> if (j < i) r else null })
            val inutile = trier(precedentes) != null || (i == 3 && v[2] != false) || (i > 3 && v[2] != true)
            if (!inutile) item {
                Column {
                    Text(q)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(true to "Oui", false to "Non").forEach { (r, t) ->
                            FilterChip(v[i] == r, {
                                // Changer une réponse efface les suivantes.
                                maj(b.copy(start = start(v.mapIndexed { j, a -> if (j < i) a else if (j == i) r else null })))
                            }, { Text(t) })
                        }
                    }
                }
            }
        }
        ACTIONS.forEach { (lettre, actes) ->
            item {
                Column {
                    Text(lettre, style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        actes.forEach { a ->
                            val fait = b.actes.lastOrNull { it.nom == a }
                            FilterChip(fait != null, { maj(b.copy(actes = b.actes + Acte(a, System.currentTimeMillis()))) },
                                { Text(if (fait == null) a else "$a ${h(fait.heure)}") })
                        }
                    }
                }
            }
        }
        if (b.actes.isNotEmpty()) item {
            TextButton({ maj(b.copy(actes = b.actes.dropLast(1))) }) { Text("Annuler : ${b.actes.last().nom}") }
        }
        item { Constantes(b, maj) }
        item {
            Column {
                Champ("Heure de la blessure", b.heureBlessure) { maj(b.copy(heureBlessure = it)) }
                Champ("Âge", b.age) { maj(b.copy(age = it)) }
                Champ("Mécanisme", b.mecanisme) { maj(b.copy(mecanisme = it)) }
                Champ("Lésions", b.lesions) { maj(b.copy(lesions = it)) }
                Champ("Symptômes (MARCH)", b.symptomes) { maj(b.copy(symptomes = it)) }
            }
        }
        item { Text("MIST\n" + mist(b)) }
    }
}

@Composable
private fun Champ(titre: String, valeur: String, change: (String) -> Unit) =
    OutlinedTextField(valeur, change, Modifier.fillMaxWidth(), label = { Text(titre) })

private fun resume(m: Mesure) = listOfNotNull(
    m.fc?.let { "FC $it" }, m.pas?.let { "PAS $it" }, m.fr?.let { "FR $it" }, m.spo2?.let { "SpO2 $it" },
    m.gcs?.let { "GCS $it" }, m.indiceChoc?.let { "IC %.1f".format(it) },
).joinToString(", ")

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Constantes(b: Blesse, maj: (Blesse) -> Unit) {
    var saisie by remember(b.id) { mutableStateOf(List(4) { "" }) }
    var g by remember(b.id) { mutableStateOf(listOf<Int?>(null, null, null)) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Constantes", style = MaterialTheme.typography.titleMedium)
        listOf("FC", "PAS", "FR", "SpO2").forEachIndexed { i, t ->
            OutlinedTextField(saisie[i], { n -> saisie = saisie.mapIndexed { j, a -> if (i == j) n.filter(Char::isDigit).take(3) else a } },
                Modifier.fillMaxWidth(), label = { Text(t) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
        listOf("Yeux" to 4, "Verbale" to 5, "Motrice" to 6).forEachIndexed { i, (t, max) ->
            Text("Glasgow - $t")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..max).forEach { n -> FilterChip(g[i] == n, { g = g.mapIndexed { j, a -> if (i == j) n else a } }, { Text("$n") }) }
            }
        }
        Button({
            val n = saisie.map { it.toIntOrNull() }
            maj(b.copy(mesures = b.mesures + Mesure(System.currentTimeMillis(), n[0], n[1], n[2], n[3], g[0], g[1], g[2])))
            saisie = List(4) { "" }; g = listOf(null, null, null)
        }, Modifier.fillMaxWidth(), enabled = saisie.any { it.isNotEmpty() } || g.all { it != null }) { Text("Enregistrer les constantes") }
        b.mesures.asReversed().forEach { Text("${h(it.heure)}  ${resume(it)}") }
        if (b.mesures.isNotEmpty()) TextButton({ maj(b.copy(mesures = b.mesures.dropLast(1))) }) { Text("Annuler la dernière mesure") }

        Text("Traumatisme pénétrant ?")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(true to "Oui", false to "Non").forEach { (r, t) -> FilterChip(b.penetrant == r, { maj(b.copy(penetrant = r)) }, { Text(t) }) }
        }
        val der = b.mesures.lastOrNull()
        val score = mgap(der?.gcs, der?.pas, b.age.trim().toIntOrNull(), b.penetrant)
        Text("MGAP : " + (score?.let { "$it - risque " + if (it >= 23) "faible" else if (it >= 18) "intermédiaire" else "élevé" }
            ?: "il faut Glasgow, PAS, âge et type de traumatisme"))

        Text("Surface brûlée (adulte) : ${scb(b.zones)} %")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ZONES.keys.forEach { z -> FilterChip(z in b.zones, { maj(b.copy(zones = if (z in b.zones) b.zones - z else b.zones + z)) }, { Text(z) }) }
        }
    }
}
