package codingtask;

import java.util.HashSet;
import java.util.Set;

public class CheckDuplicateInArray {

  public static void main(String[] args) {
    int[] arr = {1,2,3,4,10,6,7,71,9};

    boolean isDuplicate = checkDuplicateUsingSet(arr);
    System.out.println("Duplicate : " + isDuplicate);
  }

  public static boolean checkDuplicateNumber(int[] arr) {
    for (int i = 0; i < arr.length; i++) {
      for (int j = i + 1; j < arr.length; j++) {
        if (arr[i] == arr[j]) {
          return true;
        }
      }
    }
    return false;
  }

  public static boolean checkDuplicateUsingSet(int[] arr) {
    Set<Integer> uniqueNumbers = new HashSet<>();
    for (int num : arr) {
      if (!uniqueNumbers.add(num)) {
        return true;
      }
    }
    return false;
  }
}
