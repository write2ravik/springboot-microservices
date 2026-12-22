package codingtask.everpure;

public class MemorizedFibonacci {

  public static void main(String[] args) {
    check(memorizedFibonacci(0) == 0, "fib(0)");
    check(memorizedFibonacci(1) == 1, "fib(1)");
    check(memorizedFibonacci(6) == 8, "fib(6)");
    check(memorizedFibonacci(92) == 7540113804746346429L, "fib(92) largest that fits");

    try {
      memorizedFibonacci(93);
      check(false, "expected overflow");
    } catch (ArithmeticException expected) {
    }

    try {
      memorizedFibonacci(-5);
      check(false, "expected IllegalArgumentException");
    } catch (IllegalArgumentException expected) {
    }

    System.out.println("All tests passed");
  }

  public static long memorizedFibonacci(int n) {
    if (n < 0) {
      throw new IllegalArgumentException("Please enter a positive number");
    }

    long[] memory = new long[n + 1];

    return fibHelper(n, memory);
  }

  private static long fibHelper(int n, long[] memory) {
    if (n <= 1) {
      return n;
    }

    if (memory[n] != 0) {
      return memory[n];
    }

    memory[n] = Math.addExact(fibHelper(n - 1, memory),
        fibHelper(n - 2, memory));

    return memory[n];
  }

  private static void check(boolean ok, String msg) {
    if (!ok) {
      throw new AssertionError(msg);
    }
  }

}
