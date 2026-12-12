package com.aistudyos.app.domain.repository

import android.net.Uri
import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.domain.model.Material
import kotlinx.coroutines.flow.Flow

interface MaterialRepository {
    fun observeMaterials(subjectId: String): Flow<List<Material>>
    suspend fun fetchMaterials(subjectId: String): Result<List<Material>>
    suspend fun uploadMaterial(subjectId: String, title: String, type: String, fileUri: Uri): Result<Material>
    suspend fun getMaterial(id: String): Result<Material>
    suspend fun getProcessingStatus(id: String): Result<String>
    suspend fun deleteMaterial(id: String): Result<Unit>

    suspend fun renameMaterial(
        id: String,
        title: String
    ): Result<Unit>

    suspend fun pinMaterial(
        id: String,
        pinned: Boolean
    ): Result<Unit>
}
