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

data class Acte(val nom: String, val heure: Long)
data class Blesse(
    val id: Int,
    val start: Start = Start(),
    val heureBlessure: String = "",
    val age: String = "",
    val mecanisme: String = "",
    val lesions: String = "",
    val symptomes: String = "",
    val actes: List<Acte> = emptyList(),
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
            .put("actes", JSONArray(b.actes.map { JSONObject().put("n", it.nom).put("h", it.heure) })))
    }
    c.getSharedPreferences("blesses", Context.MODE_PRIVATE).edit().putString("l", a.toString()).apply()
}

private fun charger(c: Context): List<Blesse> {
    val a = JSONArray(c.getSharedPreferences("blesses", Context.MODE_PRIVATE).getString("l", "[]"))
    return List(a.length()) { i ->
        val o = a.getJSONObject(i)
        val s = o.getJSONArray("start")
        val x = o.getJSONArray("actes")
        Blesse(
            o.getInt("id"), start(List(7) { s.getString(it).toBooleanStrictOrNull() }),
            o.getString("hb"), o.getString("age"), o.getString("mec"), o.getString("les"), o.getString("sym"),
            List(x.length()) { Acte(x.getJSONObject(it).getString("n"), x.getJSONObject(it).getLong("h")) },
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
                    Text("Blessé ${x.id} - ${cat?.libelle ?: "à trier"}", style = MaterialTheme.typography.titleLarge)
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
