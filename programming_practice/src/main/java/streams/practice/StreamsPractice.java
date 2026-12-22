package streams.practice;

import streams.Employee;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static streams.Employee.createEmployeeData;

public class StreamsPractice {

  public static void main(String[] args) {
    var employees = createEmployeeData();

    employees.stream().
        filter(employee -> employee.getName().startsWith("S"))
        .forEach(System.out::println);

    Map<String, List<Employee>> deptGroup = employees.stream().collect(Collectors.groupingBy(Employee::getDepartment));
    System.out.println("Department group : ");
    deptGroup.entrySet().stream().forEach(System.out::println);

    var genderGroup = employees.stream().collect(Collectors.groupingBy(Employee::getGender));
    System.out.println("Gender group : ");
    genderGroup.keySet().forEach(System.out::println);
    var keySet = deptGroup.keySet();
    Set<Map.Entry<String, List<Employee>>> entrySet = deptGroup.entrySet();
    genderGroup.entrySet().forEach(System.out::println);

    System.out.println("keyset : " + keySet);
    System.out.println("entryset : " + entrySet);
  }
}
