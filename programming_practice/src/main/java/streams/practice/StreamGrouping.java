package streams.practice;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StreamGrouping {
  public static void main(String[] args) {
    List<String> names = List.of("Alice", "Bob", "Anna", "Charlie", "Alex", "Brian", "Amanda");
    var sumCount = names.stream()
        .collect(Collectors.groupingBy(s->s.charAt(0), Collectors.summingInt(String::length)));
    System.out.println(sumCount);
    var groups = names.stream().collect(Collectors.groupingBy(s -> s.charAt(0)));
    System.out.println(groups);
    var groupCount = names.stream()
        .collect(Collectors.groupingBy(s -> s.charAt(0), Collectors.counting()));
    System.out.println(groupCount);

    List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
    Map<String, List<Integer>> numberResult =
        numbers.stream()
            .collect(Collectors.groupingBy(number -> number % 2 == 0 ? "Even" : "odd"));
    System.out.println(numberResult);

    List<Integer> numbers1 = List.of(3, 12, 7, 20, 15, 8, 2, 17);
    Map<Boolean, List<Integer>> partitionMap = numbers1.stream()
        .collect(Collectors.partitioningBy(n -> n > 10));
    System.out.println(partitionMap);

    List<Integer> numbers2 = List.of(4, 15, 23, 8, 42, 11, 6, 35);
    Map<String, List<Integer>> numberMap = numbers2.stream()
        .collect(
            Collectors.groupingBy(n -> n < 10 ? "Small" : n <= 20 ? "Medium" : "Large"));
    System.out.println(numberMap);
  }
}
