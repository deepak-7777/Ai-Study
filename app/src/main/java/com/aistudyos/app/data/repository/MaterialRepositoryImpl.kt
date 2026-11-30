package com.aistudyos.app.data.repository

import android.content.Context
import android.net.Uri
import com.aistudyos.app.core.common.models.AppException
import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.core.common.utils.toAppException
import com.aistudyos.app.data.local.db.dao.MaterialDao
import com.aistudyos.app.data.remote.api.MaterialApiService
import com.aistudyos.app.data.remote.mappers.toDomain
import com.aistudyos.app.data.remote.mappers.toEntity
import com.aistudyos.app.domain.model.Material
import com.aistudyos.app.domain.repository.MaterialRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

class MaterialRepositoryImpl @Inject constructor(
    private val api: MaterialApiService,
    private val dao: MaterialDao,
    @ApplicationContext private val context: Context
) : MaterialRepository {

    override fun observeMaterials(subjectId: String): Flow<List<Material>> =
        dao.observeBySubject(subjectId).map { list -> list.map { it.toDomain() } }

    override suspend fun fetchMaterials(subjectId: String): Result<List<Material>> = safeCall {
        val response = api.getMaterials(subjectId)
        if (response.isSuccessful && response.body()?.success == true) {
            val list = response.body()!!.data?.content.orEmpty()
            dao.upsertAll(
                list.map { it.toEntity() }
            )
            Result.Success(list.map { it.toDomain() })
        } else {
            Result.Error(
                AppException.HttpException(
                    response.code(),
                    "Failed to fetch materials"
                )
            )
        }
    }

    override suspend fun uploadMaterial(
        subjectId: String,
        title: String,
        type: String,
        fileUri: Uri
    ): Result<Material> = safeCall {
        val file = uriToFile(fileUri)
            ?: return@safeCall Result.Error(AppException.FileException())
        val mimeType = context.contentResolver.getType(fileUri)
            ?: "application/octet-stream"
        val filePart = MultipartBody.Part.createFormData(
            "file",
            file.name,
            file.asRequestBody(mimeType.toMediaTypeOrNull())
        )

        val subjectIdBody = subjectId
            .toRequestBody("text/plain".toMediaTypeOrNull())
        val titleBody = title
            .toRequestBody("text/plain".toMediaTypeOrNull())
        val typeBody = type
            .lowercase()
            .toRequestBody("text/plain".toMediaTypeOrNull())
        val response = api.uploadMaterial(
            subjectId = subjectIdBody,
            title = titleBody,
            type = typeBody,
            file = filePart
        )
        if (response.isSuccessful && response.body()?.success == true) {
            val material = response.body()!!.data!!
            dao.upsertAll(listOf(material.toEntity()))
            Result.Success(material.toDomain())
        } else {
            Result.Error(
                AppException.HttpException(
                    response.code(),
                    response.message() ?: "Upload failed"
                )
            )
        }
    }

    override suspend fun getMaterial(id: String): Result<Material> = safeCall {
        val response = api.getMaterial(id)
        if (response.isSuccessful && response.body()?.success == true)
            Result.Success(response.body()!!.data!!.toDomain())
        else Result.Error(AppException.NotFoundException())
    }

    override suspend fun getProcessingStatus(id: String): Result<String> = safeCall {
        val response = api.getProcessingStatus(id)
        if (response.isSuccessful && response.body()?.success == true) {
            val status = response.body()!!.data?.get("status") ?: "PENDING"
            dao.updateStatus(id, status)
            Result.Success(status)
        } else {
            Result.Error(AppException.HttpException(response.code(), "Status fetch failed"))
        }
    }

    override suspend fun deleteMaterial(id: String): Result<Unit> = safeCall {
        val response = api.deleteMaterial(id)
        if (response.isSuccessful) {
            dao.deleteById(id)
            Result.Success(Unit)
        } else {
            Result.Error(AppException.HttpException(response.code(), "Delete failed"))
        }
    }

    private fun uriToFile(uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val ext = context.contentResolver.getType(uri)?.substringAfterLast("/") ?: "tmp"
            val file = File.createTempFile("upload_", ".$ext", context.cacheDir)
            FileOutputStream(file).use { out -> inputStream.copyTo(out) }
            file
        } catch (e: Exception) {
            null
        }
    }

    private inline fun <T> safeCall(block: () -> Result<T>): Result<T> =
        try {
            block()
        } catch (e: Exception) {
            Result.Error(e.toAppException())
        }

    override suspend fun renameMaterial(
        id: String,
        title: String
    ): Result<Unit> = safeCall {
        dao.updateTitle(
            id,
            title
        )
        Result.Success(Unit)
    }

    override suspend fun pinMaterial(
        id: String,
        pinned: Boolean
    ): Result<Unit> = safeCall {
        dao.updatePinned(
            id,
            pinned
        )
        Result.Success(Unit)
    }
}