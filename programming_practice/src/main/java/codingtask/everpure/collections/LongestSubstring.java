package codingtask.everpure.collections;

import java.util.HashMap;
import java.util.Map;

public class LongestSubstring {

  public static void main(String[] args) {
    test("abcabcbb", 3);
    test("bbbbb", 1);
    test("pwwkew", 3);
    test("", 0);
    test("x", 1);
    test("abcdef", 6);
    test("abcaef", 5);
    test("abba", 2);
  }

  public static int lengthOfLongestSubstring(String s) {
    if (s == null) {
      throw new IllegalArgumentException("Input string is null");
    }

    Map<Character, Integer> lastSeen = new HashMap<>();
    int left = 0;
    int maxLength = 0;

    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (lastSeen.containsKey(c)) {
        left = Math.max(left, lastSeen.get(c) + 1);
      }
      lastSeen.put(c, i);

      maxLength = Math.max(maxLength, i-left+1);
    }
    return maxLength;
  }

  private static void test(String s, int expected) {
    int actual = lengthOfLongestSubstring(s);

    if (actual != expected) {
      throw new AssertionError(
          "Input: " + s +
              ", Expected: " + expected +
              ", Got: " + actual
      );
    }
    System.out.println("PASS: \"" + s + "\" -> " + actual);
  }

}
