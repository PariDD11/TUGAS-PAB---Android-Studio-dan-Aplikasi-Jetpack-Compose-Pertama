package com.example.shalatku.data

import android.content.Context
import androidx.room.Room

// Stage 2: one database instance for the whole app (singleton)
object DatabaseProvider {
    @Volatile
    private var INSTANCE: SalatKuDatabase? = null

    fun getDatabase(context: Context): SalatKuDatabase =
        INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                SalatKuDatabase::class.java,
                "salatku-db"
            ).build().also { INSTANCE = it }
        }
}
