package fr.medapp

import org.junit.Assert.assertEquals
import org.junit.Test

class TriageTest {
    private val couche = Start(valide = false, hemorragieNonTraitee = false)
    private val ventile = couche.copy(respire = true, frAnormale = false)

    @Test fun arbre() {
        assertEquals(null, trier(Start()))
        assertEquals(Categorie.CHARLIE, trier(Start(valide = true)))
        assertEquals(Categorie.ALPHA, trier(Start(valide = false, hemorragieNonTraitee = true)))
        assertEquals(Categorie.DEPASSE, trier(couche.copy(respire = false, respireApresLva = false)))
        assertEquals(Categorie.ALPHA, trier(couche.copy(respire = false, respireApresLva = true)))
        assertEquals(Categorie.ALPHA, trier(couche.copy(respire = true, frAnormale = true)))
        assertEquals(Categorie.ALPHA, trier(ventile.copy(poulsRadial = false)))
        assertEquals(Categorie.ALPHA, trier(ventile.copy(poulsRadial = true, conscient = false)))
        assertEquals(Categorie.BRAVO, trier(ventile.copy(poulsRadial = true, conscient = true)))
    }
}
