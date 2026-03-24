# 📊 Grade Calculator System

[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![JavaFX](https://img.shields.io/badge/GUI-JavaFX-E76F00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjfx.io/)
[![Interface](https://img.shields.io/badge/Mode-GUI_%2B_Console-22C55E?style=for-the-badge)](https://github.com/mahitoh/mobile-application-development-lab)

> A production-grade student grading system implemented in **Kotlin**. Features a dual-interface approach with a modern **JavaFX Desktop GUI** and a robust **Interactive CLI**, both supported by a unified business logic layer.

---

## ✨ Features

- **📂 Excel Integration:** Full read/write support for `.xlsx` files using Apache POI.
- **🖥️ Dual Mode:** Seamlessly switch between graphical and console interfaces.
- **📊 Advanced Analytics:** Built-in charts (Pie/Bar) and detailed statistical processing.
- **⚡ Reactive UI:** Live search, dynamic filtering, and color-coded results.
- **📁 Export Capabilities:** Generate professional Excel reports and failure sheets.

---

## 🏗️ Architecture

```mermaid
graph TD
    UI[User Interface] --> SL[Service Layer]
    SL --> ML[Model Layer]
    SL --> IO[IO Layer]
    
    subgraph UI
        GUI[JavaFX Desktop]
        CLI[Console Menu]
    end
    
    subgraph SL
        GC[GradeCalculator]
        RP[ResultProcessor]
    end
    
    subgraph ML
        ST[Student Data Class]
    end
    
    subgraph IO
        ER[ExcelReader]
        EW[ExcelWriter]
    end

    style UI fill:#f9f,stroke:#333,stroke-width:2px
    style SL fill:#ccf,stroke:#333,stroke-width:2px
    style ML fill:#cfc,stroke:#333,stroke-width:2px
    style IO fill:#ffc,stroke:#333,stroke-width:2px
```

---

## ⚡ Quick Start

### 1. Requirements
* **JDK 21+** (e.g., [Temurin 21](https://adoptium.net/))

### 2. Execution
```bash
# Run Desktop GUI (Default)
cd kotlin-version/grade_calculator && ./gradlew run

# Run Console Mode
cd kotlin-version/grade_calculator && ./gradlew run --args="--console"
```

---

## 🧭 Grading System

| Component | Max | Weight |
| :--- | :--- | :--- |
| **Attendance** | 10 | 10% |
| **CA** | 20 | 20% |
| **Exam** | 70 | 70% |
| **Total** | **100** | **100%** |

| Grade | Score | Status |
| :--- | :--- | :--- |
| **A** | 70 – 100 | Pass |
| **B** | 60 – 69 | Pass |
| **C** | 50 – 59 | Pass |
| **D** | 45 – 49 | Pass |
| **F** | 0 – 44 | Fail |

---

## 💎 Sample Data
Testing files are provided in the [`sample-data/`](../sample-data/) directory for immediate experimentation.

---

<p align="center">
  Generated for Educational Excellence
</p>

