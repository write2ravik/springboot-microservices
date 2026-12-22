package codingtask.everpure.arrays;

import java.util.Arrays;

class Solution {

  public int coinChange(int[] coins, int amount) {

    if (amount < 0) {
      throw new IllegalArgumentException(
          "Amount cannot be negative"
      );
    }

    if (amount == 0) {
      return 0;
    }

    if (coins == null || coins.length == 0) {
      return -1;
    }

    // Validate all coin denominations
    for (int coin : coins) {
      if (coin <= 0) {
        throw new IllegalArgumentException(
            "Coin values must be positive"
        );
      }
    }

    int unreachable = amount + 1;

    int[] dp = new int[amount + 1];

    Arrays.fill(dp, unreachable);

    // Base case
    dp[0] = 0;

    // Calculate answers for amounts 1 to amount
    for (int a = 1; a <= amount; a++) {

      // Try every available coin
      for (int coin : coins) {

        if (coin <= a &&
            dp[a - coin] != unreachable) {

          dp[a] = Math.min(
              dp[a],
              1 + dp[a - coin]
          );
        }
      }
    }

    // Is the target amount reachable?
    return dp[amount] == unreachable
        ? -1
        : dp[amount];
  }

  private static void check(
      int actual, int expected, String message) {

    if (actual != expected) {
      throw new AssertionError(
          message + ": expected " + expected +
              ", got " + actual
      );
    }
    System.out.println(message);
  }

  private static void checkThrows(Runnable operation) {
    try {
      operation.run();
      throw new AssertionError(
          "Expected IllegalArgumentException"
      );
    } catch (IllegalArgumentException expected) {
      // Expected exception
    }
  }

  public static void main(String[] args) {

    Solution solution = new Solution();

    // Test 1: Normal example
    check(
        solution.coinChange(new int[]{1, 2, 5}, 11),
        3,
        "Normal example"
    );

    // Test 2: Impossible amount
    check(
        solution.coinChange(new int[]{2}, 3),
        -1,
        "Impossible amount"
    );

    // Test 3: Amount zero
    check(
        solution.coinChange(new int[]{1}, 0),
        0,
        "Zero amount"
    );

    // Test 4: Greedy trap
    check(
        solution.coinChange(new int[]{1, 3, 4}, 6),
        2,
        "Greedy trap"
    );

    // Test 5: Empty coins
    check(
        solution.coinChange(new int[]{}, 5),
        -1,
        "Empty coins"
    );

    // Test 6: Larger amount
    check(
        solution.coinChange(
            new int[]{1, 5, 10, 25}, 99
        ),
        9,
        "Larger amount"
    );

    // Test 7: Unsorted and duplicate coins
    check(
        solution.coinChange(new int[]{5, 1, 2, 2}, 7),
        2,
        "Duplicate and unsorted coins"
    );

    // Test 8: Null coins
    check(
        solution.coinChange(null, 5),
        -1,
        "Null coins"
    );

    // Test 9: Negative amount
    checkThrows(
        () -> solution.coinChange(new int[]{1, 2}, -5)
    );

    // Test 10: Invalid coin
    checkThrows(
        () -> solution.coinChange(new int[]{1, 0, 2}, 5)
    );
  }

}
