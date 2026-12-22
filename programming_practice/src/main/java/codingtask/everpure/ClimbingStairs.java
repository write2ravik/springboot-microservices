package codingtask.everpure;

import java.util.Arrays;

public class ClimbingStairs {

  // VERSION 1 : Top-down recursion with memorization
  public static long climbStairsTopDown(int n) {
    validateInput(n);

    long[] memory = new long[n+1];
    Arrays.fill(memory, -1);
    return calculateStairs(n, memory);
  }

  private static long calculateStairs(int n, long[] memory) {
    if (n == 0 || n == 1) {
      return 1;
    }

    if (memory[n] != -1) {
      return memory[n];
    }

    long oneStep = calculateStairs(n - 1, memory);
    long twoStep = calculateStairs(n - 2, memory);
    memory[n] = checkedAdd(oneStep, twoStep);
    return memory[n];
  }

  // VERSION 2 : iterative, O(1) auxiliary space.
  public static long climbStairsIterative(int n) {
    validateInput(n);

    if (n == 0 || n == 1) {
      return 1;
    }

    long prev1 = 1;
    long prev2 = 1;

    for (int i = 1; i < n; i++) {
      long current = checkedAdd(prev1, prev2);
      prev2 = prev1;
      prev1 = current;
    }

    return prev1;
  }

  private static void validateInput(int n) {
    if (n < 0) {
      throw new IllegalArgumentException("Invalid input");
    }

    if (n > 91) {
      throw new IllegalArgumentException("Result does not fit in a long");
    }
  }

  private static long checkedAdd(long a, long b) {
    if (a > Long.MAX_VALUE - b) {
      throw new IllegalArgumentException("long overflow");
    }

    return a + b;
  }

  // TESTS
  public static void main(String[] args) {

    testBoth(0, 1);
    testBoth(1, 1);
    testBoth(2, 2);
    testBoth(10, 89);
    testBoth(91, 7_540_113_804_746_346_429L);

    testException("negative input", -1, IllegalArgumentException.class);
    testException("overflow boundary",92,ArithmeticException.class);
  }

  private static void testBoth(int n, long expected) {
    long topDown = climbStairsTopDown(n);
    long iterative = climbStairsIterative(n);

    boolean passed = topDown == expected && iterative == expected;

    System.out.println(
        "n = " + n
            + ", expected = " + expected
            + ", top-down = " + topDown
            + ", iterative = " + iterative
            + " -> " + (passed ? "PASS" : "FAIL")
    );
  }

  private static void testException(
      String description,
      int n,
      Class<? extends Exception> expectedException
  ) {
    try {
      climbStairsTopDown(n);
      System.out.println(description + " -> FAIL");
    } catch (Exception e) {
      boolean passed = expectedException.isInstance(e);
      System.out.println(
          description + " -> "
              + (passed ? "PASS" : "FAIL")
              + " (" + e.getClass().getSimpleName() + ")"
      );
    }

    try {
      climbStairsIterative(n);
      System.out.println(description + " iterative -> FAIL");
    } catch (Exception e) {
      boolean passed = expectedException.isInstance(e);
      System.out.println(
          description + " iterative -> "
              + (passed ? "PASS" : "FAIL")
              + " (" + e.getClass().getSimpleName() + ")"
      );
    }
  }
}
