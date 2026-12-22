package multithreading.executors;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class CallableFutureExample {

  public static void main(String[] args) throws Exception {
    ExecutorService executor = Executors.newSingleThreadExecutor();
    Callable<Integer> task = () -> {
      Thread.sleep(1000);
      return 17;
    };
    Future<Integer> future = executor.submit(task);
    System.out.println("Task submitted. Waiting for result...");
    Integer result = future.get(); // Blocks until result is ready
    System.out.println("Result: " + result);
    executor.shutdown();
  }
}
