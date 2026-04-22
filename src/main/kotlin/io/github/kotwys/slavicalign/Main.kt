package io.github.kotwys.slavicalign

import javafx.application.Application
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.stage.Stage

class MainApp : Application() {
    override fun start(stage: Stage?) {
        val fxmlLoader = FXMLLoader(javaClass.getResource("/select_files.fxml"))
        val scene = Scene(fxmlLoader.load(), 500.0, 400.0)
        scene.stylesheets.add(
            javaClass.getResource("/style.css")?.toExternalForm()
        )

        if (stage != null) {
            stage.title = "Выбор файлов"
            stage.scene = scene
            stage.show()
        }
    }
}

fun main(args: Array<String>) {
    Application.launch(MainApp::class.java)
}
