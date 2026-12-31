package de.ultimatepdfscanner.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DuplicateTest {
    private fun words(from: Int, to: Int) = (from until to).map { n -> "word" + n.toString().map { 'a' + (it - '0') }.joinToString("") }

    @Test fun sameSpreadWithSomeMisreadWords() {
        assertTrue(Duplicate.similarity(words(100, 300), words(120, 300) + words(900, 920)) >= Duplicate.THRESHOLD)
    }

    @Test fun otherPageAndLittleText() {
        assertTrue(Duplicate.similarity(words(100, 300), words(260, 460)) < Duplicate.THRESHOLD)
        assertEquals(0.0, Duplicate.similarity(words(100, 120), words(100, 120)))
    }
}
