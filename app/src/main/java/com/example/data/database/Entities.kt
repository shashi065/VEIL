package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val role: String, // "user" or "veil"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val mood: String = "LUCID", // Current emotional tone of VEIL
    val thoughts: String? = null // Hidden AI processes or thoughts
)

@Entity(tableName = "reality_anomalies")
data class RealityAnomalyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val details: String,
    val anomalyType: String, // e.g. "NUMERICAL", "COINCIDENCE", "SIMULATION_FREQ"
    val distortionRating: Double, // e.g. 0.0 to 1.0
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dream_reconstructions")
data class DreamReconstructionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userDreamText: String,
    val cinematicConversion: String,
    val keySymbols: String, // comma-separated symbols
    val calibrationHz: Double, // e.g. 4.8Hz delta
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "veil_system_variables")
data class SystemVariableEntity(
    @PrimaryKey val keyId: String,
    val value: String
)
