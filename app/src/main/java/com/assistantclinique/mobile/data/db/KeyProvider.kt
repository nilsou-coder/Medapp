package com.assistantclinique.mobile.data.db

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Fournit la passphrase SQLCipher, chiffrée au repos via une clé AES-256-GCM
 * générée dans l'Android Keystore (jamais exportable, jamais en clair sur disque).
 *
 * Schéma :
 *  - Une clé AES est créée dans le Keystore au premier lancement (non exportable).
 *  - Une passphrase aléatoire de 32 octets est générée une seule fois, chiffrée
 *    avec cette clé, et le blob chiffré (IV + ciphertext) est stocké dans un
 *    fichier privé de l'app (mode MODE_PRIVATE, non accessible aux autres apps).
 *  - Au démarrage suivant, on déchiffre ce blob via le Keystore pour obtenir
 *    la passphrase, sans jamais la stocker en clair.
 *
 * Limite connue : si l'app est désinstallée ou le Keystore réinitialisé (reset
 * usine, changement d'empreinte sécurité Android), la DB chiffrée devient
 * irrécupérable — comportement voulu pour des données sensibles offline.
 */
object KeyProvider {
    private const val KEYSTORE_ALIAS = "assistant_clinique_db_key_v1"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val BLOB_FILE = "db_passphrase.blob"
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH_BITS = 128

    fun getOrCreateDbPassphrase(context: Context): ByteArray {
        val secretKey = getOrCreateKeystoreKey()
        val blobFile = context.getFileStreamPath(BLOB_FILE)
        return if (blobFile.exists()) {
            decryptPassphrase(context, secretKey)
        } else {
            val passphrase = ByteArray(32).also { SecureRandom().nextBytes(it) }
            encryptAndStorePassphrase(context, secretKey, passphrase)
            passphrase
        }
    }

    private fun getOrCreateKeystoreKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey)?.let { return it }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            // Pas de setUserAuthenticationRequired : l'app doit pouvoir ouvrir la DB
            // sans déverrouillage biométrique à chaque accès (contrainte terrain/MASCAL).
            // À durcir si un besoin de double authentification émerge.
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encryptAndStorePassphrase(context: Context, key: SecretKey, passphrase: ByteArray) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(passphrase)
        context.openFileOutput(BLOB_FILE, Context.MODE_PRIVATE).use { out ->
            out.write(iv.size)
            out.write(iv)
            out.write(ciphertext)
        }
    }

    private fun decryptPassphrase(context: Context, key: SecretKey): ByteArray {
        context.openFileInput(BLOB_FILE).use { input ->
            val ivLength = input.read()
            val iv = readExactly(input, ivLength)
            val ciphertext = input.readBytes()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            return cipher.doFinal(ciphertext)
        }
    }

    // InputStream.read(ByteArray) ne garantit pas de remplir le buffer en un
    // seul appel ; InputStream.readNBytes(int) n'existe qu'à partir de l'API 33,
    // incompatible avec minSdk 26. Boucle manuelle pour rester compatible.
    private fun readExactly(input: java.io.InputStream, length: Int): ByteArray {
        val buffer = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val read = input.read(buffer, offset, length - offset)
            if (read == -1) throw java.io.EOFException("Flux de passphrase tronqué.")
            offset += read
        }
        return buffer
    }
}
