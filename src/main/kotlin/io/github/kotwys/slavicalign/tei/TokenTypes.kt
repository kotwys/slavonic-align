package io.github.kotwys.slavicalign.tei

interface Token {
    val id: String
    val content: String
}

data class Word(
    override val id: String,
    override val content: String,
    val lemma: String? = null,
    val features: Map<String, String> = emptyMap()
) : Token

data class Punctuation(
    override val id: String,
    override val content: String,
) : Token
