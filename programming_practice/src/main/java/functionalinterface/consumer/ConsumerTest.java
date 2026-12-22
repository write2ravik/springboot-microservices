package functionalinterface.consumer;

import java.util.List;
import java.util.function.Consumer;

public class ConsumerTest {

  public static void main(String[] args) {
    Consumer<String> consumer = System.out::println;
    consumer.accept("hello");
    consumer.accept("Ravi");

    Consumer<String> consumer2 = (s) -> System.out.println(s.length());
    consumer2.accept("hello");

    List<Integer> numbers = List.of(2, 5, 8, 11, 14);
    Consumer<Integer> consumer3 = i -> System.out.println(i % 2 == 0 ? "Even" : "Odd");
    numbers.forEach(consumer3);

    toUpperCase().accept("hello");

    List<String> names = List.of("alice", "bob");
    names.forEach(n -> toUpperCase().accept(n));
    
  }

  public static Consumer<String> toUpperCase() {
    return s -> System.out.println(s.toUpperCase());
  }

}
