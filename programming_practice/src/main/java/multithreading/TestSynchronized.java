package multithreading;

public class TestSynchronized {

  public static void main(String[] args) {

    Object lock = new Object();
    Object lock2 = new Object();
    synchronized (lock) {
      System.out.println("First time acquiring it");

      synchronized (lock2) {
        System.out.println("Entering again");

        synchronized (lock) {
          System.out.println("And again");
        }
      }
    }
  }
}
