package streams.practice;

import java.util.Comparator;
import java.util.List;

public class Stream2 {

  public static void main(String[] args) {
    List<Integer> numbers = List.of(12, 5, 8, 12, 3, 8, 20, 5, 15);

    numbers.stream()
        .filter(n -> n > 5)
        .distinct()
        .sorted(Comparator.reverseOrder())
        //.forEach(System.out::println);
        .toList();

    List<Integer> numbers1 = List.of(7, 2, 9, 4, 6, 3, 8, 5);
    var output = numbers1.stream()
        .filter(n -> n % 2 == 0)
        .map(n -> n * n)
        .sorted()
        .toList();
    System.out.println(output);
  }
}
