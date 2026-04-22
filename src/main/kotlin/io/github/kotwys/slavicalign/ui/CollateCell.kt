package io.github.kotwys.slavicalign.ui

import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.control.Label
import javafx.scene.control.TableCell
import javafx.scene.layout.VBox

import io.github.kotwys.slavicalign.tei.Token

class CollateCell : TableCell<List<Token?>, Token?>() {
    private val root: VBox = VBox()

    @FXML lateinit var posLabel: Label
    @FXML lateinit var tokenLabel: Label

    init {
        val loader = FXMLLoader(javaClass.getResource("/cell.fxml"))
        loader.setRoot(root)
        loader.setController(this)
        loader.load<Any>()
    }

    override fun updateItem(item: Token?, empty: Boolean) {
        super.updateItem(item, empty)
        if (empty || item == null) {
            graphic = null
        } else {
            posLabel.text = item.position.toString()
            tokenLabel.text = item.content + item.suffix
            graphic = root
        }
    }
}
