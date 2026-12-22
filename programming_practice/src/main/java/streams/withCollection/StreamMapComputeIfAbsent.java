package streams.withCollection;

import streams.Employee;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static streams.Employee.createEmployeeData;

public class StreamMapComputeIfAbsent {

  public static void main(String[] args) {
    var empList = createEmployeeData();

    Map<String, List<String>> deptWiseEmpNames = new HashMap<>();
    empList.forEach(e -> {
      deptWiseEmpNames.computeIfAbsent(e.getDepartment(), k -> new ArrayList<>()).add(e.getName());
    });
    System.out.println(deptWiseEmpNames);

    Map<String, List<Employee>> cityWiseEmployees = new HashMap<>();
    empList.forEach(e -> {
      cityWiseEmployees.computeIfAbsent(e.getCity(), k -> new ArrayList<>()).add(e);
    });
    System.out.println(cityWiseEmployees);
  }
}
