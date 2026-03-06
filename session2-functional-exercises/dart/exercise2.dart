void main() {
  var words = ["apple", "cat", "banana", "dog", "elephant"];

  var wordMap = {for (var word in words) word: word.length};

  wordMap.entries.where((entry) => entry.value > 4).forEach((entry) {
    print("${entry.key} has length ${entry.value}");
  });
}
