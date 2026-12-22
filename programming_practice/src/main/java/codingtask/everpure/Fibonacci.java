package codingtask.everpure;

public class Fibonacci {

  public static void main(String[] args) {

    long output = simpleFibonacci(6);
    System.out.println(output);

    long o1 = naiveRecursionFibonacci(6);
    System.out.println(o1);

    long o2 = memoRecursionFibonacci(6);
    System.out.println(o2);
  }

  public static long simpleFibonacci(int n) {
    if (n < 0) {
      return 0;
    }

    long a = 0, b = 1;
    for (int i = 1; i < n; i++) {
      long sum = a + b;
      a = b;
      b = sum;
    }
    return b;
  }

  public static long naiveRecursionFibonacci(int n) {
    if (n <= 1) {
      return n;
    }

    return naiveRecursionFibonacci(n - 1) + naiveRecursionFibonacci(n - 2);
  }

  public static long memoRecursionFibonacci(int n) {
    if (n < 0) {
      throw new IllegalArgumentException("Wrong input");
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

    memory[n] = Math.addExact(fibHelper(n - 1, memory), fibHelper(n - 2, memory));
    return memory[n];
  }
}
