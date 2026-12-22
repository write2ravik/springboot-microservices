package codingtask.everpure.concurrency;

import java.util.concurrent.atomic.AtomicInteger;

public class UnsafeCounterTest {
  public static void main(String[] args) throws InterruptedException {
    UnsafeCounter unsafeCounter = new UnsafeCounter();
    SynchronizedCounter syncCounter = new SynchronizedCounter();
    AtomicCounter atomicCounter = new AtomicCounter();

    int threadCount = 4;
    int incrementLimit = 10000;
    Thread[] threads = new Thread[threadCount];

    Runnable runnable = () -> {
      for (int j = 0; j < incrementLimit; j++) {
        unsafeCounter.increment();
        syncCounter.increment();
        atomicCounter.increment();
      }
    };

    for (int i = 0; i < threadCount; i++) {
      threads[i] = new Thread(runnable);
      threads[i].start();
    }

    for (Thread thread : threads) {
      thread.join();
    }

    System.out.println("Expected result : 40000");
    System.out.println("Unsafe counter result : " + unsafeCounter.getCount());
    System.out.println("Synchronized counter result : " + syncCounter.getCount());
    System.out.println("Atomic counter result : " + atomicCounter.getCount());
  }
}

class UnsafeCounter {
  private int count;

  public void increment() {
    count++;
  }

  public int getCount() {
    return count;
  }
}

class SynchronizedCounter {
  private int count;

  public synchronized void increment() {
    count++;
  }

  public synchronized int getCount() {
    return count;
  }

  public synchronized void add(int delta) {
    if (delta < 0) {
      throw new IllegalArgumentException("Negative delta: " + delta);
    }

    if (delta > Integer.MAX_VALUE - count) {
      throw new ArithmeticException("Counter overflow");
    }

    count += delta;
  }
}

class AtomicCounter {
  private AtomicInteger count = new AtomicInteger(0);

  public void increment() {
    count.incrementAndGet();
  }

  public int getCount() {
    return count.get();
  }

  public boolean incrementIfBelow(int max) {
    while (true) {
      int current = count.get();

      if (current >= max) {
        return false;
      }

      if (count.compareAndSet(current, current + 1)) {
        return true;
      }
    }
  }

  public void add(int delta) {
    if (delta < 0) {
      throw new IllegalArgumentException("Negative delta: " + delta);
    }

    while (true) {
      int current = count.get();

      if (delta > Integer.MAX_VALUE - current) {
        throw new ArithmeticException("Counter overflow");
      }

      if (count.compareAndSet(current, current + delta)) {
        return;
      }
    }
  }
}