package codingtask.everpure;

public class ReverseLinkedList {

  public static void main(String[] args) {
    ListNode head = new ListNode(1);
    head.next = new ListNode(2);
    head.next.next = new ListNode(3);
    System.out.print("Current list :");
    printList(head);

//    ListNode reversedList = reverse(head);
//    System.out.print("Reversed list :");
//    printList(reversedList);

    ListNode recursiveList = reverseRecursively(head);
    System.out.print("Recursively reversed list :");
    printList(recursiveList);

  }

  public static ListNode reverse(ListNode head) {
    ListNode prev = null;
    ListNode current = head;

    while (current != null) {
      ListNode next = current.next;
      current.next = prev;
      prev = current;
      current = next;
    }
    return prev;
  }

  public static ListNode mergeTwoLists(ListNode a, ListNode b) {
    ListNode newHead = new ListNode(0);
    ListNode current = newHead;

    while (a != null && b != null) {
      if (a.val < b.val) {
        current.next = a;
        a = a.next;
      } else {
        current.next = b;
        b = b.next;
      }
      current = current.next;
    }

    if (a != null) {
      current.next = a;
    } else {
      current.next = b;
    }

    return newHead.next;
  }

  public static ListNode reverseRecursively(ListNode head) {
    if (head == null || head.next == null) {
      return head;
    }
    ListNode newHead = reverseRecursively(head.next);
    head.next.next = head;
    head.next = null;
    return newHead;
  }

  public static void printList(ListNode head) {
    while (head != null) {
      System.out.print(head.val + "->");
      head = head.next;
    }
    System.out.println("null");
  }
}

class ListNode {
  int val;
  ListNode next;

  ListNode(int val) {
    this.val = val;
  }
}