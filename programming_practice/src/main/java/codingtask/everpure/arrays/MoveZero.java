package codingtask.everpure.arrays;

import java.util.Arrays;

public class MoveZero {

  public static void main(String[] args) {
    int[] array = {0, 1, 0, 3, 12};

//    Map<Boolean, List<Integer>> collect = Arrays.stream(array)
//        .boxed()
//        .collect(
//            Collectors.partitioningBy(n -> n % 2 == 0)
//        );
//    System.out.println(collect);

    moveZeroes(array);
  }

  public static void moveZeroes(int[] nums) {
    if (nums == null) {
      throw new IllegalArgumentException("Invalid array");
    }

    int write = 0;
    for (int i = 0; i < nums.length; i++) {
      if (nums[i] != 0) {
        nums[write] = nums[i];
        write++;
      }
    }

    for (int i = write; i < nums.length; i++) {
      nums[i] = 0;
    }

    System.out.print(Arrays.toString(nums));
  }
}
