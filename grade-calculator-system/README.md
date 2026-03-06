<p align="center">
  <img src="https://img.shields.io/badge/Language-Kotlin-blueviolet?style=for-the-badge" alt="Kotlin">
  <img src="https://img.shields.io/badge/Dual_Mode-GUI_%2B_Console-green?style=for-the-badge" alt="Dual Mode">
</p>

# Grade Calculator System

> A student grade calculator implemented in **Kotlin**, supporting **two interfaces** (GUI & Console). Reads student data from Excel files, calculates grades, and exports results.

---

## Architecture Overview

```
┌──────────────────────────────────────────────────────────┐
│                    ENTRY POINTS                          │
│                                                          │
│   ┌─────────────┐              ┌──────────────────┐      │
│   │   GUI Mode  │              │  Console Mode    │      │
│   │   (JavaFX)  │              │  (Interactive    │      │
│   │             │              │   CLI Menu)      │      │
│   └──────┬──────┘              └────────┬─────────┘      │
│          │                              │                │
│          └──────────┬───────────────────┘                │
│                     ▼                                    │
│   ┌─────────────────────────────────────┐                │
│   │           SERVICE LAYER             │                │
│   │  GradeCalculator · ResultProcessor  │                │
│   └──────────────────┬──────────────────┘                │
│                      ▼                                   │
│   ┌──────────────────────────────────────┐               │
│   │            MODEL LAYER               │               │
│   │          Student data class          │               │
│   └──────────────────┬───────────────────┘               │
│                      ▼                                   │
│   ┌──────────────────────────────────────┐               │
│   │             IO LAYER                 │               │
│   │     ExcelReader · ExcelWriter        │               │
│   └──────────────────────────────────────┘               │
└──────────────────────────────────────────────────────────┘
```

---

## Tech Stack

| | Details |
|---|---|
| **Language** | Kotlin 2.0 (JVM 21) |
| **GUI Framework** | JavaFX 21 |
| **Console** | `--console` flag on same entry point |
| **Excel Library** | Apache POI 5.2.5 |
| **Build System** | Gradle 9.0 (Kotlin DSL) |

---

## Grading System

### Score Components

| Component | Max Score | Weight |
|-----------|-----------|--------|
| Attendance | 10 | 10% |
| Continuous Assessment (CA) | 20 | 20% |
| Exam | 70 | 70% |
| **Total** | **100** | **100%** |

### Grade Scale

| Grade | Score Range | Status |
|-------|-------------|--------|
| **A** | 70 – 100 | Pass |
| **B** | 60 – 69 | Pass |
| **C** | 50 – 59 | Pass |
| **D** | 45 – 49 | Pass |
| **F** | 0 – 44 | Fail |

---

## Features

### GUI Mode
- 📂 Load `.xlsx` Excel files via file picker dialog
- 📊 Tabbed interface: Student Sheet → Analytics → Rankings
- ✏️ Inline editing of student scores
- 🔍 Search, filter by grade, sort by any column
- 📈 Pie chart & bar chart for grade distribution
- 💾 Export processed results and failed students to Excel

### Console Mode
- 📂 Load `.xlsx` files by entering the file path
- 📊 Formatted tables for student data, statistics, and rankings
- 🔍 Filter students by grade
- 💾 Export results and failed students to Excel
- 📋 Interactive 9-option text menu

---

## Quick Start

```bash
# GUI (default)
cd kotlin-version/grade_calculator && ./gradlew run

# Console
cd kotlin-version/grade_calculator && ./gradlew run --args="--console"
```

---

## Sample Data

Test files are in the [`sample-data/`](../sample-data/) directory — 5 realistic `.xlsx` files compatible with both versions.

---

## Concepts Demonstrated

| Concept | How It's Used |
|---------|---------------|
| **OOP** | `Student` class/data class, service objects, encapsulation |
| **Lambdas** | Grade rule as lambda, inline predicates, transform functions |
| **Higher-Order Functions** | `map`, `filter`/`where`, `fold`/`reduce`, `forEach`, `sort`, `groupBy` |
| **File I/O** | Excel read/write with validation and error handling |
| **GUI Development** | JavaFX dark theme layouts |
| **Console I/O** | Interactive menu, `stdin`/`stdout`, formatted table output |
| **Modular Design** | Separate model, service, IO, and UI layers |
