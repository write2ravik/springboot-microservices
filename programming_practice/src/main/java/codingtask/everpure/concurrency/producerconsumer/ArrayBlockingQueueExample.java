package codingtask.everpure.concurrency.producerconsumer;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ArrayBlockingQueueExample {

  public static void main(String[] args) throws InterruptedException {

    int itemsPerProducer = 50_000;
    int totalItems = 2 * itemsPerProducer;

    BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(100);

    AtomicInteger consumed = new AtomicInteger();
    AtomicLong sum = new AtomicLong();

    Runnable consumerTask = () -> {
      try {
        while (true) {
          int value = queue.take();

          if (value == -1) {
            break;
          }

          consumed.incrementAndGet();
          sum.addAndGet(value);
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    };

    Thread producer1 = new Thread(() -> {
      try {
        for (int i = 0; i < itemsPerProducer; i++) {
          queue.put(i);
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    });

    Thread producer2 = new Thread(() -> {
      try {
        for (int i = itemsPerProducer; i < totalItems; i++) {
          queue.put(i);
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    });

    Thread consumer1 = new Thread(consumerTask);
    Thread consumer2 = new Thread(consumerTask);

    producer1.start();
    producer2.start();
    consumer1.start();
    consumer2.start();

    producer1.join();
    producer2.join();

    queue.put(-1);
    queue.put(-1);

    consumer1.join();
    consumer2.join();

    long expectedSum = (long) totalItems * (totalItems - 1) / 2;

    System.out.println("Consumed: " + consumed.get());
    System.out.println("Expected: " + totalItems);
    System.out.println("Sum: " + sum.get());
    System.out.println("Expected sum: " + expectedSum);
    System.out.println("Queue size: " + queue.size());

    if (consumed.get() == totalItems
        && sum.get() == expectedSum
        && queue.isEmpty()) {
      System.out.println("TEST PASSED");
    } else {
      System.out.println("TEST FAILED");
    }
  }
}

