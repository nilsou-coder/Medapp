package com.assistantclinique.mobile.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.assistantclinique.mobile.data.db.entities.TimelineEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TimelineDao {
    @Query("SELECT * FROM timeline_events WHERE patientId = :patientId ORDER BY timestampEpochMs ASC")
    fun observeForPatient(patientId: String): Flow<List<TimelineEventEntity>>

    @Insert
    suspend fun insert(event: TimelineEventEntity): Long

    @Query("DELETE FROM timeline_events WHERE patientId = :patientId")
    suspend fun deleteForPatient(patientId: String)
}
