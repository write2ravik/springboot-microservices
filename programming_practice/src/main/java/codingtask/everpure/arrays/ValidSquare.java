package codingtask.everpure.arrays;

import java.util.Arrays;

public class ValidSquare {

  public static void main(String[] args) {
    // 1. Normal square
    System.out.println(validSquare(
        new int[]{0, 0},
        new int[]{1, 1},
        new int[]{1, 0},
        new int[]{0, 1}
    )); // true

    // 2. Shuffled square
    System.out.println(validSquare(
        new int[]{1, 0},
        new int[]{0, 0},
        new int[]{0, 1},
        new int[]{1, 1}
    )); // true

    // 3. Rhombus, not square
    System.out.println(validSquare(
        new int[]{0, 0},
        new int[]{2, 1},
        new int[]{4, 0},
        new int[]{2, -1}
    )); // false

    // 4. Rectangle, not square
    System.out.println(validSquare(
        new int[]{0, 0},
        new int[]{3, 0},
        new int[]{3, 2},
        new int[]{0, 2}
    )); // false

    // 5. All points equal
    System.out.println(validSquare(
        new int[]{1, 1},
        new int[]{1, 1},
        new int[]{1, 1},
        new int[]{1, 1}
    )); // false

    // 6. Large coordinates
    System.out.println(validSquare(
        new int[]{0, 0},
        new int[]{2_000_000_000, 0},
        new int[]{2_000_000_000, 2_000_000_000},
        new int[]{0, 2_000_000_000}
    )); // true
  }

  public static boolean validSquare(int[] p1, int[] p2, int[] p3, int[] p4) {

    // validate all input
    validatePoint(p1);
    validatePoint(p2);
    validatePoint(p3);
    validatePoint(p4);

    int[][] points = {p1, p2, p3, p4};
    long[] distance = new long[6];
    int index = 0;

    for (int i = 0; i < points.length; i++) {
      for (int j = i + 1; j < points.length; j++) {
        distance[index] = distance(points[i], points[j]);
        index++;
      }
    }

    Arrays.sort(distance);
    if (distance[0] == 0) {
      return false;
    }

    return distance[0] == distance[1]
        && distance[1] == distance[2]
        && distance[2] == distance[3]
        && distance[4] == distance[5];
  }

  private static long distance(int[] a, int[] b) {
    long x = a[0] - b[0];
    long y = a[1] - b[1];

    return x * x + y * y;
  }

  private static void validatePoint(int[] p) {
    if (p == null || p.length != 2) {
      throw new IllegalArgumentException("invalid point");
    }
  }
}
