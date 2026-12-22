package streams;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static streams.Employee.createEmployeeData;

public class StreamOnEmpData {

  public static void main(String[] args) {
    var empList = createEmployeeData();

    // highest paid emp in each dept
    var deptEmp = empList.stream()
        .collect(
            Collectors.groupingBy(Employee::getDepartment,
                Collectors.collectingAndThen(
                    Collectors.maxBy(Comparator.comparingDouble(Employee::getSalary)), Optional::get))
        );

    deptEmp.forEach((dept, emp) -> {
      System.out.println(dept + " -> " + emp.getName());
    });

    // avg salary of emp with more than 8 yrs exp in each dept
    Map<String, Double> collect = empList.stream()
        .filter(e -> e.getExperience() >= 8)
        .collect(Collectors.groupingBy(Employee::getDepartment,
            Collectors.averagingDouble(Employee::getSalary)));

    System.out.println(collect);

    // top 2 highest-paid employees in each department with 5 yrs exp
    var top2PaidEmp = empList.stream()
        .filter(e -> e.getExperience() >= 5)
        .collect(Collectors.groupingBy(Employee::getDepartment,
            Collectors.collectingAndThen(
                Collectors.toList(),
                list -> list.stream()
                    .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
                    .limit(2)
                    .map(Employee::getName)
                    .collect(Collectors.toList())
            )));
    System.out.println(top2PaidEmp);
  }
}
