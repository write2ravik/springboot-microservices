package codingtask.everpure.datastructure;

import java.util.Arrays;

public class MyCustomSet {

  private static final int INITIAL_CAPACITY = 8;
  private static final int MAXIMUM_CAPACITY = Integer.MAX_VALUE - 8;

  int[] data = new int[INITIAL_CAPACITY];
  int size;

  public int size() {
    return size;
  }

  public void clear() {
    size = 0;
  }

  public boolean contains(int n) {
    int index = indexOf(n);
    return index != -1;
  }

  public boolean remove(int n) {
    int index = indexOf(n);
    if (index < 0) {
      return false;
    }
    data[index] = data[--size];
    return true;
  }

  public boolean add(int n) {
    var index = indexOf(n);
    if (index >= 0) {
      return false;
    }

    ensureCapacity();
    data[size++] = n;
    return true;
  }

  private void ensureCapacity() {
    if (size < data.length) {
      return;
    }

    if (data.length >= MAXIMUM_CAPACITY) {
      throw new IllegalStateException("Set is full");
    }

    long doubled = data.length * 2L;
    int newCapacity = (int) Math.min(doubled, MAXIMUM_CAPACITY);
    data = Arrays.copyOf(data, newCapacity);
  }

  private int indexOf(int n) {
    for (int i= 0; i < size; i++) {
      if (data[i] == n) {
        return i;
      }
    }
    return -1;
  }

  private static void check(boolean cond, String msg) {
    if (!cond) {
      throw new AssertionError(msg);
    }
  }

  public static void main(String[] args) {
    MyCustomSet set = new MyCustomSet();

    check(set.size() == 0, "Set is empty");
    check(!set.contains(0), "empty contains");
    check(!set.remove(0), "nothing to remove");

    check(set.add(5), "first add");
    check(!set.add(5), "duplicate add returns false");
    check(set.size() == 1, "size after duplicate");

    check(!set.remove(99), "remove missing");
    check(set.size() == 1 && set.contains(5), "unchanged after failed remove");

    // negatives, zero and growth past initial capacity
    for (int i = -10; i < 100; i++) {
      set.add(i);
    }
    check(set.size() == 110, "size after growth: " + set.size());

    // remove from the middle keeps the rest intact
    check(set.remove(0), "remove 0");
    check(!set.contains(0), "0 gone");
    check(set.contains(99) && set.contains(-10), "others intact");

    // clear then reuse
    set.clear();
    check(set.size() == 0 && !set.contains(5), "after clear");
    check(set.add(5) && set.size() == 1, "reuse after clear");

    System.out.println("All tests passed");
  }
}
