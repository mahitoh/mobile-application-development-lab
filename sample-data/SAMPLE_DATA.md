<p align="center">
  <img src="https://img.shields.io/badge/Format-.xlsx-217346?style=for-the-badge&logo=microsoftexcel&logoColor=white" alt="Excel">
  <img src="https://img.shields.io/badge/Files-5_Courses-blue?style=for-the-badge" alt="5 Files">
  <img src="https://img.shields.io/badge/Compatible-Dart_%2B_Kotlin-blueviolet?style=for-the-badge" alt="Compatible">
</p>

# Sample Student Data

> Five realistic `.xlsx` Excel test files with student grade data, compatible with **both** the Dart/Flutter and Kotlin/JavaFX Grade Calculator applications.

---

## Test Files

| File | Course | Students | Grade Mix |
|------|--------|----------|-----------|
| `cs101_intro_to_programming.xlsx` | CS101 — Introduction to Programming | 10 | A, B, C, D, F |
| `cs201_data_structures.xlsx` | CS201 — Data Structures and Algorithms | 12 | A, B, C, D, F |
| `cs301_database_systems.xlsx` | CS301 — Database Management Systems | 8 | A, B, C, D, F |
| `cs401_software_engineering.xlsx` | CS401 — Software Engineering | 15 | A, B, C, D, F |
| `it201_web_development.xlsx` | IT201 — Web Development | 10 | A, B, C, D, F |
| `empty.xlsx` | — | 0 | (for error handling testing) |

---

## Excel File Format

### Column Layout (Row 1 = Headers)

| Column | Header | Type | Range | Description |
|--------|--------|------|-------|-------------|
| A | Name | Text | — | Student full name |
| B | Course Code | Text | — | Course identifier (e.g., `CS101`) |
| C | Course Name | Text | — | Full course title |
| D | Attendance | Number | 0 – 10 | Attendance score (10% weight) |
| E | CA | Number | 0 – 20 | Continuous Assessment (20% weight) |
| F | Exam | Number | 0 – 70 | Exam score (70% weight) |

### Grade Scale

| Grade | Score Range | Status |
|-------|-------------|--------|
| **A** | 70 – 100 | Pass |
| **B** | 60 – 69 | Pass |
| **C** | 50 – 59 | Pass |
| **D** | 45 – 49 | Pass |
| **F** | 0 – 44 | Fail |

### Total Calculation

```
Total = Attendance + CA + Exam
Maximum possible: 10 + 20 + 70 = 100
```

---

## Usage

### With the Dart / Flutter Version

```bash
cd grade-calculator-system/dart-version/grade_calculator

# GUI: use the file picker to navigate to sample-data/
flutter run -d windows

# Console: enter the file path when prompted
dart run bin/console_app.dart
# > Enter Excel file path: ../../../sample-data/cs101_intro_to_programming.xlsx
```

### With the Kotlin / JavaFX Version

```bash
cd grade-calculator-system/kotlin-version/grade_calculator

# GUI: use the file chooser to navigate to sample-data/
./gradlew run

# Console: enter the file path when prompted
./gradlew run --args="--console"
# > Enter Excel file path: ../../../sample-data/cs101_intro_to_programming.xlsx
```

---

## Regenerating Test Files

The test files can be regenerated using the Dart utility:

```bash
cd grade-calculator-system/dart-version/grade_calculator
dart run bin/generate_test_files.dart
```

This creates all 5 `.xlsx` files in this directory with realistic student names and score distributions.
