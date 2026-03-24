# ⚡ Functional Programming Exercises

> A side-by-side comparison of functional programming paradigms in **Kotlin** and **Dart**. This session explores higher-order functions, collection transformations, and reactive data processing.

---

## 🛠️ Environment

| SDK | Version | Command |
| :--- | :--- | :--- |
| **Kotlin** | 2.0+ | `kotlinc <file> -include-runtime -d out.jar && java -jar out.jar` |
| **Dart** | 3.0+ | `dart run <file>` |

---

## 📂 Exercises Overview

### 1. Higher-Order Functions
Implementing custom filtering logic using predicates.
- **Kotlin:** `numbers.filter { it % 2 == 0 }`
- **Dart:** `numbers.where((n) => n.isEven).toList()`

### 2. Map Operations & Filtering
Transforming list data into key-value pairs and applying constraints.
- **Kotlin:** `words.associateWith { it.length }.filter { it.value > 4 }`
- **Dart:** `Map.fromIterable(words, value: (w) => w.length).where(...)`

### 3. Data Processing Pipelines
Complex chaining of `filter`, `map`, and `reduce` operations on object collections.
- **Kotlin:** `people.filter { ... }.map { it.age }.average()`
- **Dart:** `people.where((p) => ...).map((p) => p.age).average()`

---

## 🚀 How to Run

### 🐘 Kotlin
```bash
cd kotlin
# Run specific exercise
kotlinc Exercise1.kt -include-runtime -d ex1.jar && java -jar ex1.jar
```

### 🎯 Dart
```bash
cd dart
# Run specific exercise
dart run exercise1.dart
```

---

## 📚 Key Concepts Covered

- [x] **Lambdas & Closures:** Anonymous functions as first-class citizens.
- [x] **HOFs:** Functions that accept or return other functions.
- [x] **Collection DSL:** `map`, `filter`, `reduce`, `fold`, `groupBy`.
- [x] **Type Inference:** Modern compiler capabilities in both languages.

---

<p align="center">
  Bridging Paradigms 🌉
</p>
