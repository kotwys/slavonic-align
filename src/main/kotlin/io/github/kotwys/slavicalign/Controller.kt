package io.github.kotwys.slavicalign

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

import javax.xml.stream.XMLOutputFactory

import javafx.application.Platform
import javafx.beans.property.SimpleObjectProperty
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.Alert
import javafx.scene.control.Button
import javafx.scene.control.ButtonType
import javafx.scene.control.Label
import javafx.scene.control.SelectionMode
import javafx.scene.control.TableView
import javafx.scene.control.TableColumn
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import javafx.stage.FileChooser
import javafx.stage.Stage
import javafx.util.Callback

import eu.interedition.collatex.simple.SimpleVariantGraphSerializer

import io.github.kotwys.slavicalign.collate.collate
import io.github.kotwys.slavicalign.collate.makeWitness
import io.github.kotwys.slavicalign.tei.TeiParser
import io.github.kotwys.slavicalign.tei.Token
import io.github.kotwys.slavicalign.ui.CollateCell

class Controller {
    @FXML
    lateinit var tokenTable: TableView<List<Token?>>

    @FXML
    lateinit var detailContent: Label

    @FXML
    lateinit var detailId: Label

    @FXML
    lateinit var detailPosition: Label

    @FXML
    lateinit var detailLemma: Label

    @FXML
    lateinit var featuresBox: VBox

    @FXML
    lateinit var exportButton: Button

    private var graph: eu.interedition.collatex.VariantGraph? = null

    private var currentToken: Token? = null

    fun runCollation(filePaths: List<String>) {
        val parser = TeiParser()
        val witnesses = filePaths.map { path ->
            val name = File(path).name
            val stream = FileInputStream(path)
            val reader = InputStreamReader(stream, StandardCharsets.UTF_8)
            val tokens = parser.parse(reader)
            makeWitness(name, tokens)
        }
        val fileNames = filePaths.map { File(it).name }
        val result = collate(witnesses)
        graph = result.graph
        setupTable(fileNames)
        tokenTable.items = FXCollections.observableArrayList(result.rows)
        tokenTable.selectionModel.cellSelectionEnabledProperty().set(true)
        tokenTable.selectionModel.selectionMode = SelectionMode.SINGLE
        tokenTable.focusModel.focusedCellProperty().addListener { _, _, _ ->
            updateDetail()
        }
        clearDetail()
    }

    @FXML
    fun exportTei() {
        val g = graph ?: return
        val chooser = FileChooser()
        chooser.title = "Экспорт TEI"
        chooser.extensionFilters.add(
            FileChooser.ExtensionFilter("XML файлы", "*.xml")
        )
        chooser.initialFileName = "collation.xml"
        val file = chooser.showSaveDialog(tokenTable.scene.window) ?: return
        try {
            val writer = OutputStreamWriter(FileOutputStream(file), StandardCharsets.UTF_8)
            val xmlWriter = XMLOutputFactory.newInstance().createXMLStreamWriter(writer)
            SimpleVariantGraphSerializer(g).toTEI(xmlWriter)
            xmlWriter.close()
            writer.close()
        } catch (e: Exception) {
            val alert = Alert(Alert.AlertType.ERROR, e.localizedMessage, ButtonType.OK)
            alert.headerText = "Ошибка при экспорте"
            alert.showAndWait()
        }
    }

    @FXML
    fun copyContent() {
        val token = currentToken ?: return
        val clipboard = javafx.scene.input.Clipboard.getSystemClipboard()
        val content = javafx.scene.input.ClipboardContent()
        content.putString(token.content)
        clipboard.setContent(content)
    }

    @FXML
    fun copyId() {
        val token = currentToken ?: return
        val clipboard = javafx.scene.input.Clipboard.getSystemClipboard()
        val content = javafx.scene.input.ClipboardContent()
        content.putString(token.id)
        clipboard.setContent(content)
    }

    @FXML
    fun copyLemma() {
        val token = currentToken ?: return
        val lemma = token.lemma ?: return
        val clipboard = javafx.scene.input.Clipboard.getSystemClipboard()
        val content = javafx.scene.input.ClipboardContent()
        content.putString(lemma)
        clipboard.setContent(content)
    }

    private fun updateDetail() {
        val cell = tokenTable.focusModel.focusedCell
        val rowIdx = cell.row
        val colIdx = cell.column
        if (rowIdx < 0 || colIdx < 0) {
            clearDetail()
            return
        }
        val row = tokenTable.items.getOrNull(rowIdx) ?: run { clearDetail(); return }
        val token = row.getOrNull(colIdx)
        if (token == null) {
            clearDetail()
            return
        }
        currentToken = token
        detailContent.text = token.content + token.suffix
        detailId.text = token.id
        detailPosition.text = token.position.toString()
        detailLemma.text = token.lemma ?: "—"
        featuresBox.children.clear()
        token.features.forEach { (key, value) ->
            val row = HBox(5.0)
            val keyLabel = Label(key).apply {
                style = "-fx-font-size: 11; -fx-text-fill: gray; -fx-pref-width: 80"
            }
            val valueLabel = Label(value).apply {
                style = "-fx-font-size: 12"
            }
            row.children.addAll(keyLabel, valueLabel)
            featuresBox.children.add(row)
        }
    }

    private fun clearDetail() {
        currentToken = null
        detailContent.text = ""
        detailId.text = ""
        detailPosition.text = ""
        detailLemma.text = ""
        featuresBox.children.clear()
    }

    private fun setupTable(fileNames: List<String>) {
        tokenTable.columns.clear()
        fileNames.forEachIndexed { index, name ->
            val column = TableColumn<List<Token?>, Token?>(name)
            column.prefWidth = 170.0
            column.cellFactory = Callback { _ -> CollateCell() }
            column.cellValueFactory = Callback { data ->
                SimpleObjectProperty(data.value.get(index))
            }
            tokenTable.columns.add(column)
        }
    }
}
