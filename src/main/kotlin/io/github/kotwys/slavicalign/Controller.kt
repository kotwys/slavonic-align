package io.github.kotwys.slavicalign

import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

import javafx.beans.property.SimpleObjectProperty
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.Label
import javafx.scene.control.SelectionMode
import javafx.scene.control.TableView
import javafx.scene.control.TableColumn
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import javafx.util.Callback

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
        setupTable(fileNames)
        tokenTable.items = FXCollections.observableArrayList(
            collate(witnesses)
        )
        tokenTable.selectionModel.cellSelectionEnabledProperty().set(true)
        tokenTable.selectionModel.selectionMode = SelectionMode.SINGLE
        tokenTable.focusModel.focusedCellProperty().addListener { _, _, _ ->
            updateDetail()
        }
        clearDetail()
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
