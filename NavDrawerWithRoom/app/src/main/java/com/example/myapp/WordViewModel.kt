package com.example.myapp

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.BrowseMode
import com.example.myapp.data.SearchScope
import com.example.myapp.data.Word
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WordViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).wordDao()

    /** null means "still loading", which is different from an empty dictionary. */
    val words = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val favorites = dao.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val recent = dao.observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Kept here so the search survives navigation and screen rotation.
    var query by mutableStateOf("")
    var searchScope by mutableStateOf(SearchScope.BOTH)
    var browseMode by mutableStateOf(BrowseMode.ALPHABET)
    var selectedCategory by mutableStateOf<String?>(null)

    fun save(word: Word) {
        viewModelScope.launch {
            if (word.id == 0) dao.insert(word) else dao.update(word)
        }
    }

    fun delete(word: Word) {
        viewModelScope.launch { dao.delete(word) }
    }

    fun toggleFavorite(word: Word) {
        viewModelScope.launch { dao.toggleFavorite(word.id) }
    }

    fun markUsed(id: Int) {
        viewModelScope.launch { dao.markUsed(id, System.currentTimeMillis()) }
    }
}
