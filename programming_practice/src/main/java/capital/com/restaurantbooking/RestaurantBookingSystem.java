package capital.com.restaurantbooking;

import capital.com.restaurantbooking.exception.NoTableAvailableException;
import capital.com.restaurantbooking.model.Booking;
import capital.com.restaurantbooking.model.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Core booking engine.
 *
 * Rules implemented:
 *  1) The smallest-capacity table that still fits the party is allocated
 *     (best-fit, to avoid wasting large tables on small parties).
 *  2) Every booking occupies a fixed 1-hour slot.
 *  3) Bookings can be made for any future date (and today, for a future time).
 */
public class RestaurantBookingSystem {

    private static final int SLOT_DURATION_HOURS = 1;

    private final List<Table> tables = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private int nextBookingId = 1;

    public void addTable(Table table) {
        tables.add(table);
    }

    public List<Table> getTables() {
        return tables;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    /**
     * Attempts to book a table for the given party size, date and start time.
     *
     * @param partySize    number of guests
     * @param customerName name for the reservation
     * @param date         requested date (must not be in the past)
     * @param startTime    requested start time (1-hour slot assumed)
     * @return the created Booking
     * @throws NoTableAvailableException if no table fits or all suitable tables are taken
     * @throws IllegalArgumentException  if the request is invalid (e.g. past date/time, bad party size)
     */
    public Booking bookTable(int partySize, String customerName, LocalDate date, LocalTime startTime)
            throws NoTableAvailableException {

        if (partySize <= 0) {
            throw new IllegalArgumentException("Party size must be greater than zero.");
        }

        LocalTime endTime = startTime.plusHours(SLOT_DURATION_HOURS);
        LocalDateTime requestedStart = LocalDateTime.of(date, startTime);
        if (requestedStart.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book a table in the past.");
        }

        // Rule 1: smallest capacity table that (a) fits the party and (b) is free
        // for the requested slot. Sort candidates by capacity ascending, then
        // take the first one that is actually available.
        Optional<Table> chosen = tables.stream()
                .filter(t -> t.getCapacity() >= partySize)
                .sorted(Comparator.comparingInt(Table::getCapacity))
                .filter(t -> isTableAvailable(t, date, startTime, endTime))
                .findFirst();

        if (chosen.isEmpty()) {
            throw new NoTableAvailableException(
                    "No table available for party of " + partySize + " on " + date + " at " + startTime);
        }

        Booking booking = new Booking(nextBookingId++, chosen.get(), partySize, customerName,
                date, startTime, endTime);
        bookings.add(booking);
        return booking;
    }

    /**
     * Cancels a booking by id. Returns true if a booking was found and removed.
     */
    public boolean cancelBooking(int bookingId) {
        return bookings.removeIf(b -> b.getBookingId() == bookingId);
    }

    /**
     * A table is available for [start, end) on a given date if no existing
     * booking for that table on that date overlaps the requested window.
     */
    private boolean isTableAvailable(Table table, LocalDate date, LocalTime start, LocalTime end) {
        for (Booking b : bookings) {
            if (b.getTable().getId() != table.getId()) {
                continue;
            }
            if (!b.getDate().equals(date)) {
                continue;
            }
            boolean overlaps = start.isBefore(b.getEndTime()) && b.getStartTime().isBefore(end);
            if (overlaps) {
                return false;
            }
        }
        return true;
    }

    /**
     * Lists all bookings for a given date, ordered by start time.
     */
    public List<Booking> getBookingsForDate(LocalDate date) {
        return bookings.stream()
                .filter(b -> b.getDate().equals(date))
                .sorted(Comparator.comparing(Booking::getStartTime))
                .toList();
    }
}
