package com.aistudyos.app.presentation.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.aistudyos.app.core.common.models.UiState
import com.aistudyos.app.databinding.FragmentQuizStartBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class QuizStartFragment : Fragment() {

    private var _binding: FragmentQuizStartBinding? = null
    private val binding get() = _binding!!
    private val viewModel: QuizViewModel by viewModels()
    private val args: QuizStartFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentQuizStartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnStartQuiz.setOnClickListener {
            viewModel.generateQuiz(args.materialId)
        }
        binding.ivBack.setOnClickListener { findNavController().popBackStack() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.quizState.collect { state ->
                    binding.progressBar.isVisible = state is UiState.Loading
                    binding.btnStartQuiz.isEnabled = state !is UiState.Loading
                    when (state) {
                        is UiState.Success -> {
                            findNavController().navigate(
                                QuizStartFragmentDirections.actionQuizStartToQuizPlay()
                            )
                        }
                        is UiState.Error -> {
                            binding.tvError.isVisible = true
                            binding.tvError.text = state.message
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
