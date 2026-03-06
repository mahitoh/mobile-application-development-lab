<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/JavaFX-21-E76F00?style=for-the-badge&logo=openjdk&logoColor=white" alt="JavaFX">
  <img src="https://img.shields.io/badge/Mode-GUI_%2B_Console-22C55E?style=for-the-badge" alt="Dual Mode">
</p>

# Grade Calculator — Kotlin / JavaFX Version

> A JavaFX Desktop GUI application **and** interactive console CLI for calculating student grades from Excel files. A single entry point with a `--console` flag selects the mode. Both interfaces share the same model, service, and IO layers.

---

## Project Structure

```
grade_calculator/
├── src/main/kotlin/
│   ├── Main.kt                       # Entry point — mode selection + demo
│   ├── model/
│   │   └── Student.kt                # Student data class
│   ├── service/
│   │   ├── GradeCalculator.kt        # Grade computation, filtering, ranking
│   │   └── ResultProcessor.kt        # Orchestrator — process, validate, stats
│   ├── io/
│   │   ├── ExcelReader.kt            # Excel file reader (Apache POI)
│   │   └── ExcelWriter.kt            # Excel file writer (styled output)
│   └── ui/
│       └── MainUI.kt                 # JavaFX GUI — dark theme, charts, tables
│
├── src/main/resources/               # (empty — resources if needed)
├── src/test/kotlin/                   # Unit tests
│
├── build.gradle.kts                   # Gradle build — Kotlin, JavaFX, POI
├── settings.gradle.kts
├── gradle/wrapper/                    # Gradle wrapper (no install needed)
├── gradlew                            # Unix wrapper script
└── gradlew.bat                        # Windows wrapper script
```

---

## Prerequisites

| Tool | Version | Install |
|------|---------|---------|
| **JDK** | 21 | [adoptium.net](https://adoptium.net/) or `winget install EclipseAdoptium.Temurin.21.JDK` |
| **Gradle** | 9.0 | **Not required** — the wrapper (`gradlew`) downloads it automatically |

Verify installation:
```bash
java -version    # Should show 21+
```

> **Note:** You do NOT need to install Gradle. The included `gradlew` / `gradlew.bat` wrapper handles everything.

---

## How to Run

### GUI Mode (JavaFX Desktop) — Default

```bash
cd grade-calculator-system/kotlin-version/grade_calculator

# Run GUI (default mode)
./gradlew run
```
On Windows:
```cmd
gradlew.bat run
```

**GUI Features:**
- File chooser dialog to load `.xlsx` files
- Three tabs: **Student Sheet** → **Analytics** → **Rankings**
- Black/gray dark theme with color-coded grades
- Inline editing of student scores in the table
- Live search bar, sort options (Name / Total / Grade, Asc / Desc)
- Pie chart and bar chart for grade distribution
- Stat cards: total students, class average, pass rate, highest/lowest scores
- Export results and failed students to Excel
- Add/delete student rows

### Console Mode (Interactive CLI)

```bash
./gradlew run --args="--console"
```
On Windows:
```cmd
gradlew.bat run --args="--console"
```

**Console Menu:**
```
═══════════════════════════════════════
         MAIN MENU
═══════════════════════════════════════
  1. Load Excel File
  2. Process Grades
  3. View All Students
  4. View Statistics
  5. View Rankings
  6. Filter by Grade
  7. Export Results to Excel
  8. Export Failed Students
  9. Exit
═══════════════════════════════════════
```

**Typical workflow:**
1. Select **1** → enter path to an `.xlsx` file (e.g., `../../../sample-data/cs101_intro_to_programming.xlsx`)
2. Select **2** → grades are calculated
3. Select **3–6** → view data in formatted tables
4. Select **7–8** → export to new Excel files

---

## Build & Test

```bash
# Compile only
./gradlew compileKotlin

# Run tests
./gradlew test

# Build distribution
./gradlew build
```

---

## Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| **Kotlin** | 2.0.21 | Language |
| **JavaFX** | 21 | GUI framework (via `org.openjfx.javafxplugin`) |
| **Apache POI** | 5.2.5 | Read/write `.xlsx` Excel files |
| **Apache POI-OOXML** | 5.2.5 | OOXML format support for `.xlsx` |

---

## Key Source Files

| File | Description |
|------|-------------|
| `Main.kt` | Entry point — runs Milestone 2 demo, then launches GUI or Console based on `--console` flag |
| `model/Student.kt` | `Student` data class — `calculateTotal()`, `assignGrade()`, `process()` |
| `service/GradeCalculator.kt` | `gradeRule` lambda, `filterStudents` higher-order function, `mapTotals`, `rankStudents`, `getGradeDistribution` |
| `service/ResultProcessor.kt` | `process`, `processValidOnly`, `validateStudent`, `generateStatistics`, `printResults` |
| `io/ExcelReader.kt` | Reads `.xlsx` with Apache POI, handles different cell types, validates format |
| `io/ExcelWriter.kt` | Writes styled Excel files — color-coded grades, auto-sized columns, statistics sheet |
| `ui/MainUI.kt` | Full JavaFX GUI — dark CSS theme, `TableView`, `PieChart`, `BarChart`, inline editing |

---

## Functional Programming Concepts

```kotlin
// Lambda stored in a val
val gradeRule: (Double) -> String = { score ->
    when {
        score >= 70 -> "A"
        score >= 60 -> "B"
        score >= 50 -> "C"
        score >= 45 -> "D"
        else -> "F"
    }
}

// Custom higher-order function
fun filterStudents(students: List<Student>, predicate: (Student) -> Boolean): List<Student> {
    return students.filter(predicate)
}

// Generic higher-order function with transform
fun <T> mapTotals(students: List<Student>, transform: (Double) -> T): List<T> {
    return students.map { transform(it.total) }
}
```

---

## Startup Behavior

When launched, `Main.kt` always runs a **Milestone 2 demonstration** first — printing sample data through various functional programming operations (`map`, `filter`, `forEach`, `sortedByDescending`, `groupBy`, `average`). After the demo:

- **No flag / `--gui`** → launches the JavaFX GUI window
- **`--console`** → enters the interactive console menu
