package codingtask;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class TwoSum {

  public static void main(String[] args) {

    int[] arr = {2, 17, 8, 7, 15};
    int target = 9;

    int[] result = findTwoSum(arr, target);
    System.out.println(Arrays.toString(result));
  }

  public static int[] findTwoSum(int[] nums, int target) {
    Map<Integer, Integer> map = new HashMap<>();

    for(int i = 0; i < nums.length; i++) {
      int complement = target - nums[i];
      if (map.containsKey(complement)) {
        return new int[] {map.get(complement), i};
      }

      map.put(nums[i], i);
      System.out.println("Map : " + map);
    }

    return new int[]{};
  }
}
