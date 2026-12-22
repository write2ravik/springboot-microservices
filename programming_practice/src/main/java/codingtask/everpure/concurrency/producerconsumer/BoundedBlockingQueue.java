package codingtask.everpure.concurrency.producerconsumer;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BoundedBlockingQueue {

  private final int[] items;

  private int head;
  private int tail;
  private int count;

  private final ReentrantLock lock = new ReentrantLock();
  private final Condition notFull = lock.newCondition();
  private final Condition notEmpty = lock.newCondition();

  public BoundedBlockingQueue(int capacity) {
    if (capacity <= 0) {
      throw new IllegalArgumentException("Capacity must be greater than 0");
    }

    items = new int[capacity];
    head = 0;
    tail = 0;
    count = 0;
  }

  public void put(int value) throws InterruptedException {
    lock.lock();

    try {
      while (count == items.length) {   // wait while queue is full
        notFull.await();
      }

      items[tail] = value;
      tail = (tail + 1) % items.length;
      count++;

      // notify to consumer
      notEmpty.signal();
    } finally {
      lock.unlock();
    }
  }

  public int take() throws InterruptedException {
    lock.lock();

    try {
      while (count == 0) {
        notEmpty.await();
      }

      int value = items[head];
      head = (head + 1) % items.length;
      count--;

      notFull.signal();
      return value;
    } finally {
      lock.unlock();
    }
  }

  public int size() {
    lock.lock();

    try {
      return count;
    } finally {
      lock.unlock();
    }
  }

  public int capacity() {
    return items.length;
  }

  private static final int PRODUCERS = 2;
  private static final int CONSUMERS = 2;
  private static final int ITEMS_PER_PRODUCER = 50000;
  private static final int TOTAL_ITEMS = PRODUCERS * ITEMS_PER_PRODUCER;
  private static final int POISON_PILL = -1;

  public static void main(String[] args) throws InterruptedException {

    BoundedBlockingQueue queue = new BoundedBlockingQueue(10);
    AtomicInteger consumedCount = new AtomicInteger(0);
    AtomicLong consumedSum = new AtomicLong(0);

    Thread[] producers = new Thread[PRODUCERS];
    Thread[] consumers = new Thread[CONSUMERS];

    for (int i = 0; i < PRODUCERS; i++) {
      final int start = i * ITEMS_PER_PRODUCER;

      producers[i] = new Thread(() -> {
        try {

          for (int j = start; j < start + ITEMS_PER_PRODUCER; j++) {
            queue.put(j);
          }
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      });

      producers[i].start();
    }

    for (int i = 0; i < CONSUMERS; i++) {
      consumers[i] = new Thread(() -> {
        try {
          while (true) {
            int value = queue.take();

            if (value == POISON_PILL) {
              break;
            }

            consumedCount.incrementAndGet();
            consumedSum.addAndGet(value);
          }
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      });

      consumers[i].start();
    }

    for (Thread producer : producers) {
      producer.join();
    }

    for (int i = 0; i < CONSUMERS; i++) {
      queue.put(POISON_PILL);
    }

    for (Thread consumer : consumers) {
      consumer.join();
    }

    long expectedSum =
        (long) TOTAL_ITEMS * (TOTAL_ITEMS - 1) / 2;

    System.out.println("Expected count: " + TOTAL_ITEMS);
    System.out.println("Actual count:   " + consumedCount.get());

    System.out.println("Expected sum:   " + expectedSum);
    System.out.println("Actual sum:     " + consumedSum.get());

    System.out.println("Queue size:     " + queue.size());

    if (consumedCount.get() == TOTAL_ITEMS
        && consumedSum.get() == expectedSum
        && queue.size() == 0) {

      System.out.println("TEST PASSED");

    } else {
      System.out.println("TEST FAILED");
    }
  }
}
