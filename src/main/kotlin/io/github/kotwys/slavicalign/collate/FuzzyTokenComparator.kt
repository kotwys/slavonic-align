package io.github.kotwys.slavicalign.collate

import eu.interedition.collatex.Token
import eu.interedition.collatex.matching.EditDistance
import eu.interedition.collatex.simple.SimpleToken

class FuzzyTokenComparator(private val threshold: Int = 1) : Comparator<Token> {
    private val prefixes = listOf("въ", "по", "иꙁ")
    private val minStemLength = 3

    private val synonymGroups = listOf(
        setOf("некыи", "некъто", "етеръ", "единъ"),
        setOf("дати", "даꙗти"),
        setOf("преже", "предъ"),
        setOf("гыбноути", "погыбати"),
    )

    override fun compare(o1: Token, o2: Token): Int {
        val t1 = o1 as SimpleToken
        val t2 = o2 as SimpleToken
        val dist = minDistance(t1, t2)
        val effectiveThreshold = baseThreshold(t1, t2) + featureBonus(t1, t2)
        return if (dist <= effectiveThreshold) 0 else -1
    }

    private fun normalize(s: String): String {
        var result = s.lowercase()
            .replace('і', 'и')
            .replace('ꙑ', 'ы')
            .replace("[ѥѣ]".toRegex(), "е")
        if (result.length > 4) {
            result = result.replace("\\p{M}".toRegex(), "")
        }
        return result
    }

    private fun stripPrefix(s: String): String {
        for (prefix in prefixes) {
            if (s.startsWith(prefix) && s.length - prefix.length >= minStemLength) {
                return s.substring(prefix.length)
            }
        }
        return s
    }

    private fun areSynonyms(a: String, b: String): Boolean {
        return synonymGroups.any { a in it && b in it }
    }

    private fun distanceWithPrefix(s1: String, s2: String): Int {
        val stripped1 = stripPrefix(s1)
        val stripped2 = stripPrefix(s2)
        return EditDistance.compute(stripped1, stripped2)
    }

    private fun minDistance(t1: SimpleToken, t2: SimpleToken): Double {
        val c1 = normalize(t1.content)
        val c2 = normalize(t2.content)
        val n1 = normalize(t1.normalized)
        val n2 = normalize(t2.normalized)

        if (areSynonyms(c1, c2) || areSynonyms(n1, n2)) return 0.0

        val distContent = minOf(
            EditDistance.compute(c1, c2),
            distanceWithPrefix(c1, c2),
        )
        val distNormalized = minOf(
            EditDistance.compute(n1, n2),
            distanceWithPrefix(n1, n2),
        )
        return minOf(distContent, distNormalized).toDouble()
    }

    private fun baseThreshold(t1: SimpleToken, t2: SimpleToken): Double {
        return if (t1.content.length <= 1 || t2.content.length <= 1) 0.0 else threshold.toDouble()
    }

    private fun featureBonus(t1: SimpleToken, t2: SimpleToken): Double {
        val f1 = (t1 as? CollationToken)?.source?.features ?: emptyMap()
        val f2 = (t2 as? CollationToken)?.source?.features ?: emptyMap()
        val cat1 = f1["category"]
        val cat2 = f2["category"]
        if (cat1 != null && cat2 != null && cat1 != cat2) return 0.0
        val categoryBonus = if (cat1 != null && cat2 != null && cat1 == cat2) 1.0 else 0.0
        val otherCommon = f1.count { (k, v) -> k != "category" && f2[k] == v } * 0.5
        return categoryBonus + otherCommon
    }
}
