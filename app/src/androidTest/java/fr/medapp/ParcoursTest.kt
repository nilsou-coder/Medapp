package fr.medapp

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class ParcoursTest {
    private fun js(s: ActivityScenario<MainActivity>, code: String): String {
        val fini = CountDownLatch(1)
        var r = ""
        s.onActivity { a -> a.web.evaluateJavascript(code) { r = it ?: ""; fini.countDown() } }
        assertTrue("pas de réponse : $code", fini.await(20, TimeUnit.SECONDS))
        return r
    }

    private fun attendre(s: ActivityScenario<MainActivity>) {
        repeat(60) { if (js(s, "typeof S==='object'&&document.querySelectorAll('nav button').length>0") == "true") return; Thread.sleep(500) }
        throw AssertionError("interface non affichée")
    }

    @Test fun saisirChiffrerRetrouver() {
        val prefs = InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("medapp", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        ActivityScenario.launch(MainActivity::class.java).use { s ->
            attendre(s)
            js(s, "A.neuf();S.L[0].nom='NOMSECRET';A.q(0,false);A.q(1,true);A.garrot('jambe D');S.rap=true;rendre();save();veille()")
            assertEquals("\"ALPHA\"", js(s, "eff(S.L[0])"))
        }
        val stocke = prefs.getString("etat", "")!!
        assertTrue(stocke.length > 50)
        assertFalse(stocke.contains("NOMSECRET"))
        ActivityScenario.launch(MainActivity::class.java).use { s ->
            attendre(s)
            assertEquals("\"NOMSECRET\"", js(s, "S.L[0].nom"))
            assertEquals("\"jambe D\"", js(s, "S.L[0].actes[0].site"))
            val archive = Archive.chiffrer("{\"L\":[{\"id\":1,\"uid\":\"zz\",\"nom\":\"IMPORT\",\"s\":[true]}]}", "motdepasse")
            js(s, "importer(${org.json.JSONObject.quote(Archive.dechiffrer(archive, "motdepasse"))})")
            assertEquals("2", js(s, "S.L.length"))
            assertEquals("\"\"", js(s, "erreur"))
        }
    }
}
