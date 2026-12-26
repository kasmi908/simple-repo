package com.example.myapp.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapp.WordViewModel
import com.example.myapp.data.Word
import com.example.myapp.ui.components.EmptyState
import com.example.myapp.ui.components.WordCard

/** Shared by the Favorites and Recently used destinations. */
@Composable
fun SavedListScreen(
    words: List<Word>?,
    emptyMessage: String,
    viewModel: WordViewModel,
    onOpenWord: (Int) -> Unit
) {
    if (words == null) return

    Crossfade(targetState = words.isEmpty(), label = "savedOrEmpty") { isEmpty ->
        if (isEmpty) {
            EmptyState(emptyMessage)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(words, key = { it.id }) { word ->
                    WordCard(
                        word = word,
                        onClick = { onOpenWord(word.id) },
                        onToggleFavorite = { viewModel.toggleFavorite(word) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}
