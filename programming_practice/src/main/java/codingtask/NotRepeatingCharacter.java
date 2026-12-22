package codingtask;

import java.util.LinkedHashMap;
import java.util.Map;

public class NotRepeatingCharacter {

  public static void main(String[] args) {
    String input = "abcabcddeff";
    System.out.println(firstNonRepeatingCharacter(input));
  }

  public static Character firstNonRepeatingCharacter(String input) {
    Map<Character, Integer> map = new LinkedHashMap<>();

    // count frequenciesp
    for (char ch : input.toCharArray()) {
      map.put(ch, map.getOrDefault(ch, 0) + 1);
    }
    System.out.println("Char with occurrence : " + map);

    var entrySet = map.entrySet();
    System.out.println("Entry : " + entrySet);
    for (var entry : entrySet) {
      if (entry.getValue() == 1) {
        return entry.getKey();
      }
    }

    return null;
  }
}
