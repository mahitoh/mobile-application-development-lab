<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-Functional-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Dart-Functional-0175C2?style=for-the-badge&logo=dart&logoColor=white" alt="Dart">
</p>

# Session 2 — Functional Programming Exercises

> Three functional programming exercises implemented side-by-side in **Kotlin** and **Dart**, demonstrating higher-order functions, lambdas, collection operations, and data class processing.

---

## Exercises

### Exercise 1 — Higher-Order Function with Custom Predicate

**Task:** Write a function that accepts a list of integers and a predicate lambda, then returns only the elements matching the predicate.

| | Kotlin | Dart |
|---|---|---|
| **File** | `kotlin/Exercise1.kt` | `dart/exercise1.dart` |
| **Function** | `processList(numbers, predicate)` | `processList(numbers, predicate)` |
| **HOF Used** | `.filter()` | `.where()` |
| **Lambda** | `{ it % 2 == 0 }` | `(n) => n % 2 == 0` |

```kotlin
// Kotlin
fun processList(numbers: List<Int>, predicate: (Int) -> Boolean): List<Int> {
    return numbers.filter(predicate)
}
val even = processList(listOf(1,2,3,4,5,6)) { it % 2 == 0 }  // [2, 4, 6]
```

```dart
// Dart
List<int> processList(List<int> numbers, bool Function(int) predicate) {
  return numbers.where(predicate).toList();
}
var even = processList([1,2,3,4,5,6], (n) => n % 2 == 0);  // [2, 4, 6]
```

---

### Exercise 2 — Map Creation & Filtering

**Task:** Create a map of words to their lengths, then filter and print entries where the length exceeds 4.

| | Kotlin | Dart |
|---|---|---|
| **File** | `kotlin/Exercise2.kt` | `dart/exercise2.dart` |
| **Map Creation** | `.associateWith { it.length }` | Map comprehension `{for (var w in words) w: w.length}` |
| **HOFs Used** | `.filter()`, `.forEach()` | `.where()`, `.forEach()` |

```kotlin
// Kotlin
val wordMap = words.associateWith { it.length }
wordMap.filter { it.value > 4 }.forEach { (word, len) -> println("$word has length $len") }
```

```dart
// Dart
var wordMap = {for (var word in words) word: word.length};
wordMap.entries.where((e) => e.value > 4).forEach((e) { print("${e.key} has length ${e.value}"); });
```

**Output:** `apple has length 5`, `banana has length 6`, `elephant has length 8`

---

### Exercise 3 — Data Class + Chained Collection Operations

**Task:** Define a `Person` class, then use chained functional operations to filter by name prefix, extract ages, and compute the average.

| | Kotlin | Dart |
|---|---|---|
| **File** | `kotlin/Exercise3.kt` | `dart/exercise3.dart` |
| **Data Model** | `data class Person(val name, val age)` | `class Person { final String name; final int age; }` |
| **Chain** | `.filter {}` → `.map {}` → `.average()` | `.where()` → `.map()` → `.reduce()` / division |

```kotlin
// Kotlin
val avg = people
    .filter { it.name.startsWith("A") || it.name.startsWith("B") }
    .map { it.age }
    .average()    // 26.3
```

```dart
// Dart
var ages = people
    .where((p) => p.name.startsWith('A') || p.name.startsWith('B'))
    .map((p) => p.age)
    .toList();
var average = ages.reduce((a, b) => a + b) / ages.length;  // 26.3
```

---

## How to Run

### Kotlin

```bash
cd session2-functional-exercises/kotlin

# Compile & run each exercise
kotlinc Exercise1.kt -include-runtime -d ex1.jar && java -jar ex1.jar
kotlinc Exercise2.kt -include-runtime -d ex2.jar && java -jar ex2.jar
kotlinc Exercise3.kt -include-runtime -d ex3.jar && java -jar ex3.jar
```

Or with Kotlin scripting (if `kotlin` is in PATH):
```bash
kotlin Exercise1.kt
kotlin Exercise2.kt
kotlin Exercise3.kt
```

### Dart

```bash
cd session2-functional-exercises/dart

dart run exercise1.dart
dart run exercise2.dart
dart run exercise3.dart
```

---

## Concepts Covered

| Concept | Exercise |
|---------|----------|
| Higher-order functions | 1, 2, 3 |
| Lambda expressions | 1, 2, 3 |
| `filter` / `where` | 1, 2, 3 |
| `map` | 3 |
| `forEach` | 2 |
| `associateWith` / map comprehension | 2 |
| `average` / `reduce` | 3 |
| Data classes | 3 |
| Method chaining | 3 |
