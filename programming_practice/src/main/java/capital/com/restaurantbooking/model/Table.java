package capital.com.restaurantbooking.model;

/**
 * Represents a physical table in the restaurant.
 */
public class Table {
    private final int id;
    private final int capacity;

    public Table(int id, int capacity) {
        this.id = id;
        this.capacity = capacity;
    }

    public int getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return "Table{id=" + id + ", capacity=" + capacity + "}";
    }
}
