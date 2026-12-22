package codingtask;

import java.util.ArrayDeque;
import java.util.Queue;

public class Event {

  private Queue<Runnable> queue = new ArrayDeque<>(); // assume we use ThreadSafe collection
  volatile private boolean started = false;

  public void registerCallback(Runnable r) {
    queue.add(r);
    processCallback();
  }

  public void trigger() {
    started = true;
    processCallback();
  }

  private void processCallback() {
    while (!queue.isEmpty() && started) {
      var runnable = queue.poll();
      if (runnable != null) {
        runnable.run();
      }
    }
  }
}
