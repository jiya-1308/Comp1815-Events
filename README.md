# COMP1815 Event Planning Application (Kotlin + Scala)

This repository contains the *Event Planning Application* developed for the COMP1815 – JVM Programming Languages module. It is a *multi-module Gradle project* built using Kotlin for core application logic, GUI, and JSON persistence, and Scala for functional algorithms such as Slot Finding and basic Event Scheduling.

---

## 📦 Project Structure

comp1815-events/
│
├── build.gradle.kts # Root Gradle build
├── settings.gradle.kts # Declares all submodules
│
├── domain/ # Kotlin domain models
│ └── src/main/kotlin/... # Event, Venue, Participant, Managers
│
├── persistence/ # Kotlin JSON storage module
│ └── src/main/kotlin/... # PersistenceService + JSON implementation
│
├── ui-desktop/ # Kotlin desktop GUI
│ └── src/main/kotlin/... # Swing/JavaFX GUI screens
│
├── algorithms-scala/ # Scala functional algorithms
│ └── src/main/scala/... # Slot Finder + basic Scheduler
│
├── data/ # JSON data files
│
├── gradle/ # Wrapper
├── gradlew
└── gradlew.bat

markdown
Copy code

---

## ✨ Features

### 🟦 Event Creation (Kotlin GUI)
- Create events with name, venue, date, and capacity  
- Input validation for capacity and required fields  
- Clean and organised desktop interface  

### 🟦 Participant Registration
- Register attendees to events  
- Built-in *capacity protection*  
- Meaningful success/error messages  

### 🟦 JSON Persistence System
- Saves & loads all events/participants to .json files  
- Implemented with kotlinx.serialization  
- Layered so it can easily switch to SQLite or other storage  

### 🟦 Scala Slot Finder (Functional)
- Side-effect-free logic  
- Uses immutable data structures  
- Filters venues by date, capacity, and availability  

### 🟦 Scala Scheduler (Basic)
- Detects simple time overlaps  
- Not fully comprehensive for complex constraints  
- Provides foundation for future improvements  

---

## 🛠️ Tech Stack

- *Kotlin (JVM)*  
- *Scala*  
- *Gradle (Kotlin DSL)*  
- *kotlinx.serialization (JSON)*  
- *Java Swing / JavaFX* (depending on GUI code)  

---

## ▶️ How to Run

### *Using IntelliJ IDEA (recommended)*  
1. Open IntelliJ → Open Project  
2. Select the repository folder  
3. Let Gradle finish syncing  
4. Open the main GUI file inside:

ui-desktop/src/main/kotlin/

markdown
Copy code

5. Run the Kotlin main function to start the desktop app.

### *Using Gradle (terminal)*  
Run from the project root:

./gradlew :ui-desktop:run

yaml
Copy code

(Works if your module defines mainClass in the Gradle config.)

---

## 🧪 Testing Summary

- Capacity boundaries thoroughly tested  
- Slot Finder tested with multiple venue/date variations  
- Persistence tested for load/save behaviour  
- GUI tested for usability and message clarity  
- Known limitation: project does *not* include backup/restore of JSON files  

---

## 🔮 Future Improvements

- Full conflict-free scheduling (constraint solver / backtracking)  
- Participant waitlist functionality  
- Data backup & versioning  
- Responsive GUI layout  
- Configurable (non-hardcoded) file paths  
- Functional error types (Option, Either) in Scala modules
