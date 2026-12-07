package com.assistantclinique.mobile.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migrations Room, dans l'ordre. Vide en v1 (pas de version antérieure à
 * migrer). Dès la première évolution de schéma après une mise en service
 * réelle, ajouter une Migration ici et la référencer dans ALL, PLUTÔT que de
 * s'appuyer sur `fallbackToDestructiveMigration()` qui efface les données.
 *
 * Exemple pour une v1 → v2 qui ajouterait une colonne :
 *
 * val MIGRATION_1_2 = object : Migration(1, 2) {
 *     override fun migrate(db: SupportSQLiteDatabase) {
 *         db.execSQL("ALTER TABLE patients ADD COLUMN exempleColonne TEXT")
 *     }
 * }
 *
 * Un test de migration (androidTest, avec androidx.room:room-testing déjà
 * ajouté dans build.gradle.kts) vérifie qu'une base créée en v1 et migrée en
 * v2 lit/écrit correctement — à écrire dès la première vraie migration.
 */
object Migrations {
    val ALL: Array<Migration> = emptyArray()
}
