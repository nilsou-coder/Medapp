package fr.medapp

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlarmManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.Settings
import android.speech.RecognizerIntent
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import org.json.JSONObject

/** L'interface est dans assets/ ; cette classe ne fournit que stockage chiffré, impression, dictée et copie. */
class MainActivity : Activity() {
    lateinit var web: WebView
        private set
    private var impression: WebView? = null
    private var champ = ""
    private var aEcrire = ""
    private var mdp = ""

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(etat: Bundle?) {
        super.onCreate(etat)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        web = WebView(this)
        web.setBackgroundColor(0xFF0F1215.toInt())
        web.settings.javaScriptEnabled = true
        web.settings.textZoom = 100
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.webViewClient = object : WebViewClient() {
            // Seule la page locale s'affiche ici ; les liens s'ouvrent dans le navigateur.
            override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest): Boolean {
                if (r.url.scheme == "https") try { startActivity(Intent(Intent.ACTION_VIEW, r.url)) } catch (e: Exception) { dire("Aucun navigateur") }
                return true
            }
        }
        web.addJavascriptInterface(Pont(), "Natif")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    private fun dire(t: String) = Toast.makeText(this, t, Toast.LENGTH_LONG).show()

    @Deprecated("Suffisant pour une activité unique")
    override fun onBackPressed() {
        web.evaluateJavascript("retour()") { if (it != "true") moveTaskToBack(true) }
    }

    @Deprecated("Suffisant pour une activité unique")
    override fun onActivityResult(code: Int, resultat: Int, d: Intent?) {
        super.onActivityResult(code, resultat, d)
        val uri = d?.data
        if (code == 2 || code == 3) {
            if (resultat == RESULT_OK && uri != null) Thread { fichier(code, uri) }.start()
            return
        }
        val t = d?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: return
        web.evaluateJavascript("dictee(${JSONObject.quote(champ)},${JSONObject.quote(t)})", null)
    }

    private fun fichier(code: Int, uri: Uri) {
        val message = try {
            if (code == 2) {
                contentResolver.openOutputStream(uri, "wt")!!.use { it.write(Archive.chiffrer(aEcrire, mdp).toByteArray()) }
                "Sauvegarde enregistrée"
            } else {
                val clair = Archive.dechiffrer(contentResolver.openInputStream(uri)!!.use { String(it.readBytes()) }, mdp)
                runOnUiThread { web.evaluateJavascript("importer(${JSONObject.quote(clair)})", null) }
                null
            }
        } catch (e: Exception) { if (code == 2) "Échec de la sauvegarde" else "Mot de passe faux ou fichier illisible" }
        aEcrire = ""
        mdp = ""
        if (message != null) runOnUiThread { dire(message) }
    }

    private fun choisir(i: Intent, code: Int) = try { @Suppress("DEPRECATION") startActivityForResult(i, code) } catch (e: Exception) { dire("Aucun gestionnaire de fichiers") }

    inner class Pont {
        @JavascriptInterface
        fun rappels(json: String) = Rappel.programmer(this@MainActivity, json)

        /** Autorise les notifications, puis les alarmes à l'heure exacte. */
        @JavascriptInterface
        fun autoriser() = runOnUiThread {
            if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 0)
            if (Build.VERSION.SDK_INT >= 31 && !getSystemService(AlarmManager::class.java).canScheduleExactAlarms())
                try { startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName"))) } catch (e: Exception) { }
        }

        @JavascriptInterface
        fun exporter(t: String, motDePasse: String) = runOnUiThread {
            aEcrire = t
            mdp = motDePasse
            val nom = "medapp-" + java.text.SimpleDateFormat("yyyyMMdd-HHmm", java.util.Locale.FRANCE).format(java.util.Date()) + ".medapp"
            choisir(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/octet-stream").putExtra(Intent.EXTRA_TITLE, nom), 2)
        }

        @JavascriptInterface
        fun importer(motDePasse: String) = runOnUiThread {
            mdp = motDePasse
            choisir(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), 3)
        }

        private val prefs = getSharedPreferences("medapp", Context.MODE_PRIVATE)

        @JavascriptInterface
        fun charger(): String {
            val t = prefs.getString("etat", null) ?: return ""
            return try { Coffre.dechiffrer(t) } catch (e: Exception) {
                // On garde une copie illisible plutôt que de l'écraser au prochain enregistrement.
                prefs.edit().putString("etat_illisible", t).commit()
                runOnUiThread { dire("Données précédentes illisibles") }
                ""
            }
        }

        @JavascriptInterface
        fun sauver(t: String): Boolean = try { prefs.edit().putString("etat", Coffre.chiffrer(t)).commit() } catch (e: Exception) { false }

        @JavascriptInterface
        fun copier(t: String) = runOnUiThread {
            (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("Medapp", t))
            dire("Copié")
        }

        @JavascriptInterface
        fun dicter(id: String) = runOnUiThread {
            champ = id
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fr-FR")
                .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            try { @Suppress("DEPRECATION") startActivityForResult(i, 1) } catch (e: Exception) { dire("Dictée indisponible sur ce téléphone") }
        }

        @JavascriptInterface
        fun imprimer(html: String, titre: String) = runOnUiThread {
            val w = WebView(this@MainActivity)
            impression = w
            w.webViewClient = object : WebViewClient() {
                override fun onPageFinished(v: WebView, url: String?) {
                    (getSystemService(PRINT_SERVICE) as PrintManager).print(titre, v.createPrintDocumentAdapter(titre), PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
                }
            }
            val css = "body{font:12pt sans-serif}h1{font-size:17pt}h2{font-size:13pt}pre{white-space:pre-wrap;font:inherit}table{border-collapse:collapse;width:100%}td{border:1px solid #999;padding:4px;vertical-align:top}"
            w.loadDataWithBaseURL(null, "<html><head><meta charset='utf-8'><style>$css</style></head><body>$html</body></html>", "text/html", "utf-8", null)
        }
    }
}
