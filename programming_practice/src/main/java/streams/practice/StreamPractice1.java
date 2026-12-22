package streams.practice;

import java.util.Comparator;
import java.util.List;

public class StreamPractice1 {

  public static void main(String[] args) {
    List<Integer> numbers = List.of(2, 3, 4, 5, 6, 7, 8);
    int sum = numbers.stream()
        .filter(n -> n > 4)
        .mapToInt(n -> n * n)
        .sum();
    System.out.println("Sum : " + sum);

    List<Integer> numbers1 =
        List.of(12, 5, 8, 12, 3, 8, 20, 5, 15, 10, 20);
    var result = numbers1.stream()
        .filter(n -> n > 5)
        .distinct()
        .map(n -> n * n)
        .filter(n -> n > 100)
        .sorted(Comparator.reverseOrder())
        .toList();
    System.out.println("Result : " + result);
  }
}
