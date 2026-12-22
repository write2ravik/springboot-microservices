package multithreading.basics;

public class DeadlockExample {

  public static void main(String[] args) {
    Object lock1 = new Object();
    Object lock2 = new Object();

   Thread t1 = new Thread(() -> {
      synchronized (lock1) {
        System.out.println("T1 locked resource1");
        try {
          Thread.sleep(100);
        } catch (InterruptedException e) {}
        synchronized (lock2) {
          System.out.println("T1 locked resource2");
        }
      }
    });

    Thread t2 = new Thread(() -> {
      synchronized (lock2) {
        System.out.println("T2 locked resource1");
        try {
          Thread.sleep(100);
        } catch (InterruptedException e) {}
        synchronized (lock1) {
          System.out.println("T2 locked resource2");
        }
      }
    });

    t1.start();
    t2.start();
  }
}
