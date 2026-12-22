package codingtask.everpure.arrays;

import java.util.Arrays;

public class ProductOfArrayExceptSelf {

  public static void main(String[] args) {
    check(new int[]{1, 2, 3, 4}, new int[]{24, 12, 8, 6});
//    check(new int[]{-1, 1, 0, -3, 3}, new int[]{0, 0, 9, 0, 0});
//    check(new int[]{2, 3}, new int[]{3, 2});
//    check(new int[] {0, 0, 2}, new int[] {0, 0, 0});   // two zeros
//    check(new int[] {0, 2, 3}, new int[] {6, 0, 0});   // one zero
//    check(new int[] {5}, new int[] {1});
  }

  private static void check(int[] nums, int[] product) {
    int[] productOfArr = productOfArrayExceptSelf(nums);
    String productArray = Arrays.toString(productOfArr);
    String secondArray = Arrays.toString(product);
    System.out.println(productArray.equals(secondArray) ? "PASSED" : "FAILED");
  }

  private static int[] productOfArrayExceptSelf(int[] nums) {
    if (nums == null) {
      throw new IllegalArgumentException("Arrays must have at least one element");
    }

    int length = nums.length;
    int[] result = new int[length];
    if (length == 0) {
      return result;
    }

    result[0] = 1;
    for (int i = 1; i < length; i++) {
      result[i] = result[i - 1] * nums[i - 1];
      System.out.println("left of i : " + result[i]);
    }

    int product = 1;
    for (int i = length-1; i >= 0; i--) {
      result[i] = product * result[i];
      product = product * nums[i];
      System.out.println("right of i : " + result[i] + " product : " + product);
    }
    return result;
  }
}
