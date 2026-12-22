package functionalinterface.consumer;

import java.util.List;
import java.util.function.Consumer;

public class ConsumerTest2 {

  public static void main(String[] args) {
    Consumer<Integer> c1 = System.out::println;
    Consumer<Integer> c2 = i -> System.out.println(i * i * i);
    c1.andThen(c2).accept(3);

    Consumer<String> c3 = s -> System.out.println("Hello "+ s);
    var names = List.of("alice", "bob");
    names.forEach(c3);
  }
}
