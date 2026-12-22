package com.aistudyos.app.data.remote.api

import com.aistudyos.app.data.remote.dto.response.ApiResponse
import com.aistudyos.app.data.remote.dto.response.MaterialDto
import com.aistudyos.app.data.remote.dto.response.PagedResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface MaterialApiService {

    @Multipart
    @POST("api/v1/materials/upload")
    suspend fun uploadMaterial(
        @Part("subjectId") subjectId: RequestBody,
        @Part("title") title: RequestBody,
        @Part("type") type: RequestBody,
        @Part file: MultipartBody.Part
    ): Response<ApiResponse<MaterialDto>>

    @GET("api/v1/materials")
    suspend fun getMaterials(
        @Query("subjectId") subjectId: String? = null
    ): Response<ApiResponse<PagedResponse<MaterialDto>>>
    @GET("api/v1/materials/{id}")
    suspend fun getMaterial(
        @Path("id") id: String
    ): Response<ApiResponse<MaterialDto>>

    @GET("api/v1/materials/{id}/processing-status")
    suspend fun getProcessingStatus(
        @Path("id") id: String
    ): Response<ApiResponse<Map<String, String>>>

    @DELETE("api/v1/materials/{id}")
    suspend fun deleteMaterial(
        @Path("id") id: String
    ): Response<ApiResponse<Unit>>
}