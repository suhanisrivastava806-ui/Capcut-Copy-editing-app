package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val updatedAtMs: Long,
    val durationMs: Long,
    val aspectLabel: String,
    val thumbnailUri: String?,
    val payloadJson: String
)
