package com.uni.events.view

import javafx.scene.control.*
import javafx.scene.layout.BorderPane
import com.uni.events.di.AppContext

/**
 * MainView
 * --------
 * This is the primary JavaFX layout of the Events Planning Application.
 * It contains:
 *  • A top menu bar (File, Help)
 *  • A center TabPane with all major screens (Venues, Events, Participants, Registration, Schedule)
 *
 * The MainView acts as the "container" UI where all feature modules
 * are displayed inside tabs.
 */
class MainView(private val ctx: AppContext) : BorderPane() {

    init {

        /**
         * ===============================
         *         MENU BAR (TOP)
         * ===============================
         */
        val menuBar = MenuBar().apply {

            // ----------- FILE MENU -----------
            menus.add(Menu("File").apply {
                items.addAll(

                    // "Save All" – shows info that saving is automatic
                    MenuItem("Save All").apply {
                        setOnAction {
                            val alert = Alert(Alert.AlertType.INFORMATION)
                            alert.title = "Save All"
                            alert.headerText = "Data Saved"
                            alert.contentText =
                                "All venues, events, and participants are automatically saved to:\n" +
                                        "• data/venues.json\n" +
                                        "• data/events.json\n" +
                                        "• data/participants.json\n\n" +
                                        "No manual save action required!"
                            alert.showAndWait()
                        }
                    },

                    // "Load All" – shows info that loading is automatic
                    MenuItem("Load All").apply {
                        setOnAction {
                            val alert = Alert(Alert.AlertType.INFORMATION)
                            alert.title = "Load All"
                            alert.headerText = "Data Loaded"
                            alert.contentText =
                                "Data is automatically loaded from JSON files on startup.\n\n" +
                                        "Click 'List All' buttons in each tab to view loaded data."
                            alert.showAndWait()
                        }
                    },

                    // Separator line
                    SeparatorMenuItem(),

                    // Exit the application
                    MenuItem("Exit").apply {
                        setOnAction {
                            javafx.application.Platform.exit()
                        }
                    }
                )
            })

            // ----------- HELP MENU -----------
            menus.add(Menu("Help").apply {
                items.add(
                    MenuItem("About").apply {
                        setOnAction {
                            val alert = Alert(Alert.AlertType.INFORMATION)
                            alert.title = "About Events App"
                            alert.headerText = "Events Planning Application"
                            alert.contentText =
                                "Version 1.0\n\n" +
                                        "A multi-module Gradle project featuring:\n" +
                                        "• Kotlin domain & services\n" +
                                        "• JSON file persistence\n" +
                                        "• Scala scheduling algorithms\n" +
                                        "• JavaFX desktop UI\n\n" +
                                        "Architecture: Hexagonal (Ports & Adapters)"
                            alert.showAndWait()
                        }
                    }
                )
            })
        }


        /**
         * ===============================
         *            TAB PANE
         * ===============================
         * Contains all application features.
         * Each feature is a separate view class.
         */
        val tabs = TabPane().apply {
            tabs.addAll(

                // Tab 1 – Venue management screen
                Tab("Venues").apply {
                    content = VenueFormView(ctx).root
                },

                // Tab 2 – Event creation & event list
                Tab("Events").apply {
                    content = EventFormView(ctx).root
                },

                // Tab 3 – Participant management
                Tab("Participants").apply {
                    content = ParticipantFormView(ctx).root
                },

                // Tab 4 – Register participant to an event
                Tab("Registration").apply {
                    content = RegistrationView(ctx).root
                },

                // Tab 5 – Scala-based scheduling screen
                Tab("Schedule").apply {
                    content = ScheduleView(ctx).root
                }
            )

            // Prevent user from closing tabs
            tabClosingPolicy = TabPane.TabClosingPolicy.UNAVAILABLE
        }


        /**
         * ===============================
         *         LAYOUT STRUCTURE
         * ===============================
         */
        top = menuBar       // Menu bar at top
        center = tabs       // Tabs in the center
    }
}
