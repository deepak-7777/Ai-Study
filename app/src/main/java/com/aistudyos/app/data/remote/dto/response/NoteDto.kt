package com.aistudyos.app.data.remote.dto.response
import com.google.gson.annotations.SerializedName

data class NoteDto(
    @SerializedName("id")          val id: String,
    @SerializedName("materialId")  val materialId: String,
    @SerializedName("title")       val title: String,
    @SerializedName("summary")     val summary: String,
    @SerializedName("keyPoints")   val keyPoints: List<String>,
    @SerializedName("keyConcepts") val keyConcepts: List<KeyConceptDto>,
    @SerializedName("createdAt")   val createdAt: String
)

data class KeyConceptDto(
    @SerializedName("term")       val term: String,
    @SerializedName("definition") val definition: String
)
