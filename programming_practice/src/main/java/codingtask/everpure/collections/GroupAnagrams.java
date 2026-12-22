package codingtask.everpure.collections;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupAnagrams {

  public static void main(String[] args) {
    check(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"},
        List.of(List.of("ate", "eat", "tea"), List.of("nat", "tan"), List.of("bat")));
    check(new String[]{""}, List.of(List.of("")));
    check(new String[]{"a"}, List.of(List.of("a")));
    check(new String[]{}, List.of());
    check(new String[]{"a", "a"}, List.of(List.of("a", "a")));
    check(new String[]{"", ""}, List.of(List.of("", "")));
    check(new String[]{"ab", "ba", "abc"}, List.of(List.of("ab", "ba"), List.of("abc")));
  }

  public static List<List<String>> groupAnagrams(String[] strs) {
    Map<String, List<String>> map = new HashMap<>();
    for (String str : strs) {
      if (str == null) {
        throw new IllegalArgumentException("Empty string");
      }
      char[] chars = str.toCharArray();
      Arrays.sort(chars);
      String key = new String(chars);

      map.computeIfAbsent(key, k -> new ArrayList<>()).add(str);
    }
    return new ArrayList<>(map.values());
  }

  private static void check(String[] input, List<List<String>> expected) {
    List<List<String>> actual = groupAnagrams(input);
    boolean ok = normalize(actual).equals(normalize(expected));
    System.out.println((ok ? "PASS " : "FAIL ") + Arrays.toString(input) + " -> " + actual);
  }

  private static List<List<String>> normalize(List<List<String>> groups) {
    List<List<String>> result = new ArrayList<>();
    for (List<String> g : groups) {
      List<String> copy = new ArrayList<>(g);
      Collections.sort(copy);
      result.add(copy);
    }
    result.sort((x, y) -> x.toString().compareTo(y.toString()));
    return result;
  }
}
