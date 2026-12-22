package multithreading.executors;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class FutureExample {

  public static void main(String[] args) throws Exception {
    ExecutorService executor = Executors.newSingleThreadExecutor();

    Callable<String> task = () -> {
      Thread.sleep(4000);
      return "Task completed!";
    };

    Runnable task1 = () -> {
      try {
        Thread.sleep(4000);
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    };

    Future<String> future = executor.submit(task);
    Future<?> submit = executor.submit(task1);
    System.out.println("Runnable Task completed!" + submit.get());

    System.out.println("Doing other work...");

    String result = future.get();  // Waits for task to complete and gets result
    System.out.println(result);

    executor.shutdown();
  }

}
