package codingtask.everpure.datastructure;

import java.util.ArrayDeque;
import java.util.Deque;

public class MinStack {
  private final Deque<Integer> stack;
  private final Deque<Integer> minStack;

  public MinStack() {
    stack = new ArrayDeque<>();
    minStack = new ArrayDeque<>();
  }

  public void push(int x) {
    stack.push(x);

    if (minStack.isEmpty()) {
      minStack.push(x);
    } else {
      int currentMin = minStack.peek();
      minStack.push(Math.min(currentMin, x));
    }
  }

  public int pop() {
    if (stack.isEmpty()) {
      throw new IllegalStateException("Stack is empty");
    }

    minStack.pop();
    return stack.pop();
  }

  public int top() {
    if (stack.isEmpty()) {
      throw new IllegalStateException("Stack is empty");
    }

    return stack.peek();
  }

  public int getMin() {
    if (stack.isEmpty()) {
      throw new IllegalStateException("Stack is empty");
    }

    return minStack.peek();
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
    System.out.println(message);
  }

  private static void checkThrows(Runnable operation) {
    try {
      operation.run();
      throw new AssertionError("Expected IllegalStateException");
    } catch (IllegalStateException expected) {
      // Expected exception
    }
  }

  public static void main(String[] args) {

    // Test 1: Push 5, 3, 7
    MinStack s1 = new MinStack();

    s1.push(5);
    s1.push(3);
    s1.push(7);

    check(s1.getMin() == 3, "Minimum should be 3");

    // Test 2: Pop 7, then pop 3
    check(s1.pop() == 7, "Popped value should be 7");
    check(s1.pop() == 3, "Popped value should be 3");
    check(s1.getMin() == 5, "Minimum should now be 5");

    // Test 3: Duplicate minimums
    MinStack s2 = new MinStack();

    s2.push(2);
    s2.push(2);

    check(s2.pop() == 2, "Should pop 2");
    check(s2.getMin() == 2,
        "Minimum should still be 2");

    // Test 4: Empty stack exceptions
    MinStack s3 = new MinStack();

    checkThrows(() -> s3.pop());
    checkThrows(() -> s3.top());
    checkThrows(() -> s3.getMin());

    // Test 5: Push one value and pop it
    MinStack s4 = new MinStack();

    s4.push(10);

    check(s4.top() == 10, "Top should be 10");
    check(s4.getMin() == 10, "Minimum should be 10");
    check(s4.pop() == 10, "Should pop 10");

    checkThrows(() -> s4.top());
    checkThrows(() -> s4.getMin());

    // Test 6: Negative values
    MinStack s5 = new MinStack();

    s5.push(-2);
    s5.push(0);
    s5.push(-5);

    check(s5.getMin() == -5, "Minimum should be -5");

    s5.pop();

    check(s5.getMin() == -2,
        "Minimum should return to -2");
  }
}
