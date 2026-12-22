package multithreading.virtualthread;

import java.util.concurrent.Executors;

public class FirstVirtualThread {

  public static void main(String[] args) throws InterruptedException {
    Thread thread = Thread.ofVirtual().start(() -> System.out.println("Hello virtual thread!"));
    //thread.join();
    Thread t1 = Thread.startVirtualThread(() -> System.out.println("2nd virtual thread!"));
    //t1.join();

    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      executor.submit(() -> System.out.println("1st virtual thread from executor"));
      executor.submit(() -> System.out.println("2nd virtual thread from executor"));
    }
  }
}
