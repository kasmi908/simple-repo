package com.example.myapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words")
    fun observeAll(): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE isFavorite = 1")
    fun observeFavorites(): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE lastUsedAt IS NOT NULL ORDER BY lastUsedAt DESC LIMIT 20")
    fun observeRecent(): Flow<List<Word>>

    @Insert
    suspend fun insert(word: Word)

    @Update
    suspend fun update(word: Word)

    @Delete
    suspend fun delete(word: Word)

    @Query("UPDATE words SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Int)

    @Query("UPDATE words SET lastUsedAt = :time WHERE id = :id")
    suspend fun markUsed(id: Int, time: Long)
}
