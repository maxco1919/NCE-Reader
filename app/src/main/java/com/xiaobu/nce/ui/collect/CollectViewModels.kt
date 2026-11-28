package com.xiaobu.nce.ui.collect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaobu.nce.NceApp
import com.xiaobu.nce.data.local.Favorite
import com.xiaobu.nce.data.local.Note
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(app: NceApp) : ViewModel() {

    private val repo = app.container.studyRepository

    val favorites: StateFlow<List<Favorite>> = repo.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun remove(id: Long) {
        viewModelScope.launch { repo.removeFavorite(id) }
    }
}

class NotesViewModel(app: NceApp) : ViewModel() {

    private val repo = app.container.studyRepository

    val notes: StateFlow<List<Note>> = repo.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun update(note: Note, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repo.saveNote(
                noteId = note.id,
                lessonId = note.lessonId,
                bookId = note.bookId,
                lessonTitle = note.lessonTitle,
                content = content.trim()
            )
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repo.deleteNote(id) }
    }
}
