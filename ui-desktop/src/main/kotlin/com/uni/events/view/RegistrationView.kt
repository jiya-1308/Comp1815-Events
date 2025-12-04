package com.uni.events.view

import com.uni.events.di.AppContext
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Parent
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.scene.text.Font
import javafx.scene.text.FontWeight

// View for registering participants to events (IN-MEMORY ONLY)
class RegistrationView(private val ctx: AppContext) {

    // Output console-style TextArea to show registration results or errors
    private val output = TextArea().apply {
        isEditable = false
        prefRowCount = 12
        style = "-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 12px; " +
                "-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 4px; " +
                "-fx-background-radius: 4px;"
        isWrapText = true
    }

    // Root container for this view
    val root: Parent = BorderPane().apply {

        padding = Insets(20.0)
        style = "-fx-background-color: #ffffff;"

        // Page title
        val title = Label("Event Registration").apply {
            font = Font.font("System", FontWeight.BOLD, 18.0)
            style = "-fx-text-fill: #2c3e50;"
        }

        // Sub-heading (info message)
        val infoLabel = Label("Register participants to events (in-memory only)").apply {
            style = "-fx-font-size: 12px; -fx-text-fill: #6c757d; -fx-font-style: italic;"
            padding = Insets(5.0, 0.0, 10.0, 0.0)
        }

        // Dropdown for selecting an event
        val eventCombo = ComboBox<String>().apply {
            promptText = "Select an event"
            prefWidth = 350.0
            style = "-fx-font-size: 13px;"
        }

        // Button to reload events
        val loadEventsBtn = Button("⟳").apply {
            prefWidth = 35.0
            tooltip = Tooltip("Refresh event list")
            style = "-fx-font-size: 13px; -fx-padding: 5px;"
            setOnAction {
                // Load events from eventService
                val events = ctx.eventService.list()
                eventCombo.items.clear()
                events.forEach { e ->
                    // Display format: Title (ID) - Date
                    eventCombo.items.add("${e.title} (${e.id}) - ${e.date}")
                }

                // If no events exist, warn the user
                if (events.isEmpty()) {
                    val alert = Alert(Alert.AlertType.WARNING)
                    alert.title = "No Events"
                    alert.headerText = "No Events Available"
                    alert.contentText = "Please create at least one event in the Events tab first."
                    alert.showAndWait()
                }
            }
        }

        // Dropdown for selecting a participant
        val participantCombo = ComboBox<String>().apply {
            promptText = "Select a participant"
            prefWidth = 350.0
            style = "-fx-font-size: 13px;"
        }

        // Button to reload participants
        val loadParticipantsBtn = Button("⟳").apply {
            prefWidth = 35.0
            tooltip = Tooltip("Refresh participant list")
            style = "-fx-font-size: 13px; -fx-padding: 5px;"
            setOnAction {
                // Load participants from repository
                val participants = ctx.participantRepo.listAll()
                participantCombo.items.clear()
                participants.forEach { p ->
                    // Display format: Name (ID) - Email
                    participantCombo.items.add("${p.name} (${p.id}) - ${p.email}")
                }

                // If no participants exist, warn user
                if (participants.isEmpty()) {
                    val alert = Alert(Alert.AlertType.WARNING)
                    alert.title = "No Participants"
                    alert.headerText = "No Participants Available"
                    alert.contentText = "Please create at least one participant in the Participants tab first."
                    alert.showAndWait()
                }
            }
        }

        // Button to register selected participant to selected event
        val btn = Button("Register").apply {
            prefWidth = 140.0
            style = "-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-size: 13px; " +
                    "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"

            // Hover effect
            setOnMouseEntered { style += "-fx-background-color: #138496;" }
            setOnMouseExited {
                style = "-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-size: 13px; " +
                        "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            }

            setOnAction {
                try {
                    // Validate event selection
                    val selectedEvent = eventCombo.value
                    if (selectedEvent.isNullOrBlank()) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "No Event Selected"
                        alert.contentText = "Please select an event from the dropdown.\nClick the ⟳ button to load available events."
                        alert.showAndWait()
                        return@setOnAction
                    }

                    // Validate participant selection
                    val selectedParticipant = participantCombo.value
                    if (selectedParticipant.isNullOrBlank()) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "No Participant Selected"
                        alert.contentText = "Please select a participant from the dropdown.\nClick the ⟳ button to load available participants."
                        alert.showAndWait()
                        return@setOnAction
                    }

                    // Extract event ID from "Name (ID) - something"
                    val eventIdExtracted = selectedEvent.substringAfter("(").substringBefore(")").trim()

                    // Extract participant ID from "Name (ID) - something"
                    val participantIdExtracted = selectedParticipant.substringAfter("(").substringBefore(")").trim()

                    // Perform registration (stored in-memory)
                    ctx.registrationService.register(eventIdExtracted, participantIdExtracted)

                    // Get total registered count
                    val count = ctx.registrationService.registeredCount(eventIdExtracted)

                    // Get event to show capacity
                    val event = ctx.eventService.find(eventIdExtracted)

                    // Display success message in output panel
                    output.text =
                        "✅ REGISTRATION SUCCESSFUL\n\n" +
                                "Participant: ${selectedParticipant.substringBefore("(").trim()}\n" +
                                "Event: ${selectedEvent.substringBefore("(").trim()}\n\n" +
                                "Current Registrations: $count / ${event?.capacity ?: "?"}\n\n" +
                                "⚠️  NOTE: Registrations are stored in-memory only\n" +
                                "and will be lost when the application restarts."

                    // Reset dropdown fields
                    eventCombo.value = null
                    participantCombo.value = null

                } catch (e: IllegalArgumentException) {
                    // Specific validation error
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Registration Failed"
                    alert.headerText = "Cannot Register Participant"
                    alert.contentText = e.message
                    alert.showAndWait()
                } catch (e: IllegalStateException) {
                    // Capacity errors or invalid state
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Registration Failed"
                    alert.headerText = "Cannot Register Participant"
                    alert.contentText = e.message
                    alert.showAndWait()
                } catch (e: Exception) {
                    // Unexpected error
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Error"
                    alert.headerText = "Registration Error"
                    alert.contentText = e.message
                    alert.showAndWait()
                }
            }
        }

        // Grid layout containing the Event + Participant fields
        val formGrid = GridPane().apply {
            hgap = 15.0
            vgap = 12.0
            padding = Insets(5.0, 0.0, 15.0, 0.0)

            add(Label("Event:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 100.0
            }, 0, 0)
            add(HBox(5.0, eventCombo, loadEventsBtn), 1, 0)

            add(Label("Participant:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 100.0
            }, 0, 1)
            add(HBox(5.0, participantCombo, loadParticipantsBtn), 1, 1)
        }

        // Container for Register button
        val buttonBox = HBox(10.0, btn).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(10.0, 0.0, 15.0, 0.0)
        }

        // Label above output console
        val outputLabel = Label("Output:").apply {
            style = "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #495057;"
            padding = Insets(10.0, 0.0, 5.0, 0.0)
        }

        // Assemble top section
        top = VBox(15.0, title, infoLabel, Separator(), formGrid, buttonBox, outputLabel)

        // Center area displays output text console
        center = output

        // -------- Load initial dropdown data on screen load --------

        val events = ctx.eventService.list()
        eventCombo.items.clear()
        events.forEach { e ->
            eventCombo.items.add("${e.title} (${e.id}) - ${e.date}")
        }

        val participants = ctx.participantRepo.listAll()
        participantCombo.items.clear()
        participants.forEach { p ->
            participantCombo.items.add("${p.name} (${p.id}) - ${p.email}")
        }
    }
}
