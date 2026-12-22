package streams.withCollection;

import streams.Employee;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static streams.Employee.createEmployeeData;

public class StreamWithMapSorting {

  public static void main(String[] args) {
    var empList = createEmployeeData();

    Map<String, Double> deptWiseSalary = empList.stream()
        .collect(Collectors.toMap(Employee::getDepartment,
            Employee::getSalary,
            Double::sum));
    System.out.println(deptWiseSalary);

    LinkedHashMap<String, Double> ascending = deptWiseSalary.entrySet().stream()
        .sorted(Map.Entry.comparingByValue())
        .collect(Collectors.toMap(
            Map.Entry::getKey,
            Map.Entry::getValue,
            (o, n) -> o, LinkedHashMap::new
        ));
    System.out.println(ascending);

    LinkedHashMap<String, Double> descending =
        deptWiseSalary.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (o, n) -> o,
                LinkedHashMap::new
            ));
    System.out.println(descending);
  }
}
