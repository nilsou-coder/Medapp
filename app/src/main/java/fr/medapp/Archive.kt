package fr.medapp

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Sauvegarde transportable : AES-256-GCM, clé dérivée du mot de passe (PBKDF2, 310 000 tours). */
object Archive {
    private const val ENTETE = "MEDAPP1:"

    private fun cle(mdp: String, sel: ByteArray) = SecretKeySpec(
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(PBEKeySpec(mdp.toCharArray(), sel, 310_000, 256)).encoded, "AES")

    fun chiffrer(clair: String, mdp: String): String {
        val a = ByteArray(28).also { SecureRandom().nextBytes(it) } // 16 de sel + 12 de nonce
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, cle(mdp, a.copyOf(16)), GCMParameterSpec(128, a, 16, 12))
        return ENTETE + Base64.getEncoder().encodeToString(a + c.doFinal(clair.toByteArray()))
    }

    fun dechiffrer(texte: String, mdp: String): String {
        require(texte.startsWith(ENTETE))
        val o = Base64.getDecoder().decode(texte.removePrefix(ENTETE).trim())
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, cle(mdp, o.copyOf(16)), GCMParameterSpec(128, o, 16, 12))
        return String(c.doFinal(o, 28, o.size - 28))
    }
}
