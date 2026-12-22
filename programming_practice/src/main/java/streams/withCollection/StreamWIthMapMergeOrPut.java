package streams.withCollection;

import streams.Employee;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static streams.Employee.createEmployeeData;

public class StreamWIthMapMergeOrPut {

  public static void main(String[] args) {
    var empList = createEmployeeData();

    Map<String, Double> deptWiseHighestSalary = empList.stream()
        .collect(Collectors.toMap(Employee::getDepartment,
            Employee::getSalary,
            Double::max));
    System.out.println(deptWiseHighestSalary);

    Map<String, Double> deptWiseHighestSalaryMerge = new HashMap<>();
    empList.forEach(emp -> {
      deptWiseHighestSalaryMerge.merge(emp.getDepartment(), emp.getSalary(),
          Double::max
      );
    });
    System.out.println(deptWiseHighestSalaryMerge);

    Map<String, Double> deptWiseHighestSalaryPut = new HashMap<>();
    empList.forEach(emp -> {
      deptWiseHighestSalaryPut.put(emp.getDepartment(),
          Math.max(
              deptWiseHighestSalaryPut.getOrDefault(
                  emp.getDepartment(), 0.0
              ),
              emp.getSalary()
          )
      );
    });
    System.out.println(deptWiseHighestSalaryPut);
  }
}
