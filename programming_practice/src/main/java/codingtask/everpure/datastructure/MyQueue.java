package codingtask.everpure.datastructure;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;

public class MyQueue {
  private final Deque<Integer> inStack = new ArrayDeque<>();
  private final Deque<Integer> outStack = new ArrayDeque<>();

  public void push(int x) {
    inStack.push(x);
  }

  public int pop() {
    transferElements();

    if (outStack.isEmpty()) {
      throw new NoSuchElementException("Queue is empty");
    }
    return outStack.pop();
  }

  public int peek() {
    transferElements();
    if (outStack.isEmpty()) {
      throw new NoSuchElementException("Queue is empty");
    }
    return outStack.peek();
  }

  public boolean isEmpty() {
    return inStack.isEmpty() && outStack.isEmpty();
  }

  private void transferElements() {
    if (outStack.isEmpty()) {
      while (!inStack.isEmpty()) {
        outStack.push(inStack.pop());
      }
    }
  }

  public static void main(String[] args) {
    MyQueue myQueue = new MyQueue();
    myQueue.push(1);
    myQueue.push(2);

    check(myQueue.peek() == 1, "peek 1");
    check(myQueue.pop() == 1, "pop 1");
    check(!myQueue.isEmpty(), "false");
    check(myQueue.pop() == 2, "pop 2");
    check(myQueue.isEmpty(), "true");

    // Test 2: Interleaved push and pop
    MyQueue q2 = new MyQueue();

    q2.push(1);
    q2.push(2);

    check(q2.pop() == 1, "Interleaved: pop returns 1");

    q2.push(3);

    check(q2.pop() == 2, "Interleaved: pop returns 2");
    check(q2.pop() == 3, "Interleaved: pop returns 3");
    check(q2.isEmpty(), "Interleaved: queue empty");

    // Test 3: Pop on empty queue
    MyQueue q3 = new MyQueue();

    boolean exceptionThrown = false;

    try {
      q3.pop();
    } catch (NoSuchElementException e) {
      exceptionThrown = true;
    }

    check(exceptionThrown, "Pop on empty throws exception");

    // Test 4: Peek must not remove element
    MyQueue q4 = new MyQueue();

    q4.push(10);
    q4.push(20);

    check(q4.peek() == 10, "Peek returns 10");
    check(q4.peek() == 10, "Repeated peek still returns 10");
    check(q4.pop() == 10, "Peek did not remove 10");
    check(q4.pop() == 20, "Next element is 20");

    // Test 5: Peek on empty queue
    boolean peekException = false;

    try {
      q4.peek();
    } catch (NoSuchElementException e) {
      peekException = true;
    }

    check(peekException, "Peek on empty throws exception");
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError("FAIL: " + message);
    }
    System.out.println("PASS: " + message);
  }
}
