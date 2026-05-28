package com.example.data.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    private var instance: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return instance ?: synchronized(this) {
            val db = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "veil_core_organism.db"
            )
            .fallbackToDestructiveMigration()
            .build()
            instance = db
            db
        }
    }
}
