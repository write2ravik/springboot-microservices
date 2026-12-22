package streams;

import java.util.Map;
import java.util.stream.Collectors;

import static streams.Employee.createEmployeeData;

public class StreamOnEmpData2 {

  public static void main(String[] args) {
    var empData = createEmployeeData();

//    Map<String, Double> collect = empData.stream()
//        .collect(Collectors.toMap(Employee::getName, Employee::getSalary));
//    System.out.println(collect);

    Map<String, Double> collect1 = empData.stream()
        .collect(Collectors.toMap(Employee::getName, Employee::getSalary, Double::sum));
    System.out.println(collect1);
  }
}
