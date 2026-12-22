package streams.practice;

import streams.Employee;

import java.util.List;
import java.util.stream.Collectors;

import static streams.Employee.createEmployeeData;

public class StreamCollectors {

  public static void main(String[] args) {
    var employees = createEmployeeData();

    List<String> collect = employees.stream().map(Employee::getName).collect(Collectors.toList());
    System.out.println(collect);

    var count = employees.stream().collect(Collectors.counting());
    System.out.println(count);
  }
}
