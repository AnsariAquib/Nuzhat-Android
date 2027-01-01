package com.aquib.nuzhat.core.voice

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WakeWordMatcherTest {

    @Test
    fun `matches canonical and common Hinglish spellings`() {
        listOf(
            "Nuzhat",
            "hey Nuzhat",
            "Hey nuzhat, open WhatsApp",
            "nujhat",
            "nuzat",
            "nuzhad",
            "noozhat",
            "नुज़हत",
            "hey नूज़हत",
            "नुजहत"
        ).forEach { phrase ->
            assertTrue("Expected wake match for: $phrase", isNuzhatWakeWord(phrase))
        }
    }

    @Test
    fun `rejects near-miss everyday phrases`() {
        listOf(
            "",
            "   ",
            "new chat",
            "no chat",
            "hello",
            "hey friday",
            "open droid",
            "hey jarvis",
            "muzhat"
        ).forEach { phrase ->
            assertFalse("Unexpected wake match for: $phrase", isNuzhatWakeWord(phrase))
        }
    }

    @Test
    fun `wake word inside a longer command is detected`() {
        assertTrue(isNuzhatWakeWord("please nuzhat play music"))
        assertTrue(isNuzhatWakeWord("hey nuzhat send message to mom"))
    }
}
