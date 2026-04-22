package io.github.kotwys.slavicalign.collate

import eu.interedition.collatex.simple.SimpleToken
import eu.interedition.collatex.simple.SimpleWitness
import io.github.kotwys.slavicalign.tei.Token

class CollationToken(
    val source: Token,
    witness: SimpleWitness
) : SimpleToken(witness, source.content, source.lemma ?: source.content) {
}