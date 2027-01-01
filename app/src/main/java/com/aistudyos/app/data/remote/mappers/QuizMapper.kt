package com.aistudyos.app.data.remote.mappers

import com.aistudyos.app.data.remote.dto.response.*
import com.aistudyos.app.domain.model.*

fun QuizDto.toDomain() = Quiz(
    id = id, materialId = materialId, title = title,
    questions = questions.map { it.toDomain() }
)

fun QuestionDto.toDomain() = Question(
    id = id, question = question, options = options,
    correctOption = correctOption, explanation = explanation
)

fun QuizResultDto.toDomain() = QuizResult(
    quizId = quizId, score = score, totalQuestions = totalQuestions,
    percentage = percentage, weakTopics = weakTopics,
    answers = answers.map { it.toDomain() }
)

fun AnswerResultDto.toDomain() = AnswerResult(
    questionId = questionId, selectedOption = selectedOption,
    correctOption = correctOption, isCorrect = isCorrect
)
