package com.aistudyos.app.domain.repository

import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.domain.model.Quiz
import com.aistudyos.app.domain.model.QuizResult

interface QuizRepository {
    suspend fun generateQuiz(materialId: String): Result<Quiz>
    suspend fun submitQuiz(quizId: String, answers: Map<String, Int>): Result<QuizResult>
}
