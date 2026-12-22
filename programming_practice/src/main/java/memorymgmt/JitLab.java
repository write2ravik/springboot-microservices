package memorymgmt;

public class JitLab {

  static int calculate(int x) {
    return x * 31 + 7;
  }

  public static void main(String[] args) {
    long sum = 0;

    for (int i = 0; i < 20_000_000; i++) {
      sum += calculate(i);
    }

    System.out.println("Result: " + sum);

    allocateObjects(10);
  }

  static long allocateObjects(int count) {
    long sum = 0;

    for (int i = 0; i < count; i++) {
      User user = new User(i);
      sum += user.value;
    }

    return sum;
  }

  static class User {
    int value;

    User(int value) {
      this.value = value;
    }
  }
}
