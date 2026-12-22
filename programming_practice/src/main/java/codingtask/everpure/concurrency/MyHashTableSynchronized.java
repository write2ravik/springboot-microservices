package codingtask.everpure.concurrency;

public class MyHashTableSynchronized {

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

  public MyHashTableSynchronized() {
    table = new Node[DEFAULT_CAPACITY];
    size = 0;
  }

  public synchronized int size() {
    return size;
  }

  public synchronized void clear() {
    size = 0;
    table = new Node[DEFAULT_CAPACITY];
  }

  public synchronized boolean contains(int key) {
    int index = getIndex(key);
    Node current = table[index];

    while (current != null) {
      if (current.data == key) {
        return true;
      }
      current = current.next;
    }
    return false;
  }

  public synchronized boolean add(int value) {
    if (contains(value)) {
      return false;
    }

    resize();

    int index = getIndex(value);
    Node newNode = new Node(value, table[index]);
    table[index] = newNode;
    size++;
    return true;
  }

  public synchronized boolean remove(int value) {
    if (!contains(value)) {
      return false;
    }

    int index = getIndex(value);
    Node current = table[index];
    Node previous = null;

    while (current != null) {
      if (current.data == value) {
        if (previous == null) {
          // this is first node
          table[index] = current.next;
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

  private int getIndex(int key) {
    return Math.floorMod(key, table.length);
  }

}
