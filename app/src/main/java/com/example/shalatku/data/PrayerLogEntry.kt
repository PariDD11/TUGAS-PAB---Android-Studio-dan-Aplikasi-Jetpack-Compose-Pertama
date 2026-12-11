package com.example.shalatku.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Stage 2: one row per prayer per day in the prayer_log table.
// The unique index on (prayerName, date) makes OnConflictStrategy.REPLACE overwrite
// the existing row for that prayer today. Without it, every toggle would insert a
// new row, and an "undone" prayer would still have an old isDone = true row.
@Entity(
    tableName = "prayer_log",
    indices = [Index(value = ["prayerName", "date"], unique = true)]
)
data class PrayerLogEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val prayerName: String,
    val date: String, // ISO yyyy-MM-dd
    val isDone: Boolean
)
