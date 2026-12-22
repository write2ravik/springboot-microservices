package streams;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static streams.Employee.createEmployeeData;

public class StreamOnEmpData1 {

  public static void main(String[] args) {
    var empData = createEmployeeData();

    // highest-paid female employee in each city
    Map<String, Employee> female = empData.stream()
        .filter(e -> e.getGender().equals("Female"))
        .collect(Collectors.groupingBy(Employee::getCity,
            Collectors.collectingAndThen(
                Collectors.maxBy(Comparator.comparingDouble(Employee::getSalary)), Optional::get
            )));

    female.forEach((city, employee) -> {
      System.out.println(city + " : " + employee.getName() + " : " + employee.getSalary());
    });

    // Find the top 2 highest-paid employees in each department
    Map<String, List<String>> collect = empData.stream()
        .filter(e -> e.getExperience() >= 8)
        .collect(Collectors.groupingBy(Employee::getDepartment,
            Collectors.collectingAndThen(
                Collectors.toList(),
                list -> list.stream()
                    .filter(e -> e.getSalary() >= 1_500_000)
                    .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
                    .limit(2)
                    .map(e -> e.getName())
                    .toList()
            )));
    System.out.println(collect);
  }
}
