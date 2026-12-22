package feature;

import java.util.List;
import java.util.Objects;

public class Java17Features {

  public static void main(String[] args) {

    Violation v = new Violation("1", "message", List.of());
    System.out.println(v.message());
  }

  public record Violation(String ruleId, String message, List<String> fields) implements RuleResult {
    public Violation {                          // compact constructor
      Objects.requireNonNull(ruleId);
      if (message == null || message.isBlank()) throw new IllegalArgumentException("message required");
      fields = List.copyOf(fields);           // defensive copy, makes it deeply immutable for the list
    }
  }

  public sealed interface RuleResult permits Pass, Violation, NotApplicable {}
  public record Pass(String ruleId) implements RuleResult {}
  public record NotApplicable(String ruleId, String reason) implements RuleResult {}

  public sealed class Dummy permits Test1, Test2 {}

  final class Test1 extends Dummy {}
  final class Test2 extends Dummy {}

  String describe(RuleResult r) {
    return switch (r) {
      case Pass p                                   -> "OK " + p.ruleId();
      case Violation(var rule, var msg, var f) when f.isEmpty() -> rule + ": " + msg;
      case Violation(var rule, var msg, var f)      -> rule + ": " + msg + " on " + f;
      case NotApplicable(var rule, var reason)      -> "skipped " + rule;
    };
  }

}


