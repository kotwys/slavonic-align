package io.github.kotwys.slavicalign.collate

import eu.interedition.collatex.CollationAlgorithmFactory
import eu.interedition.collatex.VariantGraph
import eu.interedition.collatex.matching.EqualityTokenComparator
import eu.interedition.collatex.simple.SimpleWitness
import eu.interedition.collatex.util.VariantGraphTraversal

import io.github.kotwys.slavicalign.tei.Token
import io.github.kotwys.slavicalign.tei.Word

fun makeWitness(filename: String, tokens: List<Token>): SimpleWitness {
    val witness = SimpleWitness(filename)
    val converted = tokens
        .filterIsInstance(Word::class.java)
        .map { CollationToken(it, witness) }
    witness.tokens = converted
    return witness
}

fun collate(witnesses: List<SimpleWitness>): List<List<Token?>> {
    val sigilToIdx = witnesses
        .mapIndexed { index, it -> Pair(it.sigil, index) }
        .toMap()

    // TODO: can use custom comparator
    val comparator = EqualityTokenComparator()
    val algorithm = CollationAlgorithmFactory.needlemanWunsch(comparator)

    val graph = VariantGraph()
    algorithm.collate(graph, witnesses)

    val traversal = VariantGraphTraversal.of(graph)
    return traversal
        .filter { it.tokens().isNotEmpty() }
        .map { vertex ->
            val row = MutableList<Token?>(witnesses.size, { _ -> null})
            vertex.tokens().forEach {
                val idx = sigilToIdx.get(it.witness.sigil)!!
                row[idx] = (it as CollationToken).source
            }
            row.toList()
        }
}