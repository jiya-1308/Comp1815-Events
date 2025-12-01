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

class ParticipantFormView(private val ctx: AppContext) {
    private val participantTable = TableView<Participant>().apply {
        columnResizePolicy = TableView.CONSTRAINED_RESIZE_POLICY

        val idCol = TableColumn<Participant, String>("ID").apply {
            cellValueFactory = PropertyValueFactory("id")
            prefWidth = 150.0
        }
        val nameCol = TableColumn<Participant, String>("Name").apply {
            cellValueFactory = PropertyValueFactory("name")
            prefWidth = 250.0
        }
        val emailCol = TableColumn<Participant, String>("Email").apply {
            cellValueFactory = PropertyValueFactory("email")
            prefWidth = 250.0
        }

        columns.addAll(idCol, nameCol, emailCol)
    }

    private val statusBar = Label("Ready").apply {
        style = "-fx-background-color: #f8f9fa; -fx-padding: 8px; -fx-border-color: #dee2e6; " +
                "-fx-border-width: 1px 0 0 0; -fx-font-size: 12px;"
        maxWidth = Double.MAX_VALUE
    }

    private fun refreshTable() {
        val participants = ctx.participantRepo.listAll()
        participantTable.items.clear()
        participantTable.items.addAll(participants)
        statusBar.text = "Loaded ${participants.size} participant(s)"
    }

    val root: Parent = BorderPane().apply {
        padding = Insets(20.0)
        style = "-fx-background-color: #ffffff;"

        val title = Label("Participant Management").apply {
            font = Font.font("System", FontWeight.BOLD, 18.0)
            style = "-fx-text-fill: #2c3e50;"
        }

        val name = TextField().apply {
            promptText = "Enter participant name"
            prefWidth = 300.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }
        val email = TextField().apply {
            promptText = "Enter email address"
            prefWidth = 300.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        val addBtn = Button("Add Participant").apply {
            prefWidth = 140.0
            style = "-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 13px; " +
                    "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            setOnMouseEntered { style += "-fx-background-color: #218838;" }
            setOnMouseExited {
                style = "-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 13px; " +
                        "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            }
            setOnAction {
                try {
                    if (name.text.isBlank()) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid Name"
                        alert.contentText = "Name must not be blank."
                        alert.showAndWait()
                        return@setOnAction
                    }
                    if (email.text.isBlank()) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid Email"
                        alert.contentText = "Email must not be blank."
                        alert.showAndWait()
                        return@setOnAction
                    }
                    val p = Participant("p-" + System.currentTimeMillis(), name.text, email.text)
                    ctx.participantRepo.create(p)
                    statusBar.text = "✅ Successfully added participant: ${p.name}"
                    name.clear(); email.clear()
                    refreshTable()
                } catch (e: Exception) {
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Error"
                    alert.headerText = "Failed to Add Participant"
                    alert.contentText = e.message
                    alert.showAndWait()
                    statusBar.text = "❌ Error: ${e.message}"
                }
            }
        }

        val refreshBtn = Button("⟳ Refresh").apply {
            prefWidth = 100.0
            style = "-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 13px; " +
                    "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            setOnMouseEntered { style += "-fx-background-color: #5a6268;" }
            setOnMouseExited {
                style = "-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 13px; " +
                        "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            }
            setOnAction {
                refreshTable()
            }
        }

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

        val buttonBox = HBox(10.0, addBtn, refreshBtn).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(10.0, 0.0, 10.0, 0.0)
        }

        val tableLabel = Label("All Participants (click column headers to sort):").apply {
            style = "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #495057;"
            padding = Insets(10.0, 0.0, 5.0, 0.0)
        }

        top = VBox(10.0, title, Separator(), formGrid, buttonBox, tableLabel)
        center = participantTable
        bottom = statusBar

        // Load initial data
        refreshTable()
    }
}
