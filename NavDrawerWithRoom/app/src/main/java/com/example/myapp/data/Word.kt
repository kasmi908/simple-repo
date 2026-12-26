package com.example.myapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sourceText: String,
    val translation: String,
    val category: String,
    val isFavorite: Boolean = false,
    /** Time the word was last opened, or null if it has never been opened. */
    val lastUsedAt: Long? = null
)
