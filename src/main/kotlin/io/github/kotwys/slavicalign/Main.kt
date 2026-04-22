package io.github.kotwys.slavicalign

import javafx.application.Application
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.stage.Stage

class MainApp : Application() {
    override fun start(stage: Stage?) {
        val fxmlLoader = FXMLLoader(javaClass.getResource("/main.fxml"))
        val scene = Scene(fxmlLoader.load(), 800.0, 600.0)
        scene.stylesheets.add(
            javaClass.getResource("/style.css")?.toExternalForm()
        )

        if (stage != null) {
            stage.title = "Collation"
            stage.scene = scene
            stage.show()
        }
    }
}

fun main(args: Array<String>) {
    Application.launch(MainApp::class.java)
}
