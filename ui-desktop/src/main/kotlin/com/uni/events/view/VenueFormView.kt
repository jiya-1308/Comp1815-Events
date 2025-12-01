package com.uni.events.view

import com.uni.events.di.AppContext
import com.uni.events.model.Venue
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Parent
import javafx.scene.control.*
import javafx.scene.control.cell.PropertyValueFactory
import javafx.scene.layout.*
import javafx.scene.text.Font
import javafx.scene.text.FontWeight

class VenueFormView(private val ctx: AppContext) {
    private val venueTable = TableView<Venue>().apply {
        columnResizePolicy = TableView.CONSTRAINED_RESIZE_POLICY

        val idCol = TableColumn<Venue, String>("ID").apply {
            cellValueFactory = PropertyValueFactory("id")
            prefWidth = 150.0
        }
        val nameCol = TableColumn<Venue, String>("Name").apply {
            cellValueFactory = PropertyValueFactory("name")
            prefWidth = 200.0
        }
        val locationCol = TableColumn<Venue, String>("Location").apply {
            cellValueFactory = PropertyValueFactory("location")
            prefWidth = 200.0
        }
        val capacityCol = TableColumn<Venue, Int>("Capacity").apply {
            cellValueFactory = PropertyValueFactory("capacity")
            prefWidth = 100.0
        }

        columns.addAll(idCol, nameCol, locationCol, capacityCol)
    }

    private val statusBar = Label("Ready").apply {
        style = "-fx-background-color: #f8f9fa; -fx-padding: 8px; -fx-border-color: #dee2e6; " +
                "-fx-border-width: 1px 0 0 0; -fx-font-size: 12px;"
        maxWidth = Double.MAX_VALUE
    }

    private fun refreshTable() {
        val venues = ctx.venueService.list()
        venueTable.items.clear()
        venueTable.items.addAll(venues)
        statusBar.text = "Loaded ${venues.size} venue(s)"
    }

    val root: Parent = BorderPane().apply {
        padding = Insets(20.0)
        style = "-fx-background-color: #ffffff;"

        val title = Label("Venue Management").apply {
            font = Font.font("System", FontWeight.BOLD, 18.0)
            style = "-fx-text-fill: #2c3e50;"
        }

        val name = TextField().apply {
            promptText = "Enter venue name"
            prefWidth = 300.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }
        val location = TextField().apply {
            promptText = "Enter location"
            prefWidth = 300.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }
        val capacity = TextField().apply {
            promptText = "Enter capacity (number)"
            prefWidth = 150.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        val addBtn = Button("Add Venue").apply {
            prefWidth = 120.0
            style = "-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 13px; " +
                    "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            setOnMouseEntered { style += "-fx-background-color: #218838;" }
            setOnMouseExited {
                style = "-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 13px; " +
                        "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            }
            setOnAction {
                try {
                    val cap = capacity.text.toIntOrNull()
                    if (cap == null) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid Capacity"
                        alert.contentText = "Capacity must be a valid number."
                        alert.showAndWait()
                        return@setOnAction
                    }
                    val v = Venue(
                        id = "v-" + System.currentTimeMillis(),
                        name = name.text,
                        capacity = cap,
                        location = location.text
                    )
                    ctx.venueService.create(v)
                    statusBar.text = "✅ Successfully added venue: ${v.name}"
                    name.clear(); location.clear(); capacity.clear()
                    refreshTable()
                } catch (e: IllegalArgumentException) {
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Validation Error"
                    alert.headerText = "Venue Validation Failed"
                    alert.contentText = e.message
                    alert.showAndWait()
                    statusBar.text = "❌ Validation error: ${e.message}"
                } catch (e: Exception) {
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Error"
                    alert.headerText = "Failed to Add Venue"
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

            add(Label("Location:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 1)
            add(location, 1, 1)

            add(Label("Capacity:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 2)
            add(capacity, 1, 2)
        }

        val buttonBox = HBox(10.0, addBtn, refreshBtn).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(10.0, 0.0, 10.0, 0.0)
        }

        val tableLabel = Label("All Venues (click column headers to sort):").apply {
            style = "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #495057;"
            padding = Insets(10.0, 0.0, 5.0, 0.0)
        }

        top = VBox(10.0, title, Separator(), formGrid, buttonBox, tableLabel)
        center = venueTable
        bottom = statusBar

        // Load initial data
        refreshTable()
    }
}
