package multithreading.sync;

import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SynchronizedMethodsTest {

  @Test
  public void givenMultiThread_whenNonSyncMethod() throws InterruptedException {
    ExecutorService service = Executors.newFixedThreadPool(3);
    SynchronizedMethods obj = new SynchronizedMethods();

    IntStream.range(0, 1000).forEach(i -> service.submit(obj::sum));
    service.awaitTermination(1000, TimeUnit.MILLISECONDS);

    assertEquals(1000, obj.getSum());
  }

  @Test
  public void givenMultiThread_staticMethod() throws InterruptedException {
    ExecutorService service = Executors.newCachedThreadPool();

    IntStream.range(0, 1000).forEach(i -> service.submit(SynchronizedMethods::staticSum));
    service.awaitTermination(100, TimeUnit.MILLISECONDS);
    assertEquals(1000, SynchronizedMethods.staticCount);
  }

  @Test
  public void givenMultiThread_whenSyncBlock() throws InterruptedException {
    ExecutorService service = Executors.newFixedThreadPool(3);
    SynchronizedMethods obj = new SynchronizedMethods();

    IntStream.range(0, 1000).forEach(i -> service.submit(obj::sumInSynchronizedBlock));
    service.awaitTermination(1000, TimeUnit.MILLISECONDS);

    assertEquals(1000, obj.getSum());
  }
}