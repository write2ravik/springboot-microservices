package functionalinterface;

import java.util.function.Predicate;

public class PredicateTest {

  public static void main(String[] args) {
    Predicate<String> strPredicate = s -> s.length() > 4;
    Predicate<String> strPredicate2 = s -> s.startsWith("r");

    System.out.println(strPredicate.test("ravi"));
    System.out.println(strPredicate.test("kumar"));

    System.out.println(strPredicate.and(strPredicate2).test("ravi"));
  }
}
