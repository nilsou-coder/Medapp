package com.assistantclinique.mobile.data.db

import androidx.room.TypeConverter
import com.assistantclinique.mobile.data.db.entities.EventType
import com.assistantclinique.mobile.data.db.entities.ProtocolSource
import com.assistantclinique.mobile.data.db.entities.Sex

/**
 * Room ne sait pas persister un enum sans TypeConverter explicite — sans ce
 * fichier, la compilation KSP échoue sur chaque champ enum des entités.
 */
class Converters {
    @TypeConverter fun fromSex(value: Sex): String = value.name
    @TypeConverter fun toSex(value: String): Sex = Sex.valueOf(value)

    @TypeConverter fun fromEventType(value: EventType): String = value.name
    @TypeConverter fun toEventType(value: String): EventType = EventType.valueOf(value)

    @TypeConverter fun fromProtocolSource(value: ProtocolSource): String = value.name
    @TypeConverter fun toProtocolSource(value: String): ProtocolSource = ProtocolSource.valueOf(value)
}
