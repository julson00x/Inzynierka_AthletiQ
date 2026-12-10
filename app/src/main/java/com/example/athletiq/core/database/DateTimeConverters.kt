package com.example.athletiq.core.database

import androidx.room.TypeConverter
import com.example.athletiq.feature.profile.domain.model.PlayerLevel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class DateTimeConverters {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.format(dateFormatter)

    @TypeConverter
    fun toLocalDate(dateString: String?): LocalDate? = 
        dateString?.let { LocalDate.parse(it, dateFormatter) }

    @TypeConverter
    fun fromLocalDateTime(dateTime: LocalDateTime?): String? = 
        dateTime?.format(dateTimeFormatter)

    @TypeConverter
    fun toLocalDateTime(dateTimeString: String?): LocalDateTime? = 
        dateTimeString?.let { LocalDateTime.parse(it, dateTimeFormatter) }

    @TypeConverter
    fun fromStringSet(set: Set<String>?): String? = set?.joinToString(",")

    @TypeConverter
    fun toStringSet(data: String?): Set<String> = 
        if (data.isNullOrBlank()) emptySet() else data.split(",").toSet()

    @TypeConverter
    fun fromPlayerLevel(level: PlayerLevel?): String? = level?.name

    @TypeConverter
    fun toPlayerLevel(name: String?): PlayerLevel? = name?.let {
        try { PlayerLevel.valueOf(it) } catch (e: Exception) { PlayerLevel.AMATEUR }
    }
}