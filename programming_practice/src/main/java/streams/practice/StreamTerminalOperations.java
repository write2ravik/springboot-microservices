package streams.practice;

import java.util.List;

public class StreamTerminalOperations {

  public static void main(String[] args) {
    List<Integer> numbers = List.of(12, 5, 8, 21, 4, 16, 9, 30);
    var count = numbers.stream()
        .filter(n -> n > 10)
        .count();
    System.out.println("Count : " + count);

    var smallest = numbers.stream()
        .filter(n -> n % 2 == 0)
        .sorted()
        .findFirst();
    System.out.println("Smallest : " + smallest.get());

    var max = numbers.stream()
        .filter(n -> n < 20)
        .max(Integer::compare);
    System.out.println("Max : " + max.get());

    List<Integer> numbers2 = List.of(3, 7, 2, 8, 5, 10);
    int sum = numbers2.stream()
        .filter(n -> n % 2 == 0)
        .map(n -> n * n)
        .reduce(0, Integer::sum);
    System.out.println("Sum : " + sum);
  }
}
