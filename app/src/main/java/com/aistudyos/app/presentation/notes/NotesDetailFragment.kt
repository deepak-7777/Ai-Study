package com.aistudyos.app.presentation.notes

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
import com.aistudyos.app.databinding.FragmentNotesDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NotesDetailFragment : Fragment() {

    private var _binding: FragmentNotesDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NotesViewModel by viewModels()
    private val args: NotesDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotesDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnGenerateNotes.setOnClickListener {
            viewModel.generateNotes(args.materialId)
        }

        viewModel.loadNotes(args.materialId)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    viewModel.notesState.collect { state ->

                        binding.shimmerLayout.isVisible = state is UiState.Loading
                        binding.contentScroll.isVisible = state is UiState.Success<*>
                        binding.errorView.isVisible = state is UiState.Error
                        binding.emptyView.isVisible = state is UiState.Idle

                        when (state) {
                            is UiState.Success -> {
                                val note = state.data

                                binding.tvNoteTitle.text = note.title
                                binding.tvSummary.text = note.summary

                                binding.tvKeyPoints.text =
                                    note.keyPoints.joinToString("\n") { "• $it" }

                                binding.tvKeyConcepts.text =
                                    note.keyConcepts.joinToString("\n\n") {
                                        "📌 ${it.term}\n${it.definition}"
                                    }
                            }

                            is UiState.Error -> {
                                binding.tvErrorMsg.text = state.message
                            }

                            else -> Unit
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}