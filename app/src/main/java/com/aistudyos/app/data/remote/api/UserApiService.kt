package com.aistudyos.app.data.remote.api

import com.aistudyos.app.data.remote.dto.response.ApiResponse
import com.aistudyos.app.data.remote.dto.response.UserDto
import retrofit2.Response
import retrofit2.http.*

interface UserApiService {
    @GET("api/v1/users/me")
    suspend fun getMe(): Response<ApiResponse<UserDto>>

    @PUT("api/v1/users/profile")
    suspend fun updateProfile(
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<UserDto>>
}
