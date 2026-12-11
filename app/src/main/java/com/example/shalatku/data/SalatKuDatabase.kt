package com.example.shalatku.data

import androidx.room.Database
import androidx.room.RoomDatabase

// Stage 2: the Room database
@Database(entities = [PrayerLogEntry::class], version = 1, exportSchema = false)
abstract class SalatKuDatabase : RoomDatabase() {
    abstract fun prayerLogDao(): PrayerLogDao
}
