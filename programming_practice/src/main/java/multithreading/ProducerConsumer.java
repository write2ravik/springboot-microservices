package multithreading;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ProducerConsumer {

  public static void main(String[] args) {
    BlockingQueue<Integer> queue = new LinkedBlockingQueue<>();

    Runnable producer = () -> {
      try {
        for (int i = 0; i < 10; i++) {
          queue.put(i);
          System.out.println("Produced : " + i);
          Thread.sleep(1000);
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    };

    Runnable consumer = () -> {
      try {
        for (int i = 0; i < 10; i++) {
          queue.take();
          System.out.println("Consumed : " + i);
          Thread.sleep(1000);
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    };

    new Thread(producer).start();
    new Thread(consumer).start();
  }
}
