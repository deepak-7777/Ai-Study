package com.aistudyos.app.presentation.quiz

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.aistudyos.app.R
import com.aistudyos.app.databinding.FragmentQuizResultBinding

class QuizResultFragment : Fragment(R.layout.fragment_quiz_result) {
    private var _b: FragmentQuizResultBinding? = null
    private val b get() = _b!!
    private val args: QuizResultFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = FragmentQuizResultBinding.bind(view)
        b.tvScore.text       = "${args.score} / ${args.totalQuestions}"
        b.tvPercentage.text  = "${args.percentage.toInt()}%"
        val grade = when {
            args.percentage >= 80 -> "Excellent! 🎉"
            args.percentage >= 60 -> "Good job! 👍"
            else -> "Keep practising! 💪"
        }
        b.tvGrade.text = grade
        b.btnDone.setOnClickListener { findNavController().popBackStack(R.id.subjectListFragment, false) }
    }
    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
