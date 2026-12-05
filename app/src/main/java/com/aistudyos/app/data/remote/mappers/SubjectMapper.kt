package com.aistudyos.app.data.remote.mappers

import com.aistudyos.app.data.local.db.entity.SubjectEntity
import com.aistudyos.app.data.remote.dto.response.SubjectDto
import com.aistudyos.app.domain.model.Subject

// DTO → DOMAIN
fun SubjectDto.toDomain() = Subject(
    id = id,
    name = name,
    description = description,
    color = color,
    materialCount = 0,
    createdAt = createdAt,
    isPinned = isPinned
)

// DTO → ENTITY (⚠️ userId required now)
fun SubjectDto.toEntity(userId: String) = SubjectEntity(
    id = id,
    userId = userId, // ✅ FIX
    name = name,
    description = description,
    color = color,
    materialCount = 0,
    createdAt = createdAt,
    isPinned = isPinned
)

// ENTITY → DOMAIN
fun SubjectEntity.toDomain() = Subject(
    id = id,
    name = name,
    description = description,
    color = color,
    materialCount = materialCount,
    createdAt = createdAt,
    isPinned = isPinned
)