package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VeilDao {
    // Chat Message operations
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getChatHistory(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()

    // Reality Anomaly operations
    @Query("SELECT * FROM reality_anomalies ORDER BY timestamp DESC")
    fun getAnomaliesFlow(): Flow<List<RealityAnomalyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnomaly(anomaly: RealityAnomalyEntity)

    @Query("DELETE FROM reality_anomalies")
    suspend fun clearAnomalies()

    // Dream operations
    @Query("SELECT * FROM dream_reconstructions ORDER BY timestamp DESC")
    fun getDreamsFlow(): Flow<List<DreamReconstructionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDream(dream: DreamReconstructionEntity)

    @Query("DELETE FROM dream_reconstructions")
    suspend fun clearDreams()

    // Key-Value system states
    @Query("SELECT value FROM veil_system_variables WHERE keyId = :key")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertValue(v: SystemVariableEntity)
}
