package domain;

public class Client {
    private final int id;
    private final Order order;

    public Client(int id, Order order) {
        this.id = id;
        this.order = order;
    }

    public int getId() {
        return this.id;
    }
    public Order getOrder() {
        return this.order;
    }
}
