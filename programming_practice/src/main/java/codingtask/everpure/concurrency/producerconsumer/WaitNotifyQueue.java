package codingtask.everpure.concurrency.producerconsumer;


import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class WaitNotifyQueue {

  static class BoundedQueue {
    private final int[] items;
    private int head = 0;
    private int tail = 0;
    private int count = 0;

    public BoundedQueue(int capacity) {
      if (capacity <= 0) {
        throw new IllegalArgumentException("Capacity must be positive");
      }
      items = new int[capacity];
    }

    public synchronized void put(int value)
        throws InterruptedException {

      while (count == items.length) {
        wait();
      }

      items[tail] = value;
      tail = (tail + 1) % items.length;
      count++;

      notifyAll();
    }

    public synchronized int take()
        throws InterruptedException {

      while (count == 0) {
        wait();
      }

      int value = items[head];
      head = (head + 1) % items.length;
      count--;

      notifyAll();

      return value;
    }

    public synchronized int size() {
      return count;
    }
  }

  public static void main(String[] args)
      throws InterruptedException {

    int itemsPerProducer = 50_000;
    int totalItems = 2 * itemsPerProducer;

    BoundedQueue queue = new BoundedQueue(100);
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

    // One poison pill for each consumer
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
        && queue.size() == 0) {
      System.out.println("TEST PASSED");
    } else {
      System.out.println("TEST FAILED");
    }
  }
}

