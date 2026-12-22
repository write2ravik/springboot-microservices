package multithreading.sync;

import lombok.Data;

@Data
public class SynchronizedMethods {

  private int sum = 0;
  static int staticCount = 0;

  public synchronized void sum() {
    setSum(getSum() + 1);
    // System.out.println("Sum: " + getSum());
  }

  public void sumInSynchronizedBlock() {
    synchronized (SynchronizedMethods.class) {
      setSum(getSum() + 1);
    }
  }

  public static synchronized void staticSum() {
    staticCount = staticCount + 1;
  }
}
