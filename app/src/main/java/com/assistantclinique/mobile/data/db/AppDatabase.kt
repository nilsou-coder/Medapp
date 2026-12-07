package com.assistantclinique.mobile.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.assistantclinique.mobile.data.db.dao.DrugDao
import com.assistantclinique.mobile.data.db.dao.PatientDao
import com.assistantclinique.mobile.data.db.dao.ProtocolDao
import com.assistantclinique.mobile.data.db.dao.TimelineDao
import com.assistantclinique.mobile.data.db.entities.DrugEntity
import com.assistantclinique.mobile.data.db.entities.PatientEntity
import com.assistantclinique.mobile.data.db.entities.ProtocolEntity
import com.assistantclinique.mobile.data.db.entities.TimelineEventEntity
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [
        PatientEntity::class,
        TimelineEventEntity::class,
        ProtocolEntity::class,
        DrugEntity::class,
    ],
    version = 1,
    exportSchema = false, // v1 : pas encore de migration à tracer ; voir build.gradle.kts/Migrations.kt
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun timelineDao(): TimelineDao
    abstract fun protocolDao(): ProtocolDao
    abstract fun drugDao(): DrugDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): AppDatabase {
            val passphrase = KeyProvider.getOrCreateDbPassphrase(context)
            val factory = SupportFactory(passphrase)
            return Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "assistant_clinique.db")
                .openHelperFactory(factory)
                .addMigrations(*Migrations.ALL) // vide en v1 ; voir Migrations.kt pour la marche à suivre
                .fallbackToDestructiveMigration() // filet de sécurité si une version arrive sans migration déclarée
                .build()
        }
    }
}

// KeyProvider : voir data/db/KeyProvider.kt (clé Android Keystore réelle).
