
public class Client {
    private final int id;
    private final Order order;

    public Client(int id, Order ordr) {
        this.id = id;
        this.order = ordr;
    }

    public int getId() {
        return this.id;
    }
    public Order getOrder() {
        return this.order;
    }
}