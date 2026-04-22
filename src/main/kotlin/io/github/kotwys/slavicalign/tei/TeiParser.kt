package io.github.kotwys.slavicalign.tei

import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import java.io.InputStream

class TeiParser {
    private enum class ParserState {
        INSIDE_WORD,
        INSIDE_PUNCT,
        OTHER        
    }

    private val factory = XMLInputFactory.newInstance()

    fun parse(stream: InputStream): List<Token> {
        val reader = factory.createXMLStreamReader(stream)
        val tokens = mutableListOf<Token>()

        val currentText = StringBuilder()
        val currentFeatures = mutableMapOf<String, String>()
        var state = ParserState.INSIDE_WORD
        var id: String? = null
        var lemma: String? = null

        fun reset(newState: ParserState) {
            state = newState
            currentText.setLength(0)
            currentFeatures.clear()
            id = null
            lemma = null
        }

        while (reader.hasNext()) {
            when (reader.next()) {
                XMLStreamConstants.START_ELEMENT -> {
                    when (reader.localName) {
                        "w" -> {
                            reset(ParserState.INSIDE_WORD)
                            id = reader.getAttributeValue(null, "id")
                            lemma = reader.getAttributeValue(null, "lemma")
                        }
                        "pc" -> {
                            reset(ParserState.INSIDE_PUNCT)
                            id = reader.getAttributeValue(null, "id")
                        }
                    }
                }

                XMLStreamConstants.CHARACTERS -> {
                    if (state == ParserState.INSIDE_WORD || state == ParserState.INSIDE_PUNCT) {
                        currentText.append(reader.text)
                    }
                }

                XMLStreamConstants.END_ELEMENT -> {
                    when (reader.localName) {
                        "w" -> {
                            tokens.add(Word(
                                id = id!!,
                                content = currentText.toString()
                                    .trim()
                                    .let { fixDiacritics(it) },
                                lemma = lemma,
                                features = currentFeatures.toMap(),
                            ))
                            reset(ParserState.OTHER)
                        }
                        "pc" -> {
                            tokens.add(Punctuation(
                                id = id!!,
                                content = currentText.toString(),
                            ))
                            reset(ParserState.OTHER)
                        }
                    }
                }
            }
        }

        return tokens
    }

    private fun fixDiacritics(input: String): String {
        return input.replace("˜", "\u0483")
    }
}
