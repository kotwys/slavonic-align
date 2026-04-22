package io.github.kotwys.slavicalign.tei

import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import java.io.Reader

class TeiParser {
    private enum class ParserState {
        INSIDE_WORD,
        INSIDE_PUNCT,
        OTHER        
    }

    private val factory = XMLInputFactory.newInstance()

    fun parse(reader: Reader): List<Token> {
        val xmlReader = factory.createXMLStreamReader(reader)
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

        while (xmlReader.hasNext()) {
            when (xmlReader.next()) {
                XMLStreamConstants.START_ELEMENT -> {
                    when (xmlReader.localName) {
                        "w" -> {
                            reset(ParserState.INSIDE_WORD)
                            id = xmlReader.getAttributeValue(null, "id")
                            lemma = xmlReader.getAttributeValue(null, "lemma")
                        }
                        "pc" -> {
                            reset(ParserState.INSIDE_PUNCT)
                            id = xmlReader.getAttributeValue(null, "id")
                        }
                    }
                }

                XMLStreamConstants.CHARACTERS -> {
                    if (state == ParserState.INSIDE_WORD || state == ParserState.INSIDE_PUNCT) {
                        currentText.append(xmlReader.text)
                    }
                }

                XMLStreamConstants.END_ELEMENT -> {
                    when (xmlReader.localName) {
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
