package com.uni.events.view

import com.uni.events.di.AppContext
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Parent
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import java.time.ZonedDateTime

class ScheduleView(private val ctx: AppContext) {
    private val output = TextArea().apply {
        isEditable = false
        prefRowCount = 14
        style = "-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 12px; " +
                "-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 4px; " +
                "-fx-background-radius: 4px;"
        isWrapText = true
    }

    val root: Parent = BorderPane().apply {
        padding = Insets(20.0)
        style = "-fx-background-color: #ffffff;"

        val title = Label("Scheduling (Scala Algorithms)").apply {
            font = Font.font("System", FontWeight.BOLD, 18.0)
            style = "-fx-text-fill: #2c3e50;"
        }

        val infoLabel = Label("Powered by Scala scheduling algorithms - results are display-only").apply {
            style = "-fx-font-size: 12px; -fx-text-fill: #6c757d; -fx-font-style: italic;"
            padding = Insets(5.0, 0.0, 10.0, 0.0)
        }

        val size = TextField("50").apply {
            promptText = "Planned size (number)"
            prefWidth = 150.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }
        val earliest = TextField(ZonedDateTime.now().toString()).apply {
            promptText = "ZonedDateTime"
            prefWidth = 350.0
            style = "-fx-font-size: 13px; -fx-padding: 8px;"
        }

        val findBtn = Button("Find First Slot").apply {
            prefWidth = 140.0
            style = "-fx-background-color: #6610f2; -fx-text-fill: white; -fx-font-size: 13px; " +
                    "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            setOnMouseEntered { style += "-fx-background-color: #520dc2;" }
            setOnMouseExited {
                style = "-fx-background-color: #6610f2; -fx-text-fill: white; -fx-font-size: 13px; " +
                        "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            }
            setOnAction {
                try {
                    val planned = size.text.toIntOrNull()
                    if (planned == null) {
                        output.text = "❌ ERROR\n\nPlanned size must be a valid number"
                        return@setOnAction
                    }
                    val whenZdt = try {
                        ZonedDateTime.parse(earliest.text)
                    } catch (e: Exception) {
                        output.text = "⚠️  WARNING\n\nInvalid date-time format. Using current time instead.\n\n"
                        ZonedDateTime.now()
                    }

                    output.text = "🔍 SEARCHING FOR AVAILABLE SLOT\n\n" +
                        "Planned size: $planned\n" +
                        "Earliest start: $whenZdt\n\n" +
                        "${"─".repeat(50)}\n\n"

                    val res = ctx.schedulingService.findFirstSlot(planned, whenZdt)
                    output.text += if (res != null) {
                        "✅ SLOT FOUND!\n\n" +
                        "Venue ID: ${res.first}\n" +
                        "Available at: ${res.second}\n\n" +
                        "You can use this venue and time for scheduling."
                    } else {
                        "❌ NO SLOT AVAILABLE\n\n" +
                        "All venues may be too small for the planned size,\n" +
                        "or already booked at the requested time."
                    }
                } catch (e: Exception) {
                    output.text = "❌ ERROR\n\n${e.message}"
                }
            }
        }

        val autoBtn = Button("Auto-Schedule").apply {
            prefWidth = 140.0
            style = "-fx-background-color: #fd7e14; -fx-text-fill: white; -fx-font-size: 13px; " +
                    "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            setOnMouseEntered { style += "-fx-background-color: #e8590c;" }
            setOnMouseExited {
                style = "-fx-background-color: #fd7e14; -fx-text-fill: white; -fx-font-size: 13px; " +
                        "-fx-padding: 10px 20px; -fx-background-radius: 4px; -fx-cursor: hand;"
            }
            setOnAction {
                try {
                    val plan = ctx.schedulingService.buildSchedule()
                    if (plan.isEmpty()) {
                        output.text = "ℹ️  NO EVENTS TO SCHEDULE\n\n" +
                                "Add some events in the Events tab first,\n" +
                                "then come back to generate a schedule."
                    } else {
                        output.text = "📅 AUTO-GENERATED SCHEDULE (${plan.size} events)\n\n" +
                            plan.joinToString("\n${"─".repeat(50)}\n") {
                                "Event: ${it.eventId}\n" +
                                "Venue: ${it.venueId}\n" +
                                "Start: ${it.startDateTime}\n" +
                                "End: ${it.endDateTime}"
                            } +
                            "\n${"─".repeat(50)}\n\n" +
                            "⚠️  This schedule is display-only and not persisted.\n" +
                            "Results are generated by Scala algorithms."
                    }
                } catch (e: Exception) {
                    output.text = "❌ ERROR GENERATING SCHEDULE\n\n${e.message}"
                }
            }
        }

        val formGrid = GridPane().apply {
            hgap = 15.0
            vgap = 12.0
            padding = Insets(5.0, 0.0, 15.0, 0.0)

            add(Label("Planned Size:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 100.0
            }, 0, 0)
            add(size, 1, 0)

            add(Label("Earliest Start:").apply {
                style = "-fx-font-weight: bold; -fx-font-size: 13px;"
                minWidth = 100.0
            }, 0, 1)
            add(earliest, 1, 1)
        }

        val buttonBox = HBox(10.0, findBtn, autoBtn).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(10.0, 0.0, 15.0, 0.0)
        }

        val outputLabel = Label("Output:").apply {
            style = "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #495057;"
            padding = Insets(10.0, 0.0, 5.0, 0.0)
        }

        top = VBox(15.0, title, infoLabel, Separator(), formGrid, buttonBox, outputLabel)
        center = output
    }
}
