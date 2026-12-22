package codingtask.everpure;

import java.util.ArrayDeque;
import java.util.Deque;

public class ValidParenthesesUsingDqueue {
  public static void main(String[] args) {
    String parentheses = "([{}])";
    var result = isParenthesesValid(parentheses);
    System.out.println(result);
  }

  public static boolean isParenthesesValid(String input) {
    if (input == null) {
      throw new IllegalArgumentException("Input cannot be null");
    }
    if (input.length() % 2 != 0) {
      return false;
    }

    Deque<Character> queue = new ArrayDeque<>();
    for (char c : input.toCharArray()) {
      switch (c) {
        case '(' -> queue.push(')');
        case '{' -> queue.push('}');
        case '[' -> queue.push(']');
        case ')', '}', ']'-> {
          if (queue.isEmpty() || queue.pop() != c) {
            return false;
          }
        }
        default -> throw new IllegalArgumentException("Unexpected value: " + c);
      }
    }
    return queue.isEmpty();
  }
}
