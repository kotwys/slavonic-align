package io.github.kotwys.slavicalign

import java.io.FileInputStream

import javafx.beans.property.SimpleObjectProperty
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.TableView
import javafx.scene.control.TableColumn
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
    fun initialize() {
        val files = listOf("ostromir.xml", "arkh.xml")
        val parser = TeiParser()
        val witnesses = files.map { name ->
            val stream = FileInputStream(name)
            val tokens = parser.parse(stream)
            makeWitness(name, tokens)
        }
        setupTable(files)
        tokenTable.items = FXCollections.observableArrayList(
            collate(witnesses)
        )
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