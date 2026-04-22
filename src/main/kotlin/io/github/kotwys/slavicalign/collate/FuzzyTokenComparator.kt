package io.github.kotwys.slavicalign.collate

import eu.interedition.collatex.Token
import eu.interedition.collatex.matching.EditDistance
import eu.interedition.collatex.simple.SimpleToken

class FuzzyTokenComparator(private val threshold: Int = 1) : Comparator<Token> {
    override fun compare(o1: Token, o2: Token): Int {
        val t1 = o1 as SimpleToken
        val t2 = o2 as SimpleToken
        val distContent = EditDistance.compute(t1.content, t2.content)
        val distNormalized = EditDistance.compute(t1.normalized, t2.normalized)
        val minDist = minOf(distContent, distNormalized)
        val effectiveThreshold = if (t1.content.length <= 1 || t2.content.length <= 1) 0 else threshold
        return if (minDist <= effectiveThreshold) 0 else -1
    }
}
