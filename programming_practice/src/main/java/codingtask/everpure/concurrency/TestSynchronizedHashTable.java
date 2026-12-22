package codingtask.everpure.concurrency;

public class TestSynchronizedHashTable {

  private static final int THREADS = 4;
  private static final int KEYS_PER_THREAD = 10000;

  public static void main(String[] args) throws InterruptedException {

    System.out.println("Version A: synchronized");
    testSynchronized();

    System.out.println("\nVersion B: ReadWriteLock");
    testReadWriteLock();
  }

  // VERSION A
  private static void testSynchronized()
      throws InterruptedException {

    MyHashTableSynchronized table = new MyHashTableSynchronized();

    testDisjointAdds(table);
    testMixedOperations(table);
  }

  // VERSION B
  private static void testReadWriteLock()
      throws InterruptedException {

    MyHashTableReadWriteLock table = new MyHashTableReadWriteLock();

    testDisjointAdds(table);
    testMixedOperations(table);
  }

  // TEST 1: Four threads adding disjoint ranges
  private static void testDisjointAdds(Object table)
      throws InterruptedException {
    Thread[] threads = new Thread[THREADS];

    for (int t = 0; t < THREADS; t++) {
      final int start = t * KEYS_PER_THREAD;
      threads[t] = new Thread(() -> {
        for (int i = start; i < start + KEYS_PER_THREAD; i++) {
          if (table instanceof MyHashTableSynchronized) {
            ((MyHashTableSynchronized) table).add(i);
          } else {
            ((MyHashTableReadWriteLock) table).add(i);
          }
        }
      });

      threads[t].start();
    }

    for (Thread thread : threads) {
      thread.join();
    }

    int size = getSize(table);

    System.out.println("Disjoint additions:");
    System.out.println("Expected size: 40000");
    System.out.println("Actual size:   " + size);

    if (size != 40_000) {
      throw new AssertionError("Disjoint additions failed!");
    }

    System.out.println("PASS");
  }

  // TEST 2: Mixed add and remove on the same keys
  private static void testMixedOperations(Object table)
      throws InterruptedException {

    clearTable(table);

    // Initially add keys 0-99.
    for (int i = 0; i < 100; i++) {
      add(table, i);
    }

    Thread[] threads = new Thread[THREADS];

    for (int t = 0; t < THREADS; t++) {
      final int threadId = t;
      threads[t] = new Thread(() -> {
        for (int i = 0; i < 10_000; i++) {
          int key = i % 100;
          if ((i + threadId) % 2 == 0) {
            add(table, key);
          } else {
            remove(table, key);
          }
        }
      });

      threads[t].start();
    }

    for (Thread thread : threads) {
      thread.join();
    }

    int actualCount = 0;

    for (int i = 0; i < 100; i++) {
      if (contains(table, i)) {
        actualCount++;
      }
    }

    int reportedSize = getSize(table);

    System.out.println("\nMixed add/remove:");
    System.out.println("Actual number of keys: " + actualCount);
    System.out.println("Reported size:          " + reportedSize);

    if (actualCount != reportedSize) {
      throw new AssertionError("Mixed operations failed!");
    }

    System.out.println("PASS");
  }

  // Helpers to call either implementation.
  private static int getSize(Object table) {
    if (table instanceof MyHashTableSynchronized) {
      return ((MyHashTableSynchronized) table).size();
    }
    return ((MyHashTableReadWriteLock) table).size();
  }

  private static void clearTable(Object table) {
    if (table instanceof MyHashTableSynchronized) {
      ((MyHashTableSynchronized) table).clear();
    } else {
      ((MyHashTableReadWriteLock) table).clear();
    }
  }

  private static void add(Object table, int key) {
    if (table instanceof MyHashTableSynchronized) {
      ((MyHashTableSynchronized) table).add(key);
    } else {
      ((MyHashTableReadWriteLock) table).add(key);
    }
  }

  private static void remove(Object table, int key) {
    if (table instanceof MyHashTableSynchronized) {
      ((MyHashTableSynchronized) table).remove(key);
    } else {
      ((MyHashTableReadWriteLock) table).remove(key);
    }
  }

  private static boolean contains(Object table, int key) {
    if (table instanceof MyHashTableSynchronized) {
      return ((MyHashTableSynchronized) table).contains(key);
    }
    return ((MyHashTableReadWriteLock) table).contains(key);
  }
}
