package codingtask.everpure.datastructure;

import java.util.ArrayList;
import java.util.List;

public class MyTrieAutoComplete {

  private static class Node {
    Node[] children;
    boolean isEndOfWord;

    Node() {
      children = new Node[26];
      isEndOfWord = false;
    }
  }

  private Node root;

  public MyTrieAutoComplete() {
    root = new Node();
  }

  public boolean contains(String word) {
    Node node = find(word);
    return node != null && node.isEndOfWord;
  }

  public boolean startsWith(String prefix) {
    return find(prefix) != null;
  }

  public void insert(String word) {
    validate(word);

    Node current = root;
    for (int i = 0; i < word.length(); i++) {
      int index = word.charAt(i) - 'a';

      if (current.children[index] == null) {
        current.children[index] = new Node();
      }
      current = current.children[index];
    }
    current.isEndOfWord = true;
  }

  List<String> autocomplete(String prefix, int limit) {
    validate(prefix);

    List<String> result = new ArrayList<>();
    if (limit < 0) {
      return result;
    }

    Node prefixNode = find(prefix);
    if (prefixNode == null) {
      return result;
    }

    StringBuilder current = new StringBuilder(prefix);
    dfs(prefixNode, current, result, limit);

    return result;
  }

  private void dfs(Node node, StringBuilder currentWord, List<String> result, int limit) {
    if (result.size() >= limit) {
      return;
    }

    if (node.isEndOfWord) {
      result.add(currentWord.toString());
      if (result.size() >= limit) {
        return;
      }
    }

    for (int i = 0; i < 26; i++) {

      if (node.children[i] != null) {

        // Append the next character
        currentWord.append((char) ('a' + i));

        // Explore the child
        dfs(
            node.children[i],
            currentWord,
            result,
            limit
        );

        // Remove the character before exploring
        // the next sibling
        currentWord.deleteCharAt(currentWord.length() - 1);

        // Stop early if enough results were found
        if (result.size() >= limit) {
          return;
        }
      }
    }
  }

  private Node find(String word) {
    validate(word);

    Node current = root;
    for (int i = 0; i < word.length(); i++) {
      int index = word.charAt(i) - 'a';

      if (current.children[index] == null) {
        return null;
      }
      current = current.children[index];
    }
    return current;
  }

  private void validate(String word) {
    if (word == null) {
      throw new IllegalArgumentException("Input is null");
    }

    for (int i = 0; i < word.length(); i++) {
      char c = word.charAt(i);

      if (c < 'a' || c > 'z') {
        throw new IllegalArgumentException("Invlaid char");
      }
    }
  }

  static int passed = 0;
  static int failed = 0;

  public static void main(String[] args) {

    passed = 0;
    failed = 0;

    // TEST 1: Prefix is itself a complete word
    System.out.println("\n=== TEST 1: PREFIX IS A WORD ===");

    MyTrieAutoComplete t1 = new MyTrieAutoComplete();

    t1.insert("app");
    t1.insert("apple");
    t1.insert("application");

    check(
        "Prefix word included",
        List.of("app", "apple", "application"),
        t1.autocomplete("app", 10)
    );

    check(
        "app is a complete word",
        true,
        t1.contains("app")
    );


    // TEST 2: Limit smaller than matching words
    System.out.println("\n=== TEST 2: LIMIT ===");

    MyTrieAutoComplete t2 = new MyTrieAutoComplete();

    t2.insert("apple");
    t2.insert("application");
    t2.insert("apply");
    t2.insert("apt");

    check(
        "Return only first 2 matches",
        List.of("apple", "application"),
        t2.autocomplete("app", 2)
    );

    check(
        "Limit zero",
        List.of(),
        t2.autocomplete("app", 0)
    );

    check(
        "Negative limit",
        List.of(),
        t2.autocomplete("app", -5)
    );


    // TEST 3: Empty prefix
    System.out.println("\n=== TEST 3: EMPTY PREFIX ===");

    MyTrieAutoComplete t3 = new MyTrieAutoComplete();

    t3.insert("banana");
    t3.insert("apple");
    t3.insert("app");
    t3.insert("apt");
    t3.insert("cat");

    check(
        "Empty prefix returns first 3 alphabetically",
        List.of("app", "apple", "apt"),
        t3.autocomplete("", 3)
    );

    check(
        "Empty prefix returns all words",
        List.of("app", "apple", "apt", "banana", "cat"),
        t3.autocomplete("", 10)
    );


    // TEST 4: Alphabetical order and missing prefix
    System.out.println("\n=== TEST 4: ORDER AND MISSING PREFIX ===");

    MyTrieAutoComplete t4 = new MyTrieAutoComplete();

    t4.insert("car");
    t4.insert("cat");
    t4.insert("cart");
    t4.insert("apple");
    t4.insert("application");
    t4.insert("app");

    check(
        "Alphabetical order",
        List.of("app", "apple", "application",
            "car", "cart", "cat"),
        t4.autocomplete("", 10)
    );

    check(
        "Missing prefix returns empty list",
        List.of(),
        t4.autocomplete("xyz", 10)
    );

    checkException(
        "Null prefix throws exception",
        () -> t4.autocomplete(null, 5)
    );


    // FINAL SUMMARY
    System.out.println("\n========== FINAL SUMMARY ==========");

    System.out.println("Passed: " + passed);
    System.out.println("Failed: " + failed);
    System.out.println("Total:  " + (passed + failed));

    if (failed == 0) {
      System.out.println("ALL TESTS PASSED!");
    } else {
      System.out.println("SOME TESTS FAILED!");
    }
  }

  public static void check(
      String name,
      Object expected,
      Object actual
  ) {
    if (expected.equals(actual)) {
      System.out.println("[PASS] " + name);
      passed++;
    } else {
      System.out.println(
          "[FAIL] " + name
              + " | Expected: " + expected
              + " | Actual: " + actual
      );
      failed++;
    }
  }

  public static void checkException(
      String name,
      Runnable operation
  ) {
    try {
      operation.run();
      System.out.println("[FAIL] " + name
          + " | Expected IllegalArgumentException");
      failed++;

    } catch (IllegalArgumentException e) {
      System.out.println("[PASS] " + name);
      passed++;

    } catch (Exception e) {
      System.out.println("[FAIL] " + name
          + " | Wrong exception: " + e);
      failed++;
    }
  }

}
