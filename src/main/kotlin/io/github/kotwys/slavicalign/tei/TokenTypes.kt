package io.github.kotwys.slavicalign.tei

data class Position(
    val sheet: Int = 0,
    val side: Int = 0,
    val column: Int = 1,
    val line: Int = 1
) {
    override fun toString(): String = "$sheet.$side.$column.$line"
}

data class Token(
    val id: String,
    val content: String,
    val position: Position,
    val lemma: String? = null,
    val features: Map<String, String> = emptyMap(),
    val suffix: String = ""
)
