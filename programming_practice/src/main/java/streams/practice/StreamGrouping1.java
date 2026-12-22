package streams.practice;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StreamGrouping1 {
  public static void main(String[] args) {
    List<String> names = List.of("Alice", "Alex", "Anna", "Bob", "Brian", "Charlie");
    Map<Character, List<String>> collect = names.stream()
        .collect(Collectors.groupingBy(s -> s.charAt(0),
            Collectors.mapping(String::toUpperCase, Collectors.toList())));
    System.out.println(collect);

    var longestName = names.stream()
        .collect(Collectors.groupingBy(s -> s.charAt(0),
            Collectors.maxBy(Comparator.comparingInt(String::length))));
    System.out.println(longestName);
  }
}
