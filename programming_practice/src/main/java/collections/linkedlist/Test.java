package collections.linkedlist;

public class Test {
  public static void main(String[] args) {
    MyLinkedList list = new MyLinkedList();
    list.print();

    list.append(1);
    list.append(2);
    list.append(3);
    list.append(4);
    list.append(5);
    list.append(6);
    list.append(7);
    list.createCycle(6);
    System.out.println(list.hasCycle(list.head));
   // list.print();

//    list.prepend(0);
//    list.prepend(1);
//    list.print();
//
//    list.deleteWithValue(1);
//    list.print();
  }
}

class Node {
  int data;
  Node next;

  public Node(int data) {
    this.data = data;
  }
}

class MyLinkedList {
  Node head;

  public void append(int data) {
    Node newNode = new Node(data);
    if (head == null) {
      head = newNode;
      return;
    }
    Node current = head;
    while (current.next != null) {
      current = current.next;
    }
    current.next = newNode;
  }

  public void prepend(int data) {
    Node newHead = new Node(data);
    newHead.next = head;
    head = newHead;
  }

  public void deleteWithValue(int data) {
    if (head == null) return;

    if (head.data == data) {
      head = head.next;
    }

    Node current = head;
    while (current.next != null) {
      if (current.next.data == data) {
        current.next = current.next.next;
        return;
      }
      current = current.next;
    }
  }

  public boolean hasCycle(Node head) {
    if (head == null) return false;
    Node slow = head;
    Node fast = head.next;
    while (fast != null && fast.next != null && slow != null) {
      slow = slow.next;
      fast = fast.next.next;
      if (slow == fast) return true;
    }
    return false;
  }

  public void print() {
    if (head == null) {
      System.out.println("List is empty!");
      return;
    }
    Node current = head;
    while (current != null) {
      System.out.print(current.data + "->");
      current = current.next;
    }
    System.out.println();
  }

  public void createCycle(int targetValue) {
    if (head == null) return;

    Node target = null;
    Node current = head;

    // Find the node to connect back to
    while (current.next != null) {
      if (current.data == targetValue) {
        target = current;
      }
      current = current.next;
    }

    // Check the last node too
    if (current.data == targetValue) {
      target = current;
    }

    if (target != null) {
      current.next = target;
    }
  }
}