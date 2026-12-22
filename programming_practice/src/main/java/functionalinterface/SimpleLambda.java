package functionalinterface;

import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class SimpleLambda {

  public static void main(String[] args) {
    System.out.println("main start");
    runThread();
    System.out.println("main end");

    Comparator<Integer> comparator = (a, b) -> a > b ? 1 : -1;
    System.out.println(comparator.compare(5, 2));

  }

  public static void runThread() {
    Runnable runnable = () -> {
      System.out.println("first");
    };

    Thread t1 = new Thread(runnable);
    t1.start();

    Thread t2 = new Thread(() -> System.out.println("second"));
    t2.start();
  }
}
