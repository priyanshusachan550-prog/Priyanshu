package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [StudyMaterial::class], version = 1, exportSchema = false)
abstract class KingdomDatabase : RoomDatabase() {
    abstract fun studyMaterialDao(): StudyMaterialDao

    companion object {
        @Volatile
        private var INSTANCE: KingdomDatabase? = null

        fun getDatabase(context: Context): KingdomDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KingdomDatabase::class.java,
                    "kingdom_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
