package memorymgmt;

import java.util.ArrayList;
import java.util.List;

public class AllocationLab {

  public static void main(String[] args) {
    String mode = args.length == 0 ? "churn" : args[0];
    int count = 1_000_000;

    List<byte[]> retained = new ArrayList<>();

    long start = System.nanoTime();

    for (int i = 0; i < count; i++) {
      byte[] data = new byte[128];
      data[0] = (byte) i;

      if ("retain".equals(mode)) {
        retained.add(data);
      }
    }

    long elapsed = System.nanoTime() - start;

    System.out.printf(
        "Mode=%s, elapsed=%.2f ms, retained=%d%n",
        mode,
        elapsed / 1_000_000.0,
        retained.size()
    );
  }

}
