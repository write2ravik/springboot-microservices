package capital.com.restaurantbooking;

import capital.com.restaurantbooking.exception.NoTableAvailableException;
import capital.com.restaurantbooking.model.Booking;
import capital.com.restaurantbooking.model.Table;

import java.time.LocalDate;
import java.time.LocalTime;

public class TestRun {
    public static void main(String[] args) throws Exception {
        RestaurantBookingSystem system = new RestaurantBookingSystem();
        system.addTable(new Table(1, 2));
        system.addTable(new Table(2, 2));
        system.addTable(new Table(3, 4));
        system.addTable(new Table(4, 4));
        system.addTable(new Table(5, 6));
        system.addTable(new Table(6, 8));

        LocalDate today = LocalDate.now();
        LocalDate future = today.plusDays(3);

        // Test 1: party of 3 should get smallest table with capacity >= 3 -> capacity 4 table (id 3)
        Booking b1 = system.bookTable(3, "Alice", future, LocalTime.of(19, 0));
        System.out.println("Test1 (expect Table 3, cap 4): " + b1);
        assert b1.getTable().getId() == 3 : "FAIL: expected table 3";

        // Test 2: another party of 3 at same time -> smallest remaining fit is table 4 (cap 4)
        Booking b2 = system.bookTable(3, "Bob", future, LocalTime.of(19, 0));
        System.out.println("Test2 (expect Table 4, cap 4): " + b2);
        assert b2.getTable().getId() == 4 : "FAIL: expected table 4";

        // Test 3: party of 2 at same time -> smallest fit is a cap-2 table (id 1)
        Booking b3 = system.bookTable(2, "Carol", future, LocalTime.of(19, 0));
        System.out.println("Test3 (expect Table 1, cap 2): " + b3);
        assert b3.getTable().getId() == 1 : "FAIL: expected table 1";

        // Test 4: same table (id 1) should be free 1 hour later since slot is 19:00-20:00
        Booking b4 = system.bookTable(2, "Dave", future, LocalTime.of(20, 0));
        System.out.println("Test4 (expect Table 1 reused at 20:00): " + b4);
        assert b4.getTable().getId() == 1 : "FAIL: expected table 1 reused";

        // Test 5: overlapping half-hour into an existing booking should NOT reuse that table,
        // should get the other cap-2 table instead (id 2)
        Booking b5 = system.bookTable(2, "Eve", future, LocalTime.of(19, 30));
        System.out.println("Test5 (expect Table 2, cap 2, overlap avoided): " + b5);
        assert b5.getTable().getId() == 2 : "FAIL: expected table 2 due to overlap";

        // Test 6: party of 10 should fail - no table big enough
        try {
            system.bookTable(10, "BigGroup", future, LocalTime.of(19, 0));
            System.out.println("Test6 FAIL: expected NoTableAvailableException");
        } catch (NoTableAvailableException e) {
            System.out.println("Test6 (expect failure - party too big): OK -> " + e.getMessage());
        }

        // Test 7: booking in the past should fail
        try {
            system.bookTable(2, "PastGuest", today.minusDays(1), LocalTime.of(12, 0));
            System.out.println("Test7 FAIL: expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            System.out.println("Test7 (expect failure - past date): OK -> " + e.getMessage());
        }

        // Test 8: cancel a booking and confirm the table becomes free again for that slot
        boolean cancelled = system.cancelBooking(b3.getBookingId());
        System.out.println("Test8 cancel booking3: " + cancelled);
        Booking b9 = system.bookTable(2, "Frank", future, LocalTime.of(19, 0));
        System.out.println("Test9 (expect Table 1 free again after cancel): " + b9);
        assert b9.getTable().getId() == 1 : "FAIL: expected table 1 free again";

        System.out.println("\nAll assertions passed (if no FAIL lines above).");

        System.out.println("\nAll bookings for " + future + ":");
        system.getBookingsForDate(future).forEach(System.out::println);
    }
}
