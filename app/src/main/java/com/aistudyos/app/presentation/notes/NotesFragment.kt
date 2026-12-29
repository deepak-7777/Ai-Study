package com.aistudyos.app.presentation.notes

import android.os.Bundle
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
import com.aistudyos.app.databinding.FragmentNotesBinding
import com.aistudyos.app.domain.model.Note
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NotesFragment : Fragment(R.layout.fragment_notes) {

    private var _b: FragmentNotesBinding? = null
    private val b get() = _b!!
    private val viewModel: NotesViewModel by viewModels()
    private val args: NotesFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = FragmentNotesBinding.bind(view)

        b.btnGenerateNotes.setOnClickListener { viewModel.generate(args.materialId) }
        viewModel.loadNotes(args.materialId)

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.notesState.collect { state ->
                    b.progressBar.isVisible     = state is UiState.Loading
                    b.contentGroup.isVisible    = state is UiState.Success
                    b.layoutEmpty.isVisible     = state is UiState.Idle
                    b.layoutError.isVisible     = state is UiState.Error
                    if (state is UiState.Success) bindNote(state.data)
                    if (state is UiState.Error) showToast(state.message)
                }
            }
        }
    }

    private fun bindNote(note: Note) {
        b.tvNoteTitle.text   = note.title
        b.tvSummary.text     = note.summary
        b.tvKeyPoints.text   = note.keyPoints.joinToString("\n") { "• $it" }
        b.tvKeyConcepts.text = note.keyConcepts.joinToString("\n\n") { "${it.term}: ${it.definition}" }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
