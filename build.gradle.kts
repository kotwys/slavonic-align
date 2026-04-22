plugins {
    alias(libs.plugins.kotlin.jvm)
    id("org.openjfx.javafxplugin") version "0.1.0"
    application
    id("org.beryx.runtime") version "2.0.1"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))
    implementation("eu.interedition:collatex-tools:1.7.1")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

javafx {
    version = "17.0.10"
    modules("javafx.controls", "javafx.fxml")
}

application {
    mainClass.set("io.github.kotwys.slavicalign.MainKt")
}

runtime {
    options.set(listOf(
        "--strip-debug",
        "--compress", "2",
        "--no-header-files",
        "--no-man-pages",
    ))

    launcher {
        noConsole = true
    }
}
