package streams;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Employee {

  private int id;
  private String name;
  private String department;
  private double salary;
  private int age;
  private String gender;
  private String city;
  private int experience;

  public static List<Employee> createEmployeeData() {
    return List.of(
        new Employee(1, "Ravi", "Engineering", 2500000, 38, "Male", "Hyderabad", 15),
        new Employee(2, "Anita", "Engineering", 1800000, 31, "Female", "Bangalore", 8),
        new Employee(3, "Rahul", "Engineering", 2200000, 35, "Male", "Pune", 12),
        new Employee(4, "Sneha", "HR", 1200000, 30, "Female", "Hyderabad", 7),
        new Employee(5, "John", "HR", 1000000, 29, "Male", "Chennai", 5),
        new Employee(6, "Priya", "Finance", 2100000, 40, "Female", "Bangalore", 16),
        new Employee(7, "Arjun", "Finance", 1700000, 34, "Male", "Hyderabad", 10),
        new Employee(8, "David", "Sales", 1500000, 32, "Male", "Mumbai", 9),
        new Employee(9, "Meera", "Sales", 1600000, 28, "Female", "Pune", 6),
        new Employee(10, "Rajni", "Engineering", 2800000, 42, "Male", "Hyderabad", 18)
    );
  }
}
