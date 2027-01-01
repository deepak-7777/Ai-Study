package com.aistudyos.app.data.remote.api

import com.aistudyos.app.data.remote.dto.request.QuizSubmitRequest
import com.aistudyos.app.data.remote.dto.response.ApiResponse
import com.aistudyos.app.data.remote.dto.response.QuizDto
import com.aistudyos.app.data.remote.dto.response.QuizResultDto
import retrofit2.Response
import retrofit2.http.*

interface QuizApiService {
    @POST("api/v1/quiz/generate")
    suspend fun generateQuiz(@Body body: Map<String, String>): Response<ApiResponse<QuizDto>>

    @POST("api/v1/quiz/submit")
    suspend fun submitQuiz(@Body request: QuizSubmitRequest): Response<ApiResponse<QuizResultDto>>
}
