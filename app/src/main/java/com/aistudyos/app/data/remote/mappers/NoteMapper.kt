package com.aistudyos.app.data.remote.mappers

import com.aistudyos.app.data.remote.dto.response.KeyConceptDto
import com.aistudyos.app.data.remote.dto.response.NoteDto
import com.aistudyos.app.domain.model.KeyConcept
import com.aistudyos.app.domain.model.Note

fun NoteDto.toDomain() = Note(
    id = id, materialId = materialId, title = title,
    summary = summary, keyPoints = keyPoints,
    keyConcepts = keyConcepts.map { it.toDomain() },
    createdAt = createdAt
)

fun KeyConceptDto.toDomain() = KeyConcept(term = term, definition = definition)
