package streams.practice;

import java.util.List;

public class Stream1 {

  public static void main(String[] args) {
    // List<Integer> numbers = List.of(10, 15, 20, 25, 30, 35, 40);
    List<Integer> numbers = List.of(2, 5, 8, 10, 13, 16, 20);

    numbers.stream()
        .filter(n -> n > 20)
        .forEach(System.out::println);

    numbers.stream()
        .filter(n -> n > 10 && n < 35)
        .forEach(System.out::println);

    numbers.stream()
        .filter(n -> n > 8)
        .map(n -> n * n)
        .forEach(System.out::println);
  }
}
