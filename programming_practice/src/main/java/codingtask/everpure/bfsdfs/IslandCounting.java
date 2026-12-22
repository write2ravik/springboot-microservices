package codingtask.everpure.bfsdfs;

public class IslandCounting {

  public static int numIslands(char[][] grid) {
    if (grid == null) {
      throw new IllegalArgumentException("Grid cannot be null");
    }
    if (grid.length == 0) {
      return 0;
    }
    if (grid[0] == null) {
      throw new IllegalArgumentException("Rows cannot be null");
    }

    int rows = grid.length;
    int cols = grid[0].length;

    for (char[] row : grid) {
      if (row == null || row.length != cols) {
        throw new IllegalArgumentException(
            "Grid must be rectangular"
        );
      }
    }

    if (cols == 0) {
      return 0;
    }

    int count = 0;

    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {

        if (grid[r][c] == '1') {

          count++;

          // Explore the entire island
          dfs(grid, r, c);

        } else if (grid[r][c] != '0') {
          throw new IllegalArgumentException(
              "Grid cells must be 0 or 1"
          );
        }
      }
    }
    return count;
  }

  private static void dfs(char[][] grid, int r, int c) {

    if (r < 0 || r >= grid.length ||
        c < 0 || c >= grid[0].length ||
        grid[r][c] != '1') {
      return;
    }

    // Mark visited
    grid[r][c] = '0';

    // Explore four directions
    dfs(grid, r - 1, c); // Up
    dfs(grid, r + 1, c); // Down
    dfs(grid, r, c - 1); // Left
    dfs(grid, r, c + 1); // Right
  }

  private static char[][] grid(String... rows) {
    char[][] result = new char[rows.length][];

    for (int i = 0; i < rows.length; i++) {
      result[i] = rows[i].toCharArray();
    }
    return result;
  }

  private static void test(
      String name, char[][] input, int expected
  ) {
    int actual = numIslands(input);

    if (actual != expected) {
      System.out.println(
          "FAIL: " + name +
              " expected=" + expected +
              " actual=" + actual
      );
      throw new AssertionError(name);
    }

    System.out.println("PASS: " + name);
  }

  public static void main(String[] args) {

    // Example
    test("Example",
        grid("11000", "11000", "00100", "00011"), 3);

    // All water
    test("All water",
        grid("000", "000"), 0);

    // All land
    test("All land",
        grid("111", "111"), 1);

    // Single cells
    test("Single land",
        grid("1"), 1);

    test("Single water",
        grid("0"), 0);

    // Diagonal connections don't count
    test("Diagonal only",
        grid("10", "01"), 2);

    // One row
    test("One row",
        grid("101101"), 3);

    // Empty grid
    test("Empty grid",
        new char[0][0], 0);

    // Zero columns
    test("Zero columns",
        new char[][]{new char[0]}, 0);

    System.out.println("All tests passed!");
  }

}
