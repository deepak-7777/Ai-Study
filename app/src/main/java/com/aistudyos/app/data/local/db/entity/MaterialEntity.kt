package com.aistudyos.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "materials")
data class MaterialEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val title: String = "Untitled",
    val type: String,
    val fileUrl: String?,
    val processingStatus: String,
    val fileSize: Long?,
    val duration: Int?,
    val createdAt: String,
    val isPinned: Boolean = false
)
