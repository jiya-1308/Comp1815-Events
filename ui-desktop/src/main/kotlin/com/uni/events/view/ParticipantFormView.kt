package com.uni.events.view

import com.uni.events.di.AppContext
import com.uni.events.model.Participant
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Parent
import javafx.scene.control.*
import javafx.scene.control.cell.PropertyValueFactory
import javafx.scene.layout.*
import javafx.scene.text.Font
import javafx.scene.text.FontWeight

// View class responsible for the "Participants" tab UI
class ParticipantFormView(private val ctx: AppContext) {

    // Table that displays all participants (ID, Name, Email)
    private val participantTable = TableView<Participant>().apply {
        // Make columns resize to fill available width
        columnResizePolicy = TableView.CONSTRAINED_RESIZE_POLICY

        // Column to show Participant.id
        val idCol = TableColumn<Participant, String>("ID").apply {
            // PropertyValueFactory uses the property name "id" from Participant data class
            cellValueFactory = PropertyValueFactory("id")
            prefWidth = 150.0
        }

        // Column to show Participant.name
        val nameCol = TableColumn<Participant, String>("Name").apply {
            cellValueFactory = PropertyValueFactory("name")
            prefWidth = 250.0
        }

        // Column to show Participant.email
        val emailCol = TableColumn<Participant, String>("Email").apply {
            cellValueFactory = PropertyValueFactory("email")
            prefWidth = 250.0
        }

        // Add all columns to the table
        columns.addAll(idCol, nameCol, emailCol)
    }

    // Status bar at the bottom for feedback messages (e.g. Loaded X participants, errors, etc.)
    private val statusBar = Label("Ready").apply {
        style = "-fx-background-color: #f8f9fa; -fx-padding: 8px; -fx-border-color: #dee2e6; " +
                "-fx-border-width: 1px 0 0 0; -fx-font-size: 12px;"
        maxWidth = Double.MAX_VALUE
    }

    // Reloads all participants from the repository and updates the table
    private fun refreshTable() {
        val participants = ctx.participantRepo.listAll()   // Read all participants from JSON-backed repo
        participantTable.items.clear()
        participantTable.items.addAll(participants)
        statusBar.text = "Loaded ${participants.size} participant(s)"
    }

    // Root node for this view, used in the MainView tab
    val root: Parent = BorderPane().apply {
        padding = Insets(20.0)
        style = "-fx-background-color: #ffffff;"

        // Page title label
        val title = Label("Participant Management").apply {
            font = Font.font("System", FontWeight.BOLD, 18.0)
            style = "-fx-text-fill: #2c3e50;"
        }

        // Text field for participant name
        val name = TextField().apply {
            promptText = "Enter participant name"
            prefWidth = 300.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        // Text field for participant email
        val email = TextField().apply {
            promptText = "Enter email address"
            prefWidth = 300.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        // Button to add a new participant
        val addBtn = Button("Add Participant").apply {
            prefWidth = 140.0
            style = "-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 13px; " +
                    "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            // Hover style (darker green)
            setOnMouseEntered { style += "-fx-background-color: #218838;" }
            // Reset style on mouse exit
            setOnMouseExited {
                style = "-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 13px; " +
                        "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            }
            setOnAction {
                try {
                    // Basic validation: name must not be empty
                    if (name.text.isBlank()) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid Name"
                        alert.contentText = "Name must not be blank."
                        alert.showAndWait()
                        return@setOnAction
                    }
                    // Basic validation: email must not be empty
                    if (email.text.isBlank()) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid Email"
                        alert.contentText = "Email must not be blank."
                        alert.showAndWait()
                        return@setOnAction
                    }

                    // Create a new Participant object with a generated ID based on timestamp
                    val p = Participant("p-" + System.currentTimeMillis(), name.text, email.text)

                    // Persist the new participant via repository
                    ctx.participantRepo.create(p)

                    // Update status bar with success message
                    statusBar.text = "✅ Successfully added participant: ${p.name}"

                    // Clear form fields after successful save
                    name.clear(); email.clear()

                    // Reload table data to include the new participant
                    refreshTable()
                } catch (e: Exception) {
                    // Catch any unexpected error and show it to the user
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Error"
                    alert.headerText = "Failed to Add Participant"
                    alert.contentText = e.message
                    alert.showAndWait()
                    statusBar.text = "❌ Error: ${e.message}"
                }
            }
        }

        // Button to manually refresh the participant table
        val refreshBtn = Button("⟳ Refresh").apply {
            prefWidth = 100.0
            style = "-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 13px; " +
                    "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            // Hover style (darker grey)
            setOnMouseEntered { style += "-fx-background-color: #5a6268;" }
            // Reset style on mouse exit
            setOnMouseExited {
                style = "-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 13px; " +
                        "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            }
            setOnAction {
                // Reload data from repository into the table
                refreshTable()
            }
        }

        // Grid layout for the form fields (Name + Email labels and inputs)
        val formGrid = GridPane().apply {
            hgap = 15.0
            vgap = 12.0
            padding = Insets(15.0, 0.0, 15.0, 0.0)

            add(Label("Name:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 0)
            add(name, 1, 0)

            add(Label("Email:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 1)
            add(email, 1, 1)
        }

        // HBox that holds the buttons (Add + Refresh)
        val buttonBox = HBox(10.0, addBtn, refreshBtn).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(10.0, 0.0, 10.0, 0.0)
        }

        // Label displayed above the table
        val tableLabel = Label("All Participants (click column headers to sort):").apply {
            style = "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #495057;"
            padding = Insets(10.0, 0.0, 5.0, 0.0)
        }

        // Assemble the top section: title, separator, form, buttons, and table label
        top = VBox(10.0, title, Separator(), formGrid, buttonBox, tableLabel)

        // Center area shows the table of participants
        center = participantTable

        // Bottom area shows the status bar
        bottom = statusBar

        // Load initial participants when the view is created
        refreshTable()
    }
}
