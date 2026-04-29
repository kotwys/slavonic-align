package io.github.kotwys.slavicalign

import java.io.File

import javafx.application.Platform
import javafx.collections.FXCollections
import javafx.collections.ListChangeListener
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.scene.control.Alert
import javafx.scene.control.Button
import javafx.scene.control.ButtonType
import javafx.scene.control.Label
import javafx.scene.control.ListCell
import javafx.scene.control.ListView
import javafx.scene.control.ProgressBar
import javafx.stage.FileChooser
import javafx.stage.Stage

class FileSelectController {
    @FXML
    lateinit var fileListView: ListView<File>

    @FXML
    lateinit var collateButton: Button

    @FXML
    lateinit var addButton: Button

    @FXML
    lateinit var removeButton: Button

    @FXML
    lateinit var progressBar: ProgressBar

    private val files = FXCollections.observableArrayList<File>()

    @FXML
    fun initialize() {
        fileListView.items = files
        fileListView.setCellFactory {
            object : ListCell<File>() {
                override fun updateItem(item: File?, empty: Boolean) {
                    super.updateItem(item, empty)
                    text = if (empty || item == null) null else item.name
                }
            }
        }
        files.addListener(ListChangeListener {
            collateButton.isDisable = files.size < 2
        })
    }

    @FXML
    fun addFiles() {
        val chooser = FileChooser()
        chooser.title = "Выберите XML-TEI файлы"
        chooser.extensionFilters.add(
            FileChooser.ExtensionFilter("XML файлы", "*.xml")
        )
        val selected = chooser.showOpenMultipleDialog(fileListView.scene.window)
            ?: return
        selected.forEach { file ->
            if (file.absolutePath !in files.map { it.absolutePath }) files.add(file)
        }
    }

    @FXML
    fun removeSelected() {
        val selected = fileListView.selectionModel.selectedItems.toList()
        files.removeAll(selected)
    }

    @FXML
    fun proceed() {
        setLoading(true)
        val filePaths = files.map { it.absolutePath }
        Thread {
            try {
                val loader = FXMLLoader(javaClass.getResource("/main.fxml"))
                val scene = Scene(loader.load(), 800.0, 600.0)
                scene.stylesheets.add(
                    javaClass.getResource("/style.css")?.toExternalForm()
                )
                val controller = loader.getController<Controller>()
                controller.runCollation(filePaths)
                Platform.runLater {
                    val stage = fileListView.scene.window as Stage
                    stage.title = "Выравнивание"
                    stage.scene = scene
                }
            } catch (e: Exception) {
                Platform.runLater {
                    setLoading(false)
                    val alert = Alert(Alert.AlertType.ERROR, e.localizedMessage, ButtonType.OK)
                    alert.headerText = "Ошибка при обработке файлов"
                    alert.showAndWait()
                }
            }
        }.start()
    }

    private fun setLoading(loading: Boolean) {
        progressBar.isVisible = loading
        progressBar.isManaged = loading
        addButton.isDisable = loading
        removeButton.isDisable = loading
        collateButton.isDisable = loading
    }
}
