package com.aquib.nuzhat.core.voice

import java.util.Locale

/**
 * Fuzzy matcher for the Nuzhat wake phrase.
 *
 * Android speech recognizers rarely return a single spelling for a short name,
 * especially for Hindi/Urdu-influenced pronunciations written in Latin script
 * ("Nuzhat", "Nujhat", "Nuzat", "Noozhat") or Devanagari ("नुज़हत", "नूज़हत").
 * This matcher accepts those spellings while rejecting common short phrases
 * that merely sound similar ("new chat", "no chat").
 */
internal object WakeWordMatcher {

    private val latinAliases = setOf(
        "nuzhat", "nujhat", "nuzhad", "nuzat", "nuzahad", "noozhat",
        "nuzahat", "nuzha", "nuzhath", "nuzhatt"
    )

    private val devanagariAliases = setOf(
        "नुज़हत", "नुजहत", "नूज़हत", "नूजहत", "नुज़्हत", "नुज्हत", "नुज़हत्"
    )

    private val wakeTokenPattern = Regex("[a-z]+|[\\u0900-\\u097F]+")

    fun isWakePhrase(transcript: String): Boolean {
        if (transcript.isBlank()) return false
        val normalized = transcript.lowercase(Locale.ROOT).trim()

        // Fast path for exact aliases, including Devanagari where tokenization
        // around combining marks is unreliable across recognizers.
        if (devanagariAliases.any { normalized.contains(it) }) return true

        val tokens = wakeTokenPattern.findAll(normalized).map { it.value }.toList()
        return tokens.any { token -> isWakeToken(token) }
    }

    private fun isWakeToken(token: String): Boolean {
        if (token in latinAliases) return true
        // Short Latin tokens are compared only against the canonical spelling so
        // phrases like "no chat" or "new chat" do not turn into false wakes.
        if (token.length < 4 || token.any { it.code !in 'a'.code..'z'.code }) return false
        val distance = levenshtein(token, "nuzhat")
        if (token.length <= 6) return distance <= 1
        return distance <= 2
    }

    private fun levenshtein(a: String, b: String): Int {
        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)
        for (i in 1..a.length) {
            current[0] = i
            for (j in 1..b.length) {
                val substitution = previous[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(
                    current[j - 1] + 1,
                    previous[j] + 1,
                    substitution
                )
            }
            val swap = previous
            previous = current
            current = swap
        }
        return previous[b.length]
    }
}

internal fun isNuzhatWakeWord(transcript: String): Boolean = WakeWordMatcher.isWakePhrase(transcript)
