package codingtask.everpure.concurrency;

import java.util.concurrent.locks.ReentrantReadWriteLock;

public class MyHashTableReadWriteLock {

  private static class Node {
    int data;
    Node next;

    Node(int data, Node next) {
      this.data = data;
      this.next = next;
    }
  }

  private Node[] table;
  private int size;

  private static final int DEFAULT_CAPACITY = 16;
  private static final double DEFAULT_LOAD_FACTOR = 0.75;

  private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

  public MyHashTableReadWriteLock() {
    table = new Node[DEFAULT_CAPACITY];
    size = 0;
  }

  public int size() {
    lock.readLock().lock();   // acquire the lock first

    try {
      return size;
    } finally {
      lock.readLock().unlock();
    }
  }

  public void clear() {
    lock.writeLock().lock();

    try {
      table = new Node[DEFAULT_CAPACITY];
      size = 0;
    } finally {
      lock.writeLock().unlock();
    }
  }

  public boolean contains(int key) {
    lock.readLock().lock();

    try {
      int index = getIndex(key);
      Node current = table[index];

      while (current != null) {
        if (current.data == key) {
          return true;
        }
        current = current.next;
      }
      return false;
    } finally {
      lock.readLock().unlock();
    }
  }

  public boolean add(int value) {
    lock.writeLock().lock();

    try {
      if (contains(value)) {
        return false;
      }

      resize();

      int index = getIndex(value);
      Node newNode = new Node(value, table[index]);
      table[index] = newNode;
      size++;
      return true;
    } finally {
      lock.writeLock().unlock();
    }
  }

  public boolean remove(int value) {
    lock.writeLock().lock();

    try {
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
    } finally {
      lock.writeLock().unlock();
    }
  }

  // Caller must hold the write lock.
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
