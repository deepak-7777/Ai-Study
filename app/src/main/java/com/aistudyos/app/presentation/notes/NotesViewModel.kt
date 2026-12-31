package com.aistudyos.app.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudyos.app.core.common.models.Result
import com.aistudyos.app.core.common.models.UiState
import com.aistudyos.app.domain.model.Note
import com.aistudyos.app.domain.repository.NotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(private val repo: NotesRepository) : ViewModel() {

    private val _notesState = MutableStateFlow<UiState<Note>>(UiState.Idle)
    val notesState: StateFlow<UiState<Note>> = _notesState

    fun loadNotes(materialId: String) {
        viewModelScope.launch {
            _notesState.value = UiState.Loading
            _notesState.value = when (val r = repo.getNotes(materialId)) {
                is Result.Success -> UiState.Success(r.data)
                is Result.Error -> UiState.Idle   // no notes yet
                else -> UiState.Idle
            }
        }
    }

    fun generate(materialId: String) {
        viewModelScope.launch {
            _notesState.value = UiState.Loading
            _notesState.value = when (val r = repo.generateNotes(materialId)) {
                is Result.Success -> UiState.Success(r.data)
                is Result.Error -> UiState.Error(r.exception.message)
                else -> UiState.Idle
            }
        }
    }

    fun generateNotes(materialId: String) {
        // Example temporary implementation:
        println("Generating notes for $materialId")
    }

}

