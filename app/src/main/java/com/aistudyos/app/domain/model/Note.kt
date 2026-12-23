package com.aistudyos.app.domain.model

data class Note(
    val id: String,
    val materialId: String,
    val title: String,
    val summary: String,
    val keyPoints: List<String>,
    val keyConcepts: List<KeyConcept>,
    val createdAt: String
)

data class KeyConcept(
    val term: String,
    val definition: String
)
