package domain;
import java.util.ArrayList;

public class Order {
    private final int id;
    private final ArrayList<Dishes> dishes;
    private final long createdAt;
    private long acceptedAt;
    private long readyAt;

    public static final Order STOP_PILL = new Order();

    public Order(int forWho, ArrayList<Dishes> ds, long cAt) {
        this.id = forWho;
        this.dishes = ds;
        this.createdAt = cAt;
    }
    public Order() {
        this.id = -1;
        dishes = new ArrayList<>();
        createdAt = -1;
    }

    public boolean isTimeToStop() {
        return this == STOP_PILL;
    }
    public void setAcceptedAt(long acceptedAt) {
        this.acceptedAt = acceptedAt;
    }
    public void setReadyAt(long readyAt) {
        this.readyAt = readyAt;
    }
    public long getWaitTime() {
        return acceptedAt - createdAt;
    }
    public long getCookingTime() {
        return readyAt - acceptedAt;
    }
    public long getTotalTime() {
        return readyAt - createdAt;
    }

    public int getId() {
        return this.id;
    }
    public ArrayList<Dishes> getOrder() {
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