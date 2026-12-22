package functionalinterface.consumer;

import java.util.List;
import java.util.function.Consumer;

public class ConsumerTest3 {

  public static void main(String[] args) {
    List<String> names = List.of("Alice", "Bob", "Charlie");
    Consumer<String> c1 = System.out::println;
    Consumer<String> c2 = s -> System.out.println(s.length());

    names.forEach(c1.andThen(c2));

    List<Employee> employees = List.of(
        new Employee("Alice", 50000),
        new Employee("Bob", 60000),
        new Employee("Charlie", 70000)
    );
    Consumer<Employee> printEmployee = e -> System.out.println(e.name() + " : " + e.salary());
    employees.forEach(printEmployee);

    Consumer<Employee> increaseSalary =
        e -> System.out.println(
            e.name() + " : " + e.salary() * 1.10
        );
    employees.forEach(increaseSalary.andThen(printEmployee));
  }

  public record Employee(String name, double salary) {
  }
}
