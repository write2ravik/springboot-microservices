package capital.com.restaurantbooking.exception;

/**
 * Thrown when no table can be allocated for a requested party size / time slot.
 */
public class NoTableAvailableException extends Exception {
    public NoTableAvailableException(String message) {
        super(message);
    }
}
