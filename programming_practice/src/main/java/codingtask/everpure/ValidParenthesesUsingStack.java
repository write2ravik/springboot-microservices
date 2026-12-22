package codingtask.everpure;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Stack;

public class ValidParenthesesUsingStack {

  public static void main(String[] args) {
    String parentheses = "([{}])";
    var result = isParenthesesValid(parentheses);
    System.out.println(result);
  }

  private static boolean isParenthesesValid(String parentheses) {
    if (parentheses == null) {
      throw new IllegalArgumentException("Input is null");
    }
    if (parentheses.length() % 2 != 0) {
      return false;
    }

    Deque<Character> stack = new ArrayDeque<>();
    //Stack<Character> stack = new Stack<>();
    for (char c : parentheses.toCharArray()) {
      if (c == '(' || c == '[' || c == '{') {
        stack.push(c);
      } else {
        if (stack.isEmpty()) {
          return false;
        }

        char top = stack.pop();

        if (c == ')' && top != '(') {
          return false;
        }
        if (c == '}' && top != '{') {
          return false;
        }
        if (c == ']' && top != '[') {
          return false;
        }
      }
    }
    return stack.isEmpty();
  }
}
