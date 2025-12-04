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

/**
 * EventFormView
 *  - JavaFX screen for creating new events
 *  - Shows a form at the top and a table of all events at the bottom
 *  - Uses services from AppContext (eventService, venueService)
 */
class EventFormView(private val ctx: AppContext) {

    // Table that displays all existing events
    private val eventTable = TableView<Event>().apply {
        // Makes columns auto-resize to fill the table width
        columnResizePolicy = TableView.CONSTRAINED_RESIZE_POLICY

        // Column for event ID
        val idCol = TableColumn<Event, String>("ID").apply {
            // Property name must match Event.id
            cellValueFactory = PropertyValueFactory("id")
            prefWidth = 120.0
        }

        // Column for event title
        val titleCol = TableColumn<Event, String>("Title").apply {
            cellValueFactory = PropertyValueFactory("title")
            prefWidth = 180.0
        }

        // Column for event date
        val dateCol = TableColumn<Event, LocalDate>("Date").apply {
            cellValueFactory = PropertyValueFactory("date")
            prefWidth = 100.0
        }

        // Column for start time
        val startCol = TableColumn<Event, LocalTime>("Start").apply {
            cellValueFactory = PropertyValueFactory("startTime")
            prefWidth = 80.0
        }

        // Column for end time
        val endCol = TableColumn<Event, LocalTime>("End").apply {
            cellValueFactory = PropertyValueFactory("endTime")
            prefWidth = 80.0
        }

        // Column for venue ID (not the name, just ID)
        val venueCol = TableColumn<Event, String>("Venue ID").apply {
            cellValueFactory = PropertyValueFactory("venueId")
            prefWidth = 120.0
        }

        // Column for capacity
        val capCol = TableColumn<Event, Int>("Capacity").apply {
            cellValueFactory = PropertyValueFactory("capacity")
            prefWidth = 80.0
        }

        // Add all columns to the table
        columns.addAll(idCol, titleCol, dateCol, startCol, endCol, venueCol, capCol)
    }

    // Simple status bar at the bottom to show messages
    private val statusBar = Label("Ready").apply {
        style = "-fx-background-color: #f8f9fa; -fx-padding: 8px; " +
                "-fx-border-color: #dee2e6; -fx-border-width: 1px 0 0 0; " +
                "-fx-font-size: 12px;"
        maxWidth = Double.MAX_VALUE
    }

    /**
     * Reload events from eventService and update the table.
     * Also updates the status bar with how many events were loaded.
     */
    private fun refreshTable() {
        val events = ctx.eventService.list()
        eventTable.items.clear()
        eventTable.items.addAll(events)
        statusBar.text = "Loaded ${events.size} event(s)"
    }

    // Root node that this view exposes to the rest of the app
    val root: Parent = BorderPane().apply {
        padding = Insets(20.0)
        style = "-fx-background-color: #ffffff;"

        // Page title label
        val pageTitle = Label("Event Management").apply {
            font = Font.font("System", FontWeight.BOLD, 18.0)
            style = "-fx-text-fill: #2c3e50;"
        }

        // Text field for event title
        val title = TextField().apply {
            promptText = "Enter event title"
            prefWidth = 300.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        // Date picker for event date (default is today)
        val date = DatePicker(LocalDate.now()).apply {
            prefWidth = 180.0
            style = "-fx-font-size: 13px;"
        }

        // Text field for start time (simple HH:mm format)
        val start = TextField("10:00").apply {
            promptText = "HH:mm"
            prefWidth = 100.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        // Text field for end time
        val end = TextField("11:00").apply {
            promptText = "HH:mm"
            prefWidth = 100.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        // Drop-down to select a venue (values are loaded from venueService)
        val venueCombo = ComboBox<String>().apply {
            promptText = "Select a venue"
            prefWidth = 350.0
            style = "-fx-font-size: 13px;"
        }

        // Button to reload the venue list from venueService
        val loadVenuesBtn = Button("⟳").apply {
            prefWidth = 35.0
            tooltip = Tooltip("Refresh venue list")
            style = "-fx-font-size: 13px; -fx-padding: 5px;"

            setOnAction {
                // Load venues and populate the combo box
                val venues = ctx.venueService.list()
                venueCombo.items.clear()

                venues.forEach { v ->
                    // Display format: "Name (id) - Capacity: X"
                    venueCombo.items.add("${v.name} (${v.id}) - Capacity: ${v.capacity}")
                }

                // If there are no venues, show a warning popup
                if (venues.isEmpty()) {
                    val alert = Alert(Alert.AlertType.WARNING)
                    alert.title = "No Venues"
                    alert.headerText = "No Venues Available"
                    alert.contentText =
                        "Please create at least one venue in the Venues tab first."
                    alert.showAndWait()
                }
            }
        }

        // Text field for capacity as a number
        val capacityField = TextField("50").apply {
            promptText = "Number"
            prefWidth = 100.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        // Button to add a new event using the form fields
        val addBtn = Button("Add Event").apply {
            prefWidth = 120.0
            style = "-fx-background-color: #28a745; -fx-text-fill: white; " +
                    "-fx-font-size: 13px; -fx-padding: 10px 20px; " +
                    "-fx-background-radius: 4px; -fx-cursor: hand;"

            // Hover effect: darker green
            setOnMouseEntered { style += "-fx-background-color: #218838;" }
            setOnMouseExited {
                style =
                    "-fx-background-color: #28a745; -fx-text-fill: white; " +
                            "-fx-font-size: 13px; -fx-padding: 10px 20px; " +
                            "-fx-background-radius: 4px; -fx-cursor: hand;"
            }

            setOnAction {
                try {
                    // Validate capacity is a number
                    val cap = capacityField.text.toIntOrNull()
                    if (cap == null) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid Capacity"
                        alert.contentText = "Capacity must be a valid number."
                        alert.showAndWait()
                        return@setOnAction
                    }

                    // Parse start time string to LocalTime
                    val startTime = try {
                        LocalTime.parse(start.text)
                    } catch (e: Exception) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid Start Time"
                        alert.contentText =
                            "Start time must be in HH:mm format (e.g., 10:00)"
                        alert.showAndWait()
                        return@setOnAction
                    }

                    // Parse end time string to LocalTime
                    val endTime = try {
                        LocalTime.parse(end.text)
                    } catch (e: Exception) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "Invalid End Time"
                        alert.contentText =
                            "End time must be in HH:mm format (e.g., 11:00)"
                        alert.showAndWait()
                        return@setOnAction
                    }

                    // Ensure a venue is selected
                    val selectedVenue = venueCombo.value
                    if (selectedVenue.isNullOrBlank()) {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Validation Error"
                        alert.headerText = "No Venue Selected"
                        alert.contentText =
                            "Please select a venue from the dropdown.\n" +
                                    "Click the ⟳ button to load available venues."
                        alert.showAndWait()
                        return@setOnAction
                    }

                    // Extract venue ID from "Name (id) - Capacity: X"
                    val venueIdExtracted =
                        selectedVenue.substringAfter("(").substringBefore(")").trim()

                    // Create a new Event object
                    val e = Event(
                        id = "e-" + System.currentTimeMillis(), // simple unique ID using timestamp
                        title = title.text,
                        date = date.value,
                        startTime = startTime,
                        endTime = endTime,
                        venueId = venueIdExtracted,
                        capacity = cap,
                        notes = null
                    )

                    // Save the event using eventService
                    ctx.eventService.create(e)

                    // Update status bar and reset some form fields
                    statusBar.text = "✅ Successfully added event: ${e.title}"
                    title.clear()
                    venueCombo.value = null
                    capacityField.text = "50"

                    // Refresh event table to show the new event
                    refreshTable()

                    // Also refresh venue dropdown in case venues changed elsewhere
                    val venues = ctx.venueService.list()
                    venueCombo.items.clear()
                    venues.forEach { v ->
                        venueCombo.items.add("${v.name} (${v.id}) - Capacity: ${v.capacity}")
                    }
                } catch (e: IllegalArgumentException) {
                    // Handles validation errors thrown by Event or services
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Validation Error"
                    alert.headerText = "Event Validation Failed"
                    alert.contentText = e.message
                    alert.showAndWait()
                    statusBar.text = "❌ Validation error: ${e.message}"
                } catch (ex: Exception) {
                    // Generic error handler for unexpected exceptions
                    val alert = Alert(Alert.AlertType.ERROR)
                    alert.title = "Error"
                    alert.headerText = "Failed to Add Event"
                    alert.contentText = ex.message
                    alert.showAndWait()
                    statusBar.text = "❌ Error: ${ex.message}"
                }
            }
        }

        // Button to manually refresh the event table
        val refreshBtn = Button("⟳ Refresh").apply {
            prefWidth = 100.0
            style = "-fx-background-color: #6c757d; -fx-text-fill: white; " +
                    "-fx-font-size: 13px; -fx-padding: 10px 20px; " +
                    "-fx-background-radius: 4px; -fx-cursor: hand;"

            // Hover effect: darker grey
            setOnMouseEntered { style += "-fx-background-color: #5a6268;" }
            setOnMouseExited {
                style =
                    "-fx-background-color: #6c757d; -fx-text-fill: white; " +
                            "-fx-font-size: 13px; -fx-padding: 10px 20px; " +
                            "-fx-background-radius: 4px; -fx-cursor: hand;"
            }
            setOnAction {
                // Just reload events from the service
                refreshTable()
            }
        }

        // Grid layout for the form fields
        val formGrid = GridPane().apply {
            hgap = 15.0
            vgap = 12.0
            padding = Insets(15.0, 0.0, 15.0, 0.0)

            // Row 0: Title
            add(Label("Title:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 0)
            add(title, 1, 0, 2, 1)

            // Row 1: Date
            add(Label("Date:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 1)
            add(date, 1, 1)

            // Row 2: Start + End time in same row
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

            // Row 3: Venue combo + refresh button in an HBox
            add(Label("Venue:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 3)
            add(HBox(5.0, venueCombo, loadVenuesBtn), 1, 3, 3, 1)

            // Row 4: Capacity
            add(Label("Capacity:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 80.0
            }, 0, 4)
            add(capacityField, 1, 4)
        }

        // HBox for action buttons (Add + Refresh)
        val buttonBox = HBox(10.0, addBtn, refreshBtn).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(10.0, 0.0, 10.0, 0.0)
        }

        // Label above the table
        val tableLabel = Label("All Events (click column headers to sort):").apply {
            style =
                "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #495057;"
            padding = Insets(10.0, 0.0, 5.0, 0.0)
        }

        // Layout the screen regions: top (form), center (table), bottom (status bar)
        top = VBox(10.0, pageTitle, Separator(), formGrid, buttonBox, tableLabel)
        center = eventTable
        bottom = statusBar

        // --- Initial data loading when the view is created ---

        // Load venues into the combo box at startup
        val venues = ctx.venueService.list()
        venueCombo.items.clear()
        venues.forEach { v ->
            venueCombo.items.add("${v.name} (${v.id}) - Capacity: ${v.capacity}")
        }

        // Load events into the table at startup
        refreshTable()
    }
}

