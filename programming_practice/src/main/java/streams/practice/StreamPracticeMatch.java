package streams.practice;

import java.util.List;

public class StreamPracticeMatch {

  public static void main(String[] args) {
    List<Integer> numbers = List.of(2, 4, 6, 8, 10, 11);
    boolean b = numbers.stream()
        .anyMatch(n -> n > 10);
    System.out.println(b);

    var allPositive = numbers.stream()
        .allMatch(n -> n > 0);
    System.out.println(allPositive);

    var negative = numbers.stream()
        .noneMatch(n -> n < 0);
    System.out.println(negative);

    List<Integer> numbers1 = List.of(7, 14, 3, 22, 9, 18, 5);
    var firstGreater = numbers1.stream()
        .filter(n -> n > 10)
        .findFirst();
    System.out.println(firstGreater.get());

    var firstEven = numbers1.stream()
        .filter(n -> n % 2 == 0)
        .findFirst();
    System.out.println(firstEven.get());

    var greaterThan100 = numbers1.stream()
        .filter(n -> n > 100)
        .findFirst().orElse(-1);
    System.out.println(greaterThan100);
  }
}
