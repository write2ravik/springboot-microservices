package capital.com.restaurantbooking.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Represents a confirmed reservation: a table held for a party,
 * for a fixed 1-hour slot on a given date.
 */
public class Booking {
    private final int bookingId;
    private final Table table;
    private final int partySize;
    private final String customerName;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime; // always startTime + 1 hour

    public Booking(int bookingId, Table table, int partySize, String customerName,
                   LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.bookingId = bookingId;
        this.table = table;
        this.partySize = partySize;
        this.customerName = customerName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getBookingId() {
        return bookingId;
    }

    public Table getTable() {
        return table;
    }

    public int getPartySize() {
        return partySize;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public LocalDateTime getStartDateTime() {
        return LocalDateTime.of(date, startTime);
    }

    public LocalDateTime getEndDateTime() {
        return LocalDateTime.of(date, endTime);
    }

    @Override
    public String toString() {
        return String.format(
                "Booking #%d | %s | Table %d (cap %d) | Party of %d | %s %s-%s",
                bookingId, customerName, table.getId(), table.getCapacity(),
                partySize, date, startTime, endTime);
    }
}
