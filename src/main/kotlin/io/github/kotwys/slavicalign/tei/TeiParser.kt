package io.github.kotwys.slavicalign.tei

import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import java.io.Reader

class TeiParser {
    private val factory = XMLInputFactory.newInstance()

    fun parse(reader: Reader): List<Token> {
        val xmlReader = factory.createXMLStreamReader(reader)
        val tokens = mutableListOf<Token>()

        val currentText = StringBuilder()
        val currentSuffix = StringBuilder()
        val currentFeatures = mutableMapOf<String, String>()
        var insideWord = false
        var insidePc = false
        var insideF = false
        var currentFName: String? = null
        var id: String? = null
        var lemma: String? = null
        var pendingSuffix = ""

        val position = PositionTracker()

        fun resetWord() {
            insideWord = false
            currentText.setLength(0)
            currentSuffix.setLength(0)
            currentFeatures.clear()
            id = null
            lemma = null
        }

        while (xmlReader.hasNext()) {
            when (xmlReader.next()) {
                XMLStreamConstants.START_ELEMENT -> {
                    when (xmlReader.localName) {
                        "pb" -> {
                            val n = xmlReader.getAttributeValue(null, "n")
                            if (n != null) position.onPb(n)
                        }
                        "cb" -> position.onCb()
                        "lb" -> position.onLb()
                        "w" -> {
                            pendingSuffix = ""
                            resetWord()
                            insideWord = true
                            id = xmlReader.getAttributeValue(null, "id")
                            lemma = xmlReader.getAttributeValue(null, "lemma")
                        }
                        "pc" -> {
                            insidePc = true
                        }
                        "f" -> {
                            if (insideWord) {
                                insideF = true
                                currentFName = xmlReader.getAttributeValue(null, "name")
                            }
                        }
                        "symbol" -> {
                            if (insideF && currentFName != null) {
                                val value = xmlReader.getAttributeValue(null, "value")
                                if (value != null) currentFeatures[currentFName!!] = value
                            }
                        }
                    }
                }

                XMLStreamConstants.CHARACTERS -> {
                    if (insideWord) {
                        currentText.append(xmlReader.text)
                    } else if (insidePc) {
                        currentSuffix.append(xmlReader.text)
                    }
                }

                XMLStreamConstants.END_ELEMENT -> {
                    when (xmlReader.localName) {
                        "w" -> {
                            tokens.add(Token(
                                id = id!!,
                                content = currentText.toString()
                                    .trim()
                                    .let { fixDiacritics(it) },
                                position = position.current(),
                                lemma = lemma,
                                features = currentFeatures.toMap(),
                                suffix = pendingSuffix,
                            ))
                            resetWord()
                        }
                        "pc" -> {
                            val pcText = currentSuffix.toString()
                            currentSuffix.setLength(0)
                            insidePc = false
                            if (tokens.isNotEmpty()) {
                                val last = tokens.last()
                                tokens[tokens.lastIndex] = last.copy(
                                    suffix = last.suffix + pcText
                                )
                            } else {
                                pendingSuffix += pcText
                            }
                        }
                        "f" -> {
                            insideF = false
                            currentFName = null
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

class PositionTracker {
    var sheet: Int = 0
        private set
    var side: Int = 0
        private set
    var column: Int = 1
        private set
    var line: Int = 1
        private set

    fun onPb(n: String) {
        val parts = n.split(".")
        sheet = parts[0].toInt()
        side = parts.getOrElse(1) { "1" }.toInt()
        column = 1
        line = 1
    }

    fun onCb() {
        column++
        line = 1
    }

    fun onLb() {
        line++
    }

    fun current(): Position = Position(sheet, side, column, line)
}
