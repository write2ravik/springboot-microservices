package functionalinterface.function;

import java.util.function.Function;

public class FunctionTest {

  public static void main(String[] args) {
    Function<Integer, Integer> func1 = x -> x * x;
    var value = func1.apply(3);
    System.out.println(value);

    Function<String, Integer> func2 = String::length;   // s -> s.length()
    System.out.println(func2.apply("abcd"));

    Function<String, String> func3 = String::toUpperCase;
    System.out.println(func3.apply("ravi kumar"));

    Function<Employee, String> empFunc = e -> e.name() + " earns " + e.salary();
    System.out.println(empFunc.apply(new Employee("Ravi", 2000)));

    Function<Double, Double> bookTax = taxCalculator(0.1);
    System.out.println("Book tax : "+ bookTax.apply(100.0));
    System.out.println("Machine tax : "+ taxCalculator(0.2).apply(100.0));

    Function<Double, Double> discountCalculator = p -> p * 0.1;
    System.out.println("Discount calculator : "+ discountCalculator.apply(200.0));
  }

  private static Function<Double, Double> taxCalculator (double rate) {
    return price -> price + (price * rate);
  }

  record Employee(String name, double salary) {}
}

