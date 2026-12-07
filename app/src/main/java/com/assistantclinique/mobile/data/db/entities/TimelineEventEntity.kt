package com.assistantclinique.mobile.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "timeline_events",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("patientId"), Index("timestampEpochMs")],
)
data class TimelineEventEntity(
    @PrimaryKey(autoGenerate = true) val eventId: Long = 0,
    val patientId: String,
    val timestampEpochMs: Long,
    val type: EventType,
    val code: String,     // code standardisé (ex: LOINC/CCAM/interne) — référentiel à brancher en v2
    val value: String?,   // valeur brute (texte ou nombre sérialisé)
    val unit: String?,
    val enteredViaVoice: Boolean = false,
)

enum class EventType { CONSTANTE, ACTE, TRAITEMENT, SYMPTOME }
