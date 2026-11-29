package com.aistudyos.app.presentation.quiz

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.navArgs
import com.aistudyos.app.R
import com.aistudyos.app.core.common.extensions.showToast
import com.aistudyos.app.core.common.models.UiState
import com.aistudyos.app.databinding.FragmentQuizPlayBinding
import com.aistudyos.app.domain.model.Quiz
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class QuizPlayFragment : Fragment(R.layout.fragment_quiz_play) {

    private var _b: FragmentQuizPlayBinding? = null
    private val b get() = _b!!
    private val viewModel: QuizViewModel by viewModels()
    private val args: QuizPlayFragmentArgs by navArgs()
    private var timer: CountDownTimer? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = FragmentQuizPlayBinding.bind(view)
        viewModel.generateQuiz(args.materialId)

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.quizState.collect { state ->
                        b.progressBar.isVisible = state is UiState.Loading
                        b.quizContent.isVisible = state is UiState.Success
                        if (state is UiState.Success) showQuestion(state.data)
                        if (state is UiState.Error) showToast(state.message)
                    }
                }
//                launch {
//                    viewModel.resultState.collect { state ->
//                        when (state) {
//                            is UiState.Success -> state.data?.let { data ->
//                                val action = QuizPlayFragmentDirections.actionQuizPlayToQuizResult(
//                                    data.score,
//                                    data.totalQuestions,
//                                    data.percentage.toFloat()
//                                )
//                                findNavController().navigate(action)
//                            }
//
//                            is UiState.Error -> showToast(state.message)
//                            else -> Unit
//                        }
//                    }
//                }
            }
        }
    }

    private fun showQuestion(quiz: Quiz) {
        val index = viewModel.currentQuestion
        if (index >= quiz.questions.size) { viewModel.submitQuiz(); return }
        val q = quiz.questions[index]
        b.tvProgress.text        = "Question ${index + 1} / ${quiz.questions.size}"
        b.progressQuiz.max       = quiz.questions.size
        b.progressQuiz.progress  = index + 1
        b.tvQuestion.text        = q.question

        val optionButtons = listOf(b.btnOption1, b.btnOption2, b.btnOption3, b.btnOption4)
        q.options.forEachIndexed { i, opt ->
            optionButtons.getOrNull(i)?.let { btn ->
                btn.text = opt
                btn.isVisible = true
                btn.setOnClickListener {
                    viewModel.recordAnswer(q.id, i)
                    viewModel.currentQuestion++
                    showQuestion(quiz)
                }
            }
        }
        // Hide unused option buttons
        for (i in q.options.size until optionButtons.size) optionButtons[i].isVisible = false

        startTimer(30)
    }

    private fun startTimer(seconds: Long) {
        timer?.cancel()
        timer = object : CountDownTimer(seconds * 1000, 1000) {
            override fun onTick(ms: Long) { b.tvTimer.text = "${ms / 1000}s" }
            override fun onFinish() {
                viewModel.currentQuestion++
                viewModel.currentQuiz?.let { showQuestion(it) }
            }
        }.start()
    }

    override fun onDestroyView() { timer?.cancel(); super.onDestroyView(); _b = null }
}
