package multithreading.basics;

public class TestThread {

  public static void main(String[] args) {
    MyThread myThread = new MyThread();
    MyThread myThread2 = new MyThread();

    myThread.start();
    myThread2.start();

    var rt = new RunnableThread();
    Thread t = new Thread(rt);
    Thread t2 = new Thread(rt);
    t.start();
    t2.start();
  }
}

class MyThread extends Thread {

  @Override
  public void run() {
    for (int i = 1; i <= 5; i++) {
      System.out.println(Thread.currentThread().getName() + " printing: " + i);
      try {
        Thread.sleep(500); // Simulate work with a delay
      } catch (InterruptedException e) {
        System.out.println("Thread interrupted: " + e.getMessage());
      }
    }
  }
}

class RunnableThread implements Runnable {
  @Override
  public void run() {
    for (int i = 1; i <= 5; i++) {
      System.out.println(Thread.currentThread().getName() + " printing: " + i);
      try {
        Thread.sleep(500);
      } catch (InterruptedException e) {
        System.out.println("Thread interrupted: " + e.getMessage());
      }
    }
  }
}