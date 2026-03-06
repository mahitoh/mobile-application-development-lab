class Person {
  final String name;
  final int age;

  Person(this.name, this.age);
}

void main() {
  var people = [
    Person("Alice", 25),
    Person("Bob", 30),
    Person("Charlie", 35),
    Person("Anna", 22),
    Person("Ben", 28),
  ];

  var filteredAges = people
      .where((p) => p.name.startsWith('A') || p.name.startsWith('B'))
      .map((p) => p.age)
      .toList();

  var average =
      filteredAges.reduce((a, b) => a + b) / filteredAges.length;

  print("Average age: ${average.toStringAsFixed(1)}");
}
