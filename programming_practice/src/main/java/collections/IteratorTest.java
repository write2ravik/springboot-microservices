package collections;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class IteratorTest {

  public static void main(String[] args) {
    List<String> names = new ArrayList<>(
        List.of("Alice", "Bob", "abc", "Charlie")
    );

    for (String name : names) {
      if (name.equals("abc")) {
        names.remove(name); // Unsafe
      }
    }

  }
}
