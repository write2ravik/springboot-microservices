package functionalinterface.supplier;

import java.time.LocalDate;
import java.util.function.Supplier;

public class TestSupplier {

  public static void main(String[] args) {
    Supplier<String> supplier = () -> "Hello World";
    System.out.println(supplier.get());

    Supplier<Integer> numberSupplier = () -> (int) (Math.random() * 100) + 1;
    System.out.println(numberSupplier.get());

    Supplier<String> dateSupplier = LocalDate.now()::toString;
    System.out.println("Date : " + dateSupplier.get());

    Supplier<String> messageSupplier = () -> {
      System.out.println("Generating message...");
      return "Hello, Java!";
    };

    System.out.println("Before get()");
    System.out.println(messageSupplier.get());
    System.out.println(messageSupplier.get());
  }
}
