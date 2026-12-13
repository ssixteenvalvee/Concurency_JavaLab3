package domain;
import java.util.ArrayList;

public class Order {
    private final int id;
    private final ArrayList<Dish> dishes;
    private final long createdAt;
    private long acceptedAt;
    private long readyAt;

    private static final Order STOP = new Order(-1);

    public Order(int forWho, ArrayList<Dish> ds, long cAt) {
        this.id = forWho;
        this.dishes = ds;
        this.createdAt = cAt;
    }
    public Order(int forStop) {
        this.id = -1;
        dishes = new ArrayList<>();
        createdAt = -1;
    }


    public boolean isTimeToStop() {
        return this == STOP;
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