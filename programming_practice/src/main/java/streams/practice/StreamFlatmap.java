package streams.practice;

import java.util.List;

public class StreamFlatmap {

  public static void main(String[] args) {
    List<List<Integer>> groups = List.of(
        List.of(1, 2, 3),
        List.of(4, 5),
        List.of(6, 7, 8)
    );

    var allNumbers = groups.stream()
        .flatMap(List::stream)
        .toList();
    System.out.println(allNumbers);

    var result = groups.stream()
        .flatMap(List::stream)
        .filter(n -> n % 2 == 0)
        .map(n -> n * n)
        .toList();
    System.out.println(result);
  }
}
