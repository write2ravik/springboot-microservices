package codingtask.everpure.arrays;

public class MaximumSubArray {

  public static void main(String[] args) {
    check(new int[] {-2, 1, -3, 4, -1, 2, 1, -5, 4}, 6);
    check(new int[] {1}, 1);
    check(new int[] {-3, -1, -2}, -1);
    check(new int[] {5, 4, -1, 7, 8}, 23);
    check(new int[] {-5}, -5);
    check(new int[] {0, 0, 0}, 0);
  }

  private static void check(int[] nums, int expected) {
    int actual = maxSubArray(nums);
    System.out.println(actual == expected ? "PASSED" : "FAILED");
  }

  public static int maxSubArray(int[] arr) {
    if (arr == null || arr.length == 0) {
      throw new IllegalArgumentException("Invalid array");
    }

    int maxSum = arr[0];
    int currentSum = arr[0];

    for ( int i = 1; i < arr.length; i++) {
      currentSum = Math.max(currentSum + arr[i], arr[i]);
      maxSum = Math.max(maxSum, currentSum);
    }
    return maxSum;
  }
}
