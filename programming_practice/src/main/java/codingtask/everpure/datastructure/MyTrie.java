package codingtask.everpure.datastructure;

public class MyTrie {

  private static class Node {
    Node[] children;
    boolean isEndOfWord;

    Node() {
      children = new Node[26];
      isEndOfWord = false;
    }
  }

  private Node root;

  public MyTrie() {
    root = new Node();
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

  public boolean contains(String word) {
    Node node = find(word);
    return node != null && node.isEndOfWord;
  }

  public boolean startsWith(String prefix) {
    return find(prefix) != null;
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
      throw new IllegalArgumentException("Input string is null");
    }

    for (int i = 0; i < word.length(); i++) {
      char c = word.charAt(i);

      if (c < 'a' || c > 'z') {
        throw new IllegalArgumentException("Invalid character: " + c);
      }
    }
  }

  static int passed = 0;
  static int failed = 0;

  // Compare expected and actual results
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

  // Check whether an operation throws IllegalArgumentException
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

  public static void main(String[] args) {

    // TEST 1: Basic insertion and searching
    System.out.println("\n=== TEST 1: BASIC OPERATIONS ===");

    MyTrie t1 = new MyTrie();

    t1.insert("cat");
    t1.insert("car");
    t1.insert("dog");

    check("Contains cat", true, t1.contains("cat"));
    check("Contains car", true, t1.contains("car"));
    check("Contains dog", true, t1.contains("dog"));

    check("Does not contain cow", false, t1.contains("cow"));
    check("Starts with ca", true, t1.startsWith("ca"));
    check("Starts with do", true, t1.startsWith("do"));
    check("Missing prefix", false, t1.startsWith("z"));


    // TEST 2: Prefix of an existing word
    System.out.println("\n=== TEST 2: PREFIX SEARCH ===");

    MyTrie t2 = new MyTrie();

    t2.insert("apple");

    check("Contains apple", true, t2.contains("apple"));

    // app exists as a path, but isn't a complete word
    check("Contains app", false, t2.contains("app"));

    // app is a valid prefix
    check("Starts with app", true, t2.startsWith("app"));


    // TEST 3: Word that is a prefix of another word
    System.out.println("\n=== TEST 3: WORD IS A PREFIX ===");

    MyTrie t3 = new MyTrie();

    t3.insert("app");
    t3.insert("apple");

    check("Contains app", true, t3.contains("app"));
    check("Contains apple", true, t3.contains("apple"));

    check("Starts with app", true, t3.startsWith("app"));
    check("Contains apples", false, t3.contains("apples"));


    // TEST 4: Empty string
    System.out.println("\n=== TEST 4: EMPTY STRING ===");

    MyTrie t4 = new MyTrie();

    check("Empty string initially absent",
        false, t4.contains(""));

    check("Empty prefix always exists",
        true, t4.startsWith(""));

    t4.insert("");

    check("Empty string after insertion",
        true, t4.contains(""));

    check("Empty prefix after insertion",
        true, t4.startsWith(""));

    t4.insert("hello");

    check("Empty string remains present",
        true, t4.contains(""));


    // TEST 5: Null and invalid characters
    System.out.println("\n=== TEST 5: INVALID INPUT ===");

    MyTrie t5 = new MyTrie();

    checkException("Insert null",
        () -> t5.insert(null));

    checkException("Contains null",
        () -> t5.contains(null));

    checkException("StartsWith null",
        () -> t5.startsWith(null));

    checkException("Uppercase letters",
        () -> t5.insert("Hello"));

    checkException("Numbers",
        () -> t5.insert("abc123"));

    checkException("Special characters",
        () -> t5.insert("hello!"));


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
}
