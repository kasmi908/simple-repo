package com.example.myapp

import com.example.myapp.data.BrowseMode
import com.example.myapp.data.SearchScope
import com.example.myapp.data.Word
import com.example.myapp.data.groupWords
import com.example.myapp.data.searchWords
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    private val words = listOf(
        Word(1, "Water", "Woda", "Food"),
        Word(2, "apple", "Jabłko", "Food"),
        Word(3, "Good morning", "Dzień dobry", "Greetings"),
        Word(4, "Ant", "Mrówka", "Animals")
    )

    private fun ids(list: List<Word>) = list.map { it.id }

    @Test
    fun search_ignoresCaseAndPolishLetters() {
        assertEquals(listOf(2), ids(searchWords(words, "JABLKO", SearchScope.BOTH)))
        assertEquals(listOf(3), ids(searchWords(words, "dzien", SearchScope.TARGET)))
    }

    @Test
    fun search_respectsScope() {
        assertEquals(listOf(1), ids(searchWords(words, "water", SearchScope.SOURCE)))
        assertEquals(emptyList<Int>(), ids(searchWords(words, "water", SearchScope.TARGET)))
        assertEquals(emptyList<Int>(), ids(searchWords(words, "woda", SearchScope.SOURCE)))
    }

    @Test
    fun group_byFirstLetter() {
        val sections = groupWords(words, BrowseMode.ALPHABET)
        assertEquals(listOf("A", "G", "W"), sections.map { it.first })
        assertEquals(listOf(4, 2), ids(sections[0].second))
    }

    @Test
    fun group_byCategory() {
        val sections = groupWords(words, BrowseMode.CATEGORY)
        assertEquals(listOf("Animals", "Food", "Greetings"), sections.map { it.first })
        assertEquals(listOf(2, 1), ids(sections[1].second))
    }
}
