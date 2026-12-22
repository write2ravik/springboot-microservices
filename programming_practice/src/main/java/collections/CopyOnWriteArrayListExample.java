package collections;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class CopyOnWriteArrayListExample {

  public static void main(String[] args) throws InterruptedException {
    List<String> list = new CopyOnWriteArrayList<>();
    list.add("A");
    list.add("B");

    Thread writer = new Thread(() -> {
      try {
        Thread.sleep(100);
        list.add("C");
        System.out.println("Added C");
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    });

    Thread reader = new Thread(() -> {
      for (String item : list) {
        System.out.println("Read: " + item);
        try {
          Thread.sleep(200);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
    });

    writer.start();
    reader.start();

    writer.join();
    reader.join();
  }

}
