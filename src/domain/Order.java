import java.util.ArrayList;

public class Order {
    private final int id;
    private final ArrayList<Dish> dishes;
    private final long createdAt;
    private long acceptedAt;
    private long readyAt;

    public Order(int id, ArrayList<Dish> ds, long cAt) {
        this.id = id;
        this.dishes = ds;
        this.createdAt = cAt;
    }

    public int getId() {
        return this.id;
    }
    public ArrayList<Dish> getOrder() {
        return this.dishes;
    }
    public long getCrAt() {
        return this.createdAt;
    }
    public long getAcAt() {
        return this.acceptedAt;
    }
    public long getReAt() {
        return this.readyAt;
    }
}