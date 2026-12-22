package multithreading.executors;

import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadPoolExecutorExample {

  public static void main(String[] args) {
    ThreadPoolExecutor executor = new ThreadPoolExecutor(
        2, // corePoolSize
        4, // maximumPoolSize
        60, TimeUnit.SECONDS, // keepAliveTime
        new LinkedBlockingQueue<>(2), // workQueue
        Executors.defaultThreadFactory(),
        new ThreadPoolExecutor.AbortPolicy()
    );

    for (int i = 1; i <= 6; i++) {
      final int taskId = i;
      executor.execute(() -> {
        System.out.println("Task " + taskId + " executed by " + Thread.currentThread().getName());
        try {
          Thread.sleep(3000);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      });
    }
    executor.shutdown();
  }

}
