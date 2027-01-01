package com.aistudyos.app.data.repository

import com.aistudyos.app.core.common.models.AppException
import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.core.common.utils.toAppException
import com.aistudyos.app.data.remote.api.QuizApiService
import com.aistudyos.app.data.remote.dto.request.AnswerDto
import com.aistudyos.app.data.remote.dto.request.QuizSubmitRequest
import com.aistudyos.app.data.remote.mappers.toDomain
import com.aistudyos.app.domain.model.Quiz
import com.aistudyos.app.domain.model.QuizResult
import com.aistudyos.app.domain.repository.QuizRepository
import javax.inject.Inject

class QuizRepositoryImpl @Inject constructor(private val api: QuizApiService) : QuizRepository {

    override suspend fun generateQuiz(materialId: String): Result<Quiz> = safeCall {
        val response = api.generateQuiz(mapOf("materialId" to materialId))
        if (response.isSuccessful && response.body()?.success == true)
            Result.Success(response.body()!!.data!!.toDomain())
        else Result.Error(AppException.HttpException(response.code(), "Quiz generation failed"))
    }

    override suspend fun submitQuiz(quizId: String, answers: Map<String, Int>): Result<QuizResult> = safeCall {
        val answerDtos = answers.map { (qId, opt) -> AnswerDto(qId, opt) }
        val response = api.submitQuiz(QuizSubmitRequest(quizId, answerDtos))
        if (response.isSuccessful && response.body()?.success == true)
            Result.Success(response.body()!!.data!!.toDomain())
        else Result.Error(AppException.HttpException(response.code(), "Submit failed"))
    }

    private inline fun <T> safeCall(block: () -> Result<T>): Result<T> =
        try { block() } catch (e: Exception) { Result.Error(e.toAppException()) }
}
