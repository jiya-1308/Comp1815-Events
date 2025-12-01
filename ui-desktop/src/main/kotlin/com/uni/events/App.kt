package com.uni.events

import javafx.application.Application
import javafx.scene.Scene
import javafx.stage.Stage
import com.uni.events.di.Wiring
import com.uni.events.view.MainView

class App : Application() {
    override fun start(stage: Stage) {
        val ctx = Wiring.make()
        val root = MainView(ctx)
        stage.title = "Events"
        stage.scene = Scene(root, 900.0, 600.0)
        stage.show()
    }
}

fun main() = Application.launch(App::class.java)
