package com.uni.events.view

import com.uni.events.di.AppContext
import com.uni.events.model.Event
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Parent
import javafx.scene.control.*
import javafx.scene.control.cell.PropertyValueFactory
import javafx.scene.layout.*
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import java.time.LocalDate
import java.time.LocalTime

class EventFormView(private val ctx: AppContext) {
    private val eventTable = TableView<Event>().apply {
        columnResizePolicy = TableView.CONSTRAINED_RESIZE_POLICY

        val idCol = TableColumn<Event, String>("ID").apply {
            cellValueFactory = PropertyValueFactory("id")
            prefWidth = 120.0
        }
        val titleCol = TableColumn<Event, String>("Title").apply {
            cellValueFactory = PropertyValueFactory("title")
            prefWidth = 180.0
        }
        val dateCol = TableColumn<Event, LocalDate>("Date").apply {
            cellValueFactory = PropertyValueFactory("date")
            prefWidth = 100.0
        }
        val startCol = TableColumn<Event, LocalTime>("Start").apply {
            cellValueFactory = PropertyValueFactory("startTime")
            prefWidth = 80.0
        }
        val endCol = TableColumn<Event, LocalTime>("End").apply {
            cellValueFactory = PropertyValueFactory("endTime")
            prefWidth = 80.0
        }
        val venueCol = TableColumn<Event, String>("Venue ID").apply {
            cellValueFactory = PropertyValueFactory("venueId")
            prefWidth = 120.0
        }
        val capCol = TableColumn<Event, Int>("Capacity").apply {
            cellValueFactory = PropertyValueFactory("capacity")
            prefWidth = 80.0
        }

        columns.addAll(idCol, titleCol, dateCol, startCol, endCol, venueCol, capCol)
    }

    private val statusBar = Label("Ready").apply {
        style = "-fx-background-color: #f8f9fa; -fx-padding: 8px; -fx-border-color: #dee2e6; " +
                "-fx-border-width: 1px 0 0 0; -fx-font-size: 12px;"
        maxWidth = Double.MAX_VALUE
    }

    private fun refreshTable() {
        val events = ctx.eventService.list()
        eventTable.items.clear()
        eventTable.items.addAll(events)
        statusBar.text = "Loaded ${events.size} event(s)"
    }

    val root: Parent = BorderPane().apply {
        padding = Insets(20.0)
        style = "-fx-background-color: #ffffff;"

        val pageTitle = Label("Event Management").apply {
            font = Font.font("System", FontWeight.BOLD, 18.0)
            style = "-fx-text-fill: #2c3e50;"
        }

        val title = TextField().apply {
            promptText = "Enter event title"
            prefWidth = 300.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }
        val date = DatePicker(LocalDate.now()).apply {
            prefWidth = 180.0
            style = "-fx-font-size: 13px;"
        }
        val start = TextField("10:00").apply {
            promptText = "HH:mm"
            prefWidth = 100.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }
        val end = TextField("11:00").apply {
            promptText = "HH:mm"
            prefWidth = 100.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        val venueCombo = ComboBox<String>().apply {
            promptText = "Select a venue"
            prefWidth = 350.0
            style = "-fx-font-size: 13px;"
        }

        val loadVenuesBtn = Button("⟳").apply {
            prefWidth = 35.0
            tooltip = Tooltip("Refresh venue list")
            style = "-fx-font-size: 13px; -fx-padding: 5px;"
            setOnAction {
                val venues = ctx.venueService.list()
                venueCombo.items.clear()
                venues.forEach { v ->
                    venueCombo.items.add("${v.name} (${v.id}) - Capacity: ${v.capacity}")
                }
                if (venues.isEmpty()) {
                    val alert = Alert(Alert.AlertType.WARNING)
                    alert.title = "No Venues"
                    alert.headerText = "No Venues Available"
                    alert.contentText = "Please create at least one venue in the Venues tab first."
                    alert.showAndWait()
                }
            }
        }

        val capacityField = TextField("50").apply {
            promptText = "Number"
            prefWidth = 100.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        val addBtn = Button("Add Event").apply {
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
                    val cap = capacityField.text.toIntOrNull()
                    if (cap == null) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid Capacity"
                        alert.contentText = "Capacity must be a valid number."
                        alert.showAndWait()
                        return@setOnAction
                    }

                    val startTime = try {
                        LocalTime.parse(start.text)
                    } catch (e: Exception) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid Start Time"
                        alert.contentText = "Start time must be in HH:mm format (e.g., 10:00)"
                        alert.showAndWait()
                        return@setOnAction
                    }

                    val endTime = try {
                        LocalTime.parse(end.text)
                    } catch (e: Exception) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid End Time"
                        alert.contentText = "End time must be in HH:mm format (e.g., 11:00)"
                        alert.showAndWait()
                        return@setOnAction
                    }

                    val selectedVenue = venueCombo.value
                    if (selectedVenue.isNullOrBlank()) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "No Venue Selected"
                        alert.contentText = "Please select a venue from the dropdown.\nClick the ⟳ button to load available venues."
                        alert.showAndWait()
                        return@setOnAction
                    }

                    // Extract venue ID from "VenueName (venueId) - Capacity: X" format
                    val venueIdExtracted = selectedVenue.substringAfter("(").substringBefore(")").trim()

                    val e = Event(
                        id = "e-" + System.currentTimeMillis(),
                        title = title.text,
                        date = date.value,
                        startTime = startTime,
                        endTime = endTime,
                        venueId = venueIdExtracted,
                        capacity = cap,
                        notes = null
                    )
                    ctx.eventService.create(e)
                    statusBar.text = "✅ Successfully added event: ${e.title}"
                    title.clear(); venueCombo.value = null; capacityField.text = "50"
                    refreshTable()
                    // Refresh venue dropdown in case new venues were added
                    val venues = ctx.venueService.list()
                    venueCombo.items.clear()
                    venues.forEach { v ->
                        venueCombo.items.add("${v.name} (${v.id}) - Capacity: ${v.capacity}")
                    }
                } catch (e: IllegalArgumentException) {
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Validation Error"
                    alert.headerText = "Event Validation Failed"
                    alert.contentText = e.message
                    alert.showAndWait()
                    statusBar.text = "❌ Validation error: ${e.message}"
                } catch (ex: Exception) {
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Error"
                    alert.headerText = "Failed to Add Event"
                    alert.contentText = ex.message
                    alert.showAndWait()
                    statusBar.text = "❌ Error: ${ex.message}"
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

            add(Label("Title:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 0)
            add(title, 1, 0, 2, 1)

            add(Label("Date:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 1)
            add(date, 1, 1)

            add(Label("Start Time:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 2)
            add(start, 1, 2)
            add(Label("End Time:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                padding = Insets(0.0, 0.0, 0.0, 15.0)
            }, 2, 2)
            add(end, 3, 2)

            add(Label("Venue:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 3)
            add(HBox(5.0, venueCombo, loadVenuesBtn), 1, 3, 3, 1)

            add(Label("Capacity:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 4)
            add(capacityField, 1, 4)
        }

        val buttonBox = HBox(10.0, addBtn, refreshBtn).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(10.0, 0.0, 10.0, 0.0)
        }

        val tableLabel = Label("All Events (click column headers to sort):").apply {
            style = "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #495057;"
            padding = Insets(10.0, 0.0, 5.0, 0.0)
        }

        top = VBox(10.0, pageTitle, Separator(), formGrid, buttonBox, tableLabel)
        center = eventTable
        bottom = statusBar

        // Auto-load venues and events on initialization
        val venues = ctx.venueService.list()
        venueCombo.items.clear()
        venues.forEach { v ->
            venueCombo.items.add("${v.name} (${v.id}) - Capacity: ${v.capacity}")
        }
        refreshTable()
    }
}
