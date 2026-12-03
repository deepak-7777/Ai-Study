package com.aistudyos.app.domain.usecase.material

import android.net.Uri
import com.aistudyos.app.core.common.models.AppException
import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.domain.model.Material
import com.aistudyos.app.domain.repository.MaterialRepository
import javax.inject.Inject

class UploadMaterialUseCase @Inject constructor(private val repo: MaterialRepository) {
    suspend operator fun invoke(subjectId: String, title: String, type: String, fileUri: Uri): Result<Material> {
        if (title.isBlank()) return Result.Error(AppException.ValidationException("Title is required."))
        return repo.uploadMaterial(subjectId, title.trim(), type, fileUri)
    }
}
