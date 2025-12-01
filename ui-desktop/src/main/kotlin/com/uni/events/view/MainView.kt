package com.uni.events.view

import javafx.scene.control.*
import javafx.scene.layout.BorderPane
import com.uni.events.di.AppContext

class MainView(private val ctx: AppContext) : BorderPane() {
    init {
        val menuBar = MenuBar().apply {
            menus.add(Menu("File").apply {
                items.addAll(
                    MenuItem("Save All").apply {
                        setOnAction {
                            val alert = Alert(Alert.AlertType.INFORMATION)
                            alert.title = "Save All"
                            alert.headerText = "Data Saved"
                            alert.contentText = "All venues, events, and participants are automatically saved to:\n" +
                                    "• data/venues.json\n" +
                                    "• data/events.json\n" +
                                    "• data/participants.json\n\n" +
                                    "No manual save action required!"
                            alert.showAndWait()
                        }
                    },
                    MenuItem("Load All").apply {
                        setOnAction {
                            val alert = Alert(Alert.AlertType.INFORMATION)
                            alert.title = "Load All"
                            alert.headerText = "Data Loaded"
                            alert.contentText = "Data is automatically loaded from JSON files on startup.\n\n" +
                                    "Click 'List All' buttons in each tab to view loaded data."
                            alert.showAndWait()
                        }
                    },
                    SeparatorMenuItem(),
                    MenuItem("Exit").apply {
                        setOnAction {
                            javafx.application.Platform.exit()
                        }
                    }
                )
            })
            menus.add(Menu("Help").apply {
                items.add(MenuItem("About").apply {
                    setOnAction {
                        val alert = Alert(Alert.AlertType.INFORMATION)
                        alert.title = "About Events App"
                        alert.headerText = "Events Planning Application"
                        alert.contentText = "Version 1.0\n\n" +
                                "A multi-module Gradle project featuring:\n" +
                                "• Kotlin domain & services\n" +
                                "• JSON file persistence\n" +
                                "• Scala scheduling algorithms\n" +
                                "• JavaFX desktop UI\n\n" +
                                "Architecture: Hexagonal (Ports & Adapters)"
                        alert.showAndWait()
                    }
                })
            })
        }

        val tabs = TabPane().apply {
            tabs.addAll(
                Tab("Venues").apply { content = VenueFormView(ctx).root },
                Tab("Events").apply { content = EventFormView(ctx).root },
                Tab("Participants").apply { content = ParticipantFormView(ctx).root },
                Tab("Registration").apply { content = RegistrationView(ctx).root },
                Tab("Schedule").apply { content = ScheduleView(ctx).root }
            )
            tabClosingPolicy = TabPane.TabClosingPolicy.UNAVAILABLE
        }

        top = menuBar
        center = tabs
    }
}
