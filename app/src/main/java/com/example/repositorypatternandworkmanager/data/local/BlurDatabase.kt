package com.example.repositorypatternandworkmanager.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BlurLog::class], version = 1, exportSchema = false)
abstract class BlurDatabase : RoomDatabase() {
    abstract fun blurDao(): BlurDao

    companion object {
        @Volatile
        private var Instance: BlurDatabase? = null

        fun getDatabase(context: Context): BlurDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, BlurDatabase::class.java, "blur_database")
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
