package capital.com.restaurantbooking;

import capital.com.restaurantbooking.exception.NoTableAvailableException;
import capital.com.restaurantbooking.model.Booking;
import capital.com.restaurantbooking.model.Table;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

  public static void main(String[] args) {
    RestaurantBookingSystem system = new RestaurantBookingSystem();

    // Seed some tables of varying capacity.
    system.addTable(new Table(1, 2));
    system.addTable(new Table(2, 2));
    system.addTable(new Table(3, 4));
    system.addTable(new Table(4, 4));
    system.addTable(new Table(5, 6));
    system.addTable(new Table(6, 8));

    Scanner scanner = new Scanner(System.in);

    System.out.println("=== Restaurant Table Booking ===");
    System.out.println("Tables available:");
    for (Table t : system.getTables()) {
      System.out.println("  " + t);
    }

    boolean running = true;
    while (running) {
      System.out.println("\nChoose an option:");
      System.out.println("1) Book a table");
      System.out.println("2) Cancel a booking");
      System.out.println("3) View bookings for a date");
      System.out.println("4) Exit");
      System.out.print("> ");
      String choice = scanner.nextLine().trim();

      switch (choice) {
        case "1" -> handleBooking(system, scanner);
        case "2" -> handleCancellation(system, scanner);
        case "3" -> handleViewBookings(system, scanner);
        case "4" -> running = false;
        default -> System.out.println("Invalid option, please try again.");
      }
    }

    System.out.println("Goodbye!");
    scanner.close();
  }

  private static void handleBooking(RestaurantBookingSystem system, Scanner scanner) {
    try {
      System.out.print("Customer name: ");
      String name = scanner.nextLine().trim();

      System.out.print("Party size: ");
      int partySize = Integer.parseInt(scanner.nextLine().trim());

      System.out.print("Date (yyyy-MM-dd), today is " + LocalDate.now() + ": ");
      LocalDate date = LocalDate.parse(scanner.nextLine().trim());

      System.out.print("Start time (HH:mm, 24h): ");
      LocalTime time = LocalTime.parse(scanner.nextLine().trim());

      Booking booking = system.bookTable(partySize, name, date, time);
      System.out.println("Booked! " + booking);

    } catch (NoTableAvailableException e) {
      System.out.println("Sorry, could not book: " + e.getMessage());
    } catch (DateTimeParseException e) {
      System.out.println("Could not parse date/time. Use yyyy-MM-dd and HH:mm formats.");
    } catch (NumberFormatException e) {
      System.out.println("Party size must be a whole number.");
    } catch (IllegalArgumentException e) {
      System.out.println("Invalid request: " + e.getMessage());
    }
  }

  private static void handleCancellation(RestaurantBookingSystem system, Scanner scanner) {
    System.out.print("Booking ID to cancel: ");
    try {
      int id = Integer.parseInt(scanner.nextLine().trim());
      boolean removed = system.cancelBooking(id);
      System.out.println(removed ? "Booking cancelled." : "No booking found with that ID.");
    } catch (NumberFormatException e) {
      System.out.println("Please enter a valid numeric booking ID.");
    }
  }

  private static void handleViewBookings(RestaurantBookingSystem system, Scanner scanner) {
    try {
      System.out.print("Date to view (yyyy-MM-dd): ");
      LocalDate date = LocalDate.parse(scanner.nextLine().trim());
      List<Booking> bookings = system.getBookingsForDate(date);
      if (bookings.isEmpty()) {
        System.out.println("No bookings for " + date);
      } else {
        bookings.forEach(System.out::println);
      }
    } catch (DateTimeParseException e) {
      System.out.println("Could not parse date. Use yyyy-MM-dd format.");
    }
  }
}
