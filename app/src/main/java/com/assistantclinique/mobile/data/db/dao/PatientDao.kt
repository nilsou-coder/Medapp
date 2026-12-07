package com.assistantclinique.mobile.data.db.dao

import androidx.room.*
import com.assistantclinique.mobile.data.db.entities.PatientEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {
    @Query("SELECT * FROM patients ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE id = :id")
    suspend fun getById(id: String): PatientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(patient: PatientEntity)

    @Delete
    suspend fun delete(patient: PatientEntity)

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun count(): Int

    // Purge TTL : ne touche jamais une fiche verrouillée (lockedUntilEpochMs futur ou null = non verrouillé... voir repository pour la logique de verrouillage)
    @Query("DELETE FROM patients WHERE ttlEpochMs < :nowEpochMs AND (lockedUntilEpochMs IS NULL OR lockedUntilEpochMs < :nowEpochMs)")
    suspend fun purgeExpired(nowEpochMs: Long): Int
}
