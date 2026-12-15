package com.phantomstudio.ytdown.util

import java.util.Locale

/**
 * Lightweight song identity used by duplicate protection. Two downloads count
 * as the same song when their video IDs match, or when their titles reduce to
 * the same core words after stripping channel names and common YouTube labels
 * like "Lyrics" or "Official Video". That catches the same recording uploaded
 * again by another channel, whose video ID differs.
 */
object SongIdentity {

    data class Fingerprint(val tokens: Set<String>, val variants: Set<String>) {
        val isUsable: Boolean get() = tokens.isNotEmpty()

        fun matches(other: Fingerprint): Boolean {
            if (variants != other.variants || !isUsable || !other.isUsable) return false
            val common = tokens.count { it in other.tokens }
            if (common == 0) return false
            val minSize = minOf(tokens.size, other.tokens.size)
            val maxSize = maxOf(tokens.size, other.tokens.size)
            if (common == minSize) {
                val extra = maxSize - minSize
                // Exact match after stripping labels, or the other title merely
                // adds credits/artist names (2+ words). A single added word is
                // not enough: "Love Me" != "Love Me Not".
                return extra == 0 || extra >= 2
            }
            return common >= 2 &&
                common.toFloat() / minSize >= 0.8f &&
                common.toFloat() / maxSize >= 0.75f
        }
    }

    private val VARIANT_PATTERNS = listOf(
        Regex("\\bremix(?:ed|es)?\\b") to "remix",
        Regex("\\bslowed\\b") to "slowed",
        Regex("\\breverb\\b") to "reverb",
        Regex("\\b(?:sped|speed)\\s*up\\b") to "spedup",
        Regex("\\bnightcore\\b") to "nightcore",
        Regex("\\blo[-\\s]?fi\\b") to "lofi",
        Regex("\\bcover\\b") to "cover",
        Regex("\\blive\\b") to "live",
        Regex("\\bacoustic\\b|\\bunplugged\\b") to "acoustic",
        Regex("\\binstrumental\\b") to "instrumental",
        Regex("\\bkaraoke\\b") to "karaoke",
        Regex("\\bmashup\\b|\\bmedley\\b") to "mashup",
        Regex("\\bbass\\s*boosted\\b") to "bassboosted",
        Regex("\\b8d\\b") to "8d"
    )

    private val NOISE_WORDS = setOf(
        "lyrics", "lyric", "lyrical", "lyricvideo",
        "letra", "letras", "texto", "paroles",
        "текст", "песни", "песня",
        "official", "oficial", "officiel",
        "video", "videos", "audio", "music", "song", "songs",
        "full", "hd", "hq", "4k", "8k",
        "visualizer", "visualiser", "original", "orig", "premiere", "clip", "mv",
        "feat", "ft", "featuring",
        "fullsong", "fullvideo", "officialvideo", "officialaudio"
    )

    private val HANDLE_REGEX = Regex("@[\\p{L}\\p{N}_.-]+")
    private val WORD_REGEX = Regex("[\\p{L}\\p{N}]+")

    fun fingerprint(title: String): Fingerprint {
        var text = title.lowercase(Locale.ROOT).substringBefore('|')

        val variants = LinkedHashSet<String>()
        for ((regex, tag) in VARIANT_PATTERNS) {
            if (regex.containsMatchIn(text)) {
                variants += tag
                text = regex.replace(text, " ")
            }
        }

        text = HANDLE_REGEX.replace(text, " ")
        val tokens = WORD_REGEX.findAll(text)
            .map { it.value }
            .filter { it !in NOISE_WORDS }
            .toSet()
        return Fingerprint(tokens, variants)
    }
}
