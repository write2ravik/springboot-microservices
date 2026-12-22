package multithreading;

import java.util.concurrent.CountDownLatch;

public class CountDownLatchExample {

  public static void main(String[] args) throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(3);

    Runnable service = () -> {
      try {
        System.out.println(Thread.currentThread().getName() + " starting...");
        Thread.sleep(4000);
        System.out.println(Thread.currentThread().getName() + " completed.");
        latch.countDown();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    };

    new Thread(service, "Database").start();
    new Thread(service, "Cache").start();
    new Thread(service, "Logger").start();

    System.out.println("Waiting for services...");
    latch.await();
    System.out.println("All services up. Starting application.");
  }

}
