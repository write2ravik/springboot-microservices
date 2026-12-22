package functionalinterface.function;

import java.util.function.Function;

public class FunctionTest1 {

  public static void main(String[] args) {
    Function<String, Integer> convert = Integer::parseInt;
    var value = convert.apply("123");
    System.out.println(value);

    Function<Double, Double> regular = getDiscount(0.10);
    Function<Double, Double> premium = getDiscount(0.20);
    System.out.println(regular.apply(200.0));
    System.out.println(premium.apply(200.0));

    Function<Integer, Integer> multiply = num -> num * 2;
    Function<Integer, Integer> add = num -> num + 10;
    var result = multiply.andThen(add).apply(4);
    System.out.println("andThen : "+ result);

    var composeResult = multiply.compose(add).apply(4);
    System.out.println("compose : "+composeResult);
  }

  private static Function<Double, Double> getDiscount(double rate) {
    return p -> p * rate;
  }
}
