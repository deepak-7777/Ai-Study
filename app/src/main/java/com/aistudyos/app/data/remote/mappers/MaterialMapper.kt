package com.aistudyos.app.data.remote.mappers

import com.aistudyos.app.core.common.enums.MaterialType
import com.aistudyos.app.core.common.enums.ProcessingStatus
import com.aistudyos.app.data.local.db.entity.MaterialEntity
import com.aistudyos.app.data.remote.dto.response.MaterialDto
import com.aistudyos.app.domain.model.Material

fun MaterialDto.toDomain() = Material(
    id = id,
    subjectId = subjectId,
    title = title ?: "Untitled",   // ✅ safety
    type = MaterialType.from(type),
    fileUrl = fileUrl,
    processingStatus = ProcessingStatus.from(processingStatus),
    fileSize = fileSize,
    duration = duration,
    createdAt = createdAt,
    isPinned = isPinned
)

fun MaterialDto.toEntity() = MaterialEntity(
    id = id,
    subjectId = subjectId,
    title = title ?: "Untitled",   // ✅ FIX + safety
    type = type,
    fileUrl = fileUrl,
    processingStatus = processingStatus,
    fileSize = fileSize,
    duration = duration,
    createdAt = createdAt,
    isPinned = isPinned
)

fun MaterialEntity.toDomain() = Material(
    id = id,
    subjectId = subjectId,
    title = title,
    type = MaterialType.from(type),
    fileUrl = fileUrl,
    processingStatus = ProcessingStatus.from(processingStatus),
    fileSize = fileSize,
    duration = duration,
    createdAt = createdAt,
    isPinned = isPinned
)
