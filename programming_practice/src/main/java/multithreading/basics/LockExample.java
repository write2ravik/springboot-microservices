package multithreading.basics;

import java.util.concurrent.locks.ReentrantLock;

public class LockExample {

  public static void main(String[] args) throws InterruptedException {
    CounterWithLock counter = new CounterWithLock();
    var task = new RunnableWithLock(counter);

    Thread thread1 = new Thread(task);
    Thread thread2 = new Thread(task);
    thread1.start();
    //thread2.start();
    thread1.join();
    //thread2.join();

    System.out.println("Final count: " + counter.getCount());
  }
}
class RunnableWithLock implements Runnable {

  CounterWithLock counter;
  public RunnableWithLock(CounterWithLock counter) {
    this.counter = counter;
  }

  @Override
  public void run() {
    for (int i = 0; i < 100; i++) {
      counter.increment();
    }
  }
}

class CounterWithLock {
  private int count = 0;
  private final ReentrantLock lock = new ReentrantLock();

  public void increment() {
    lock.lock();
    try {
      count++;
    } finally {
      lock.unlock();
    }
  }

  public int getCount() {
    lock.lock();
    try {
      return count;
    } finally {
      lock.unlock();
    }
  }
}