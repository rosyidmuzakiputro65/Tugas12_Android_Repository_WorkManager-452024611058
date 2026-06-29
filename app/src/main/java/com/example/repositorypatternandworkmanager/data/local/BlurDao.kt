package com.example.repositorypatternandworkmanager.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlurDao {
    // Placeholder for demonstrating Repository Pattern
    @Query("SELECT * FROM blur_logs")
    fun getAllLogs(): Flow<List<BlurLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: BlurLog)
}

@Entity(tableName = "blur_logs")
data class BlurLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val action: String
)
