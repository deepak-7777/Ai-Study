package com.aistudyos.app.data.remote.dto.response
import com.google.gson.annotations.SerializedName

data class QuizDto(
    @SerializedName("id")         val id: String,
    @SerializedName("materialId") val materialId: String?,
    @SerializedName("title")      val title: String,
    @SerializedName("questions")  val questions: List<QuestionDto>
)

data class QuestionDto(
    @SerializedName("id")            val id: String,
    @SerializedName("question")      val question: String,
    @SerializedName("options")       val options: List<String>,
    @SerializedName("correctOption") val correctOption: Int,
    @SerializedName("explanation")   val explanation: String?
)

data class QuizResultDto(
    @SerializedName("quizId")         val quizId: String,
    @SerializedName("score")          val score: Int,
    @SerializedName("totalQuestions") val totalQuestions: Int,
    @SerializedName("percentage")     val percentage: Float,
    @SerializedName("weakTopics")     val weakTopics: List<String>,
    @SerializedName("answers")        val answers: List<AnswerResultDto>
)

data class AnswerResultDto(
    @SerializedName("questionId")      val questionId: String,
    @SerializedName("selectedOption")  val selectedOption: Int,
    @SerializedName("correctOption")   val correctOption: Int,
    @SerializedName("isCorrect")       val isCorrect: Boolean
)
