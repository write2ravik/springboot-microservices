package collections;

import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentHashMapExample {

  public static void main(String[] args) {
    var map = new ConcurrentHashMap<String, Integer>();
    Runnable task = () -> {
      for (int i = 0; i < 10; i++) {
        map.compute("key", (k, v) -> v == null ? 1 : v + 1);
      }
    };

    Thread t1 = new Thread(task);
    Thread t2 = new Thread(task);
    t1.start();
    t2.start();

    try {
      t1.join();
      t2.join();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    System.out.println("Final count: " + map.get("key"));
    System.out.println("Final count: " + map.size());
    System.out.println("Final map: " + map);
  }
}
