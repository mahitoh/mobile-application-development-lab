# 🚀 Grade Calculator — Kotlin & JavaFX

> A high-performance student grading application that leverages **Kotlin 2.0** and **JavaFX 21** to provide a seamless data processing experience.

---

## 🛠️ Tech Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Kotlin 2.0 (JVM 21) |
| **GUI** | JavaFX 21 |
| **Data Engine** | Apache POI 5.2.5 |
| **Build Tool** | Gradle 9.0 (Kotlin DSL) |

---

## 🎮 Interface Modes

### 🎨 Graphical User Interface (Default)
Experience a modern, dark-themed desktop application with:
- **📊 Real-time Analytics:** Dynamic charts for grade distribution.
- **✏️ Interactive Tables:** Support for inline editing and row management.
- **🔍 Smart Filtering:** Fast search and multi-column sorting.
- **📑 Tabbed Workflow:** Organized views for Data, Analytics, and Rankings.

### ⌨️ Interactive Console
A lightweight, menu-driven CLI for rapid data processing:
- **📋 Formatted Tables:** Clean ASCII tables for data visualization.
- **💾 Automated Exports:** Quick results generation to Excel.
- **🛠️ Command Menu:** 9-option interactive control flow.

---

## 🚀 Quick Execution

Ensure you have **JDK 21** installed. You do **not** need to install Gradle manually.

```bash
# Clone the repository
git clone https://github.com/mahitoh/mobile-application-development-lab.git

# Navigate to project
cd grade-calculator-system/kotlin-version/grade_calculator

# Run GUI
./gradlew run

# Run Console
./gradlew run --args="--console"
```

---

## 📁 Project Overview

- **`src/main/kotlin/model/`**: Pure data classes for student representation.
- **`src/main/kotlin/service/`**: Core logic for grading, statistics, and business rules.
- **`src/main/kotlin/io/`**: Optimized Excel handlers for high-speed data I/O.
- **`src/main/kotlin/ui/`**: JavaFX layouts and reactive interface components.

---

## 🧪 Development

```bash
# Run Unit Tests
./gradlew test

# Build Production Binary
./gradlew build
```

---

<p align="center">
  Built with Kotlin 💜
</p>
