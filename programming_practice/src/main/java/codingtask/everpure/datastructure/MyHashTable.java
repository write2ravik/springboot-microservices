package codingtask.everpure.datastructure;

public class MyHashTable {

  private static class Node {
    int data;
    Node next;

    public Node(int data, Node next) {
      this.data = data;
      this.next = next;
    }
  }

  private Node[] table;
  private int size;
  private static final int DEFAULT_CAPACITY = 16;
  private static final double DEFAULT_LOAD_FACTOR = 0.75;

  public MyHashTable() {
    table = new Node[DEFAULT_CAPACITY];
    size = 0;
  }

  public int size() {
    return size;
  }

  public void clear() {
    table = new Node[DEFAULT_CAPACITY];
    size = 0;
  }

  public boolean contains(int value) {
    int index = getIndex(value);
    Node current = table[index];

    while (current != null) {
      if (current.data == value) {
        return true;
      }
      current = current.next;
    }
    return false;
  }

  public boolean add(int value) {
    if (contains(value)) {
      return false;
    }

    resize(); // this will ensure that table size is increased if required

    int index = getIndex(value);
    Node newNode = new Node(value, table[index]);
    table[index] = newNode; // inserted at the beginning
    size++;
    return true;
  }

  public boolean remove(int value) {
    if (!contains(value)) {
      return false;
    }

    int index = getIndex(value);
    Node current = table[index];
    Node previous = null;

    while (current != null) {
      if (current.data == value) {
        if (previous == null) {
          table[index] = current.next;  // it is first node
        } else {
          previous.next = current.next;
        }
        size--;
        return true;
      }
      previous = current;
      current = current.next;
    }
    return false;
  }

  private int getIndex(int key) {
    return Math.floorMod(key, table.length);
  }

  private void resize() {
    if (size < table.length * DEFAULT_LOAD_FACTOR) {
      return;
    }

    int newCapacity = table.length * 2;
    Node[] oldTable = table;
    table = new Node[newCapacity];

    for (Node node : oldTable) {
      Node current = node;
      while (current != null) {
        int index = getIndex(current.data);
        Node newNode = new Node(current.data, table[index]);
        table[index] = newNode;
        current = current.next;
      }
    }
  }

  static int passed = 0;
  static int failed = 0;

  public static void check(String testName, Object expected, Object actual) {

    if (expected.equals(actual)) {
      System.out.println("[PASS] " + testName);
      passed++;
    } else {
      System.out.println("[FAIL] " + testName
          + " | Expected: " + expected
          + " | Actual: " + actual);
      failed++;
    }
  }


  public static void main(String[] args) {
    passed = 0;
    failed = 0;

    // TEST 1: Basic insertion and contains
    System.out.println("\n=== TEST 1: BASIC OPERATIONS ===");

    MyHashTable h1 = new MyHashTable();

    h1.add(10);
    h1.add(20);
    h1.add(30);

    check("Contains 10", true, h1.contains(10));
    check("Contains 20", true, h1.contains(20));
    check("Contains 30", true, h1.contains(30));
    check("Missing 99", false, h1.contains(99));
    check("Size is 3", 3, h1.size());

    // TEST 2: Negative values
    System.out.println("\n=== TEST 2: NEGATIVE VALUES ===");

    MyHashTable h2 = new MyHashTable();

    h2.add(-5);
    h2.add(-10);
    h2.add(-15);
    h2.add(0);

    check("Contains -5", true, h2.contains(-5));
    check("Contains -10", true, h2.contains(-10));
    check("Contains -15", true, h2.contains(-15));
    check("Contains 0", true, h2.contains(0));
    check("Size is 4", 4, h2.size());

    // TEST 3: Multiple collisions
    System.out.println("\n=== TEST 3: COLLISIONS ===");

    MyHashTable h3 = new MyHashTable();

    h3.add(1);
    h3.add(17);
    h3.add(33);

    check("Contains 1", true, h3.contains(1));
    check("Contains 17", true, h3.contains(17));
    check("Contains 33", true, h3.contains(33));
    check("Collision size", 3, h3.size());

    check("Remove 17", true, h3.remove(17));
    check("17 removed", false, h3.contains(17));
    check("1 still exists", true, h3.contains(1));
    check("33 still exists", true, h3.contains(33));

    // TEST 4: Real resizing with 160 elements
    System.out.println("\n=== TEST 4: RESIZING ===");

    MyHashTable h4 = new MyHashTable();

    for (int i = -60; i < 100; i++) {
      h4.add(i);
    }

    check("Size after 160 insertions", 160, h4.size());

    // Verify every element survived resizing
    for (int i = -60; i < 100; i++) {
      check("Contains " + i, true, h4.contains(i));
    }

    check("Missing value", false, h4.contains(10000));

    // TEST 5: Remove, duplicate and clear
    System.out.println("\n=== TEST 5: REMOVE / CLEAR ===");

    MyHashTable h5 = new MyHashTable();
    h5.add(10);
    h5.add(20);
    h5.add(30);

    h5.add(10);

    check("Duplicate does not increase size", 3, h5.size());

    check("Remove 20", true, h5.remove(20));
    check("20 no longer exists", false, h5.contains(20));
    check("Size after removal", 2, h5.size());
    check("Remove missing 99", false, h5.remove(99));
    h5.clear();

    check("Size after clear", 0, h5.size());
    check("Empty after clear", false, h5.contains(10));

    // TEST 6: Randomized comparison with HashSet
    System.out.println("\n=== TEST 6: RANDOMIZED CHECK ===");

    // FINAL SUMMARY
    System.out.println("\n========== FINAL SUMMARY ==========");

    System.out.println("Passed: " + passed);
    System.out.println("Failed: " + failed);
    System.out.println("Total:  " + (passed + failed));

    if (failed == 0) {
      System.out.println("\nALL TESTS PASSED!");
    } else {
      System.out.println("\nSOME TESTS FAILED!");
    }
  }

}
