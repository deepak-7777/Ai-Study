package com.aistudyos.app.domain.usecase.quiz

import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.domain.model.QuizResult
import com.aistudyos.app.domain.repository.QuizRepository
import javax.inject.Inject

class SubmitQuizUseCase @Inject constructor(private val repo: QuizRepository) {
    suspend operator fun invoke(quizId: String, answers: Map<String, Int>): Result<QuizResult> =
        repo.submitQuiz(quizId, answers)
}
