package codingtask.everpure.collections;

import java.util.HashMap;
import java.util.Map;

public class FirstUniqueChar {

  public static void main(String[] args) {
    String s = "aaleetcode";
    int index = firstUniqChar(s);
    System.out.println(index);
  }

  public static int firstUniqChar(String s) {
    Map<Character, Integer> map = new HashMap<>();

    for (char c : s.toCharArray()) {
      map.put(c, map.getOrDefault(c, 0)+1);
    }
    for (int i = 0; i < s.length(); i++) {
      if (map.get(s.charAt(i)) == 1) {
        return i;
      }
    }
    return -1;
  }
}
