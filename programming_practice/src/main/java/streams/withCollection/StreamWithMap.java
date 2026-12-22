package streams.withCollection;

import streams.Employee;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

import static streams.Employee.createEmployeeData;

public class StreamWithMap {
  public static void main(String[] args) {
    var empList = createEmployeeData();

    // Convert the employee list into a Map<Integer, Employee>
    Map<Integer, Employee> empMapWithIdAsKey = empList.stream()
        .collect(Collectors.toMap(Employee::getId, e -> e));
    Map<Integer, Employee> collect1 = empList.stream()
        .collect(Collectors.toMap(Employee::getId, Function.identity()));
    System.out.println(empMapWithIdAsKey);

    //map<EmpId, highest-paid emp>
    Map<Integer, Employee> empMapWithHigherSalary = empList.stream()
        .collect(Collectors.toMap(Employee::getId, Function.identity(),
            BinaryOperator.maxBy(Comparator.comparing(Employee::getSalary))));
    System.out.println(empMapWithHigherSalary);

    //map<Department, highest-paid emp>
    Map<String, Employee> highestPaidEmpInDept = empList.stream()
        .collect(Collectors.toMap(Employee::getDepartment,
            Function.identity(),
            BinaryOperator.maxBy(Comparator.comparingDouble(Employee::getSalary))));
    //System.out.println(highestPaidEmpInDept);

    // Group employees and count them
    Map<String, Long> groupByDeptCount = empList.stream()
        .collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));
    System.out.println(groupByDeptCount);

    Map<String, Long> groupByDeptCount1 = new HashMap<>();
    for (Employee emp : empList) {
      groupByDeptCount1.merge(emp.getDepartment(), 1L, Long::sum);

      // groupByDeptCount1.put(emp.getDepartment(),
      //    groupByDeptCount1.getOrDefault(emp.getDepartment(), 0L) + 1);
    }
    System.out.println(groupByDeptCount1);

    Map<String, Double> deptWiseSalary = empList.stream()
        .collect(Collectors.groupingBy(Employee::getDepartment,
            Collectors.summingDouble(Employee::getSalary)));
    System.out.println(deptWiseSalary);

    Map<String, Double> deptWiseAvgSalary = empList.stream()
        .collect(Collectors.groupingBy(Employee::getDepartment,
            Collectors.collectingAndThen(
                Collectors.summarizingDouble(Employee::getSalary),
                DoubleSummaryStatistics::getAverage)));
    System.out.println("Sum : " +deptWiseAvgSalary);

    Map<String, Double> deptWiseSalaryMap = new HashMap<>();
    for (Employee emp : empList) {
      deptWiseSalaryMap.merge(emp.getDepartment(), emp.getSalary(), Double::sum);
    }
    System.out.println(deptWiseSalaryMap);
  }
}
