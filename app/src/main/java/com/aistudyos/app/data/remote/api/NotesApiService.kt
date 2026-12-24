package com.aistudyos.app.data.remote.api

import com.aistudyos.app.data.remote.dto.response.ApiResponse
import com.aistudyos.app.data.remote.dto.response.NoteDto
import retrofit2.Response
import retrofit2.http.*

interface NotesApiService {
    @POST("api/v1/notes/generate")
    suspend fun generateNotes(@Body body: Map<String, String>): Response<ApiResponse<NoteDto>>

    @GET("api/v1/notes/{materialId}")
    suspend fun getNotes(@Path("materialId") materialId: String): Response<ApiResponse<NoteDto>>
}
