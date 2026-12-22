package multithreading.basics;

public class VolatileExample {

  private volatile boolean flag = false;

  public void writer() {
    // System.out.println("writer");
    flag = true; // Write visible to all threads
  }

  public void reader() {
    if (flag) {
      System.out.println("Flag is true");
    } else {
      System.out.println("Flag is false");
    }
  }

  public static void main(String[] args) {
    VolatileExample example = new VolatileExample();
    Thread writer = new Thread(() -> example.writer());
    Thread reader = new Thread(() -> example.reader());
    writer.start();
    reader.start();
  }
}
