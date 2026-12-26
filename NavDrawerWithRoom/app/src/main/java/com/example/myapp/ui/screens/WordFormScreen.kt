package com.example.myapp.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.myapp.R
import com.example.myapp.WordViewModel
import com.example.myapp.data.Word
import com.example.myapp.data.normalize

private val defaultCategories = listOf("Greetings", "Food", "Travel", "Animals", "School", "Other")

/** Adds a new word when [wordId] is null, otherwise edits an existing one. */
@Composable
fun WordFormScreen(wordId: Int?, viewModel: WordViewModel, onSaved: () -> Unit) {
    val loaded by viewModel.words.collectAsState()
    val words = loaded ?: return
    val existing = words.firstOrNull { it.id == wordId }
    if (wordId != null && existing == null) return

    WordForm(existing, words, viewModel, onSaved)
}

@Composable
private fun WordForm(
    existing: Word?,
    words: List<Word>,
    viewModel: WordViewModel,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    var source by rememberSaveable { mutableStateOf(existing?.sourceText ?: "") }
    var translation by rememberSaveable { mutableStateOf(existing?.translation ?: "") }
    var category by rememberSaveable { mutableStateOf(existing?.category ?: "") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    // Stops a second tap from saving twice while the screen is animating away.
    var saved by rememberSaveable { mutableStateOf(false) }

    val categories = (words.map { it.category } + defaultCategories).distinct()
    val isDuplicate = !saved && words.any {
        it.id != existing?.id &&
            normalize(it.sourceText) == normalize(source) &&
            it.translation.trim().equals(translation.trim(), ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FormField(
            value = source,
            onValueChange = { source = it },
            label = "Word or phrase (${stringResource(R.string.source_language)})",
            showError = submitted && source.isBlank()
        )
        FormField(
            value = translation,
            onValueChange = { translation = it },
            label = "Translation (${stringResource(R.string.target_language)})",
            showError = submitted && translation.isBlank()
        )
        FormField(
            value = category,
            onValueChange = { category = it },
            label = "Category (optional)",
            showError = false,
            imeAction = ImeAction.Done
        )

        LazyRow(
            contentPadding = PaddingValues(0.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { name ->
                SuggestionChip(onClick = { category = name }, label = { Text(name) })
            }
        }

        AnimatedVisibility(
            visible = isDuplicate,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Text("This word is already saved.", color = MaterialTheme.colorScheme.error)
        }

        Button(
            enabled = !isDuplicate && !saved,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                submitted = true
                if (source.isNotBlank() && translation.isNotBlank()) {
                    saved = true
                    // Reuse the spelling of an existing category ("food" -> "Food").
                    val typed = category.trim()
                    val finalCategory = categories.firstOrNull { it.equals(typed, ignoreCase = true) }
                        ?: typed.ifEmpty { "Other" }
                    val word = (existing ?: Word(sourceText = "", translation = "", category = ""))
                        .copy(
                            sourceText = source.trim(),
                            translation = translation.trim(),
                            category = finalCategory
                        )
                    viewModel.save(word)
                    Toast.makeText(context, "Word saved", Toast.LENGTH_SHORT).show()
                    onSaved()
                }
            }
        ) {
            Text(if (existing == null) "Add word" else "Save changes")
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    showError: Boolean,
    imeAction: ImeAction = ImeAction.Next
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            isError = showError,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = imeAction
            ),
            modifier = Modifier.fillMaxWidth()
        )
        AnimatedVisibility(
            visible = showError,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Text(
                "This field is required",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
