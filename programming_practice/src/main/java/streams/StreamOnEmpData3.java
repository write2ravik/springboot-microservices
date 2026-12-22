package streams;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

import static streams.Employee.createEmployeeData;

public class StreamOnEmpData3 {
  public static void main(String[] args) {

    var empList = createEmployeeData();
    Map<String, Long> groupByEmpCount = empList.stream()
        .collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));
    System.out.println(groupByEmpCount);

    Map<String, Double> deptWiseTotalSalary = empList.stream()
        .collect(Collectors.groupingBy(Employee::getDepartment,
            Collectors.summingDouble(Employee::getSalary)));
    System.out.println(deptWiseTotalSalary);

    Map<String, Double> avgDeptSal = empList.stream()
        .collect(Collectors.groupingBy(Employee::getDepartment,
            Collectors.averagingDouble(Employee::getSalary)));
    System.out.println(avgDeptSal);

    Map<String, Employee> deptWiseMaxSalary = empList.stream()
        .collect(
            Collectors.toMap(
                Employee::getDepartment,
                Function.identity(),
                BinaryOperator.maxBy(Comparator.comparingDouble(Employee::getSalary))));

    deptWiseMaxSalary.forEach((d, e) -> System.out.println(d + ": " + e.getSalary()));

    Map<String, Employee> deptWiseMaxSalary1 = empList.stream()
        .collect(Collectors.groupingBy(Employee::getDepartment,
            Collectors.collectingAndThen(
                Collectors.maxBy(
                    Comparator.comparingDouble(Employee::getSalary)),
                Optional::get)));
    deptWiseMaxSalary1.forEach((d, e) -> System.out.println(d + ": " + e.getSalary()));

    Map<String, Double> deptWiseMaxSalary2 = empList.stream()
        .collect(Collectors.toMap(
            Employee::getDepartment,
            Employee::getSalary,
            Double::max
        ));
    deptWiseMaxSalary2.forEach((d, s) -> System.out.println(d + ": " + s));

    List<String> list = empList.stream()
        .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
        .limit(2)
        .map(Employee::getName)
        .toList();
    System.out.println("2 emp with highest salary: " + list);

    Map<String, List<String>> top2ByDept  = empList.stream()
        .collect(Collectors.groupingBy(Employee::getDepartment,
            Collectors.collectingAndThen(
                Collectors.toList(),
                l -> l.stream()
                    .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
                    .limit(2)
                    .map(Employee::getName)
                    .toList()
            )));
    System.out.println("Top 2 for each dept : "+top2ByDept);
  }
}
