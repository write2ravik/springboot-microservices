package codingtask;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class IteratorTest {

  public static void main(String[] args) {
    List<String> list = new ArrayList<>();
    list.add("a");
    list.add("b");
    list.add("c");

    Iterator<String> iterator = list.iterator();
    while (iterator.hasNext()) {
      iterator.next();
      iterator.remove();
    }

    // this wil lead to ConcurrentModificationException as internally
    // The enhanced for loop internally uses an Iterator.
    // When you modify the collection directly (list.remove(...)) while the iterator is traversing it,
    // Java detects that the collection's structure changed unexpectedly
    // and typically throws a ConcurrentModificationException.

//    for (String item : list) {
//      list.remove(item);
//    }

    System.out.println("List : " + list);
  }
}
