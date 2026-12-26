package com.example.myapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapp.R
import com.example.myapp.WordViewModel
import com.example.myapp.data.BrowseMode
import com.example.myapp.data.SearchScope
import com.example.myapp.data.groupWords
import com.example.myapp.data.searchWords
import com.example.myapp.ui.components.EmptyState
import com.example.myapp.ui.components.WordCard

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WordListScreen(viewModel: WordViewModel, onOpenWord: (Int) -> Unit) {
    val loaded by viewModel.words.collectAsState()
    val words = loaded ?: return

    val categories = words.map { it.category }.distinct().sorted()
    // Ignore a selected category that no longer has any words.
    val category = viewModel.selectedCategory
        ?.takeIf { viewModel.browseMode == BrowseMode.CATEGORY && it in categories }

    val visible = searchWords(words, viewModel.query, viewModel.searchScope)
        .filter { category == null || it.category == category }
    val sections = groupWords(visible, viewModel.browseMode)

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = viewModel.query,
            onValueChange = { viewModel.query = it },
            placeholder = { Text("Search words and phrases") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                AnimatedVisibility(
                    visible = viewModel.query.isNotEmpty(),
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    IconButton(onClick = { viewModel.query = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SearchScope.entries) { scope ->
                val label = when (scope) {
                    SearchScope.BOTH -> "Both languages"
                    SearchScope.SOURCE -> stringResource(R.string.source_language)
                    SearchScope.TARGET -> stringResource(R.string.target_language)
                }
                FilterChip(
                    selected = viewModel.searchScope == scope,
                    onClick = { viewModel.searchScope = scope },
                    label = { Text(label) }
                )
            }
        }

        SingleChoiceSegmentedButtonRow(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            BrowseMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = viewModel.browseMode == mode,
                    onClick = { viewModel.browseMode = mode },
                    shape = SegmentedButtonDefaults.itemShape(index, BrowseMode.entries.size)
                ) {
                    Text(if (mode == BrowseMode.ALPHABET) "A–Z" else "Category")
                }
            }
        }

        AnimatedVisibility(
            visible = viewModel.browseMode == BrowseMode.CATEGORY,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = category == null,
                        onClick = { viewModel.selectedCategory = null },
                        label = { Text("All") }
                    )
                }
                items(categories) { name ->
                    FilterChip(
                        selected = category == name,
                        onClick = { viewModel.selectedCategory = name },
                        label = { Text(name) }
                    )
                }
            }
        }

        Crossfade(targetState = visible.isEmpty(), label = "listOrEmpty") { isEmpty ->
            if (isEmpty) {
                EmptyState(
                    if (words.isEmpty()) "Your dictionary is empty.\nTap + to add a word."
                    else "No words match your search."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    // Bottom space keeps the last card clear of the floating button.
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sections.forEach { (title, sectionWords) ->
                        stickyHeader(key = "header-$title") {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(vertical = 8.dp)
                            )
                        }
                        items(sectionWords, key = { it.id }) { word ->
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
    }
}
