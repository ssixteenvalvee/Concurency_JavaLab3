package workers;
import domain.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.*;

public class Waiter {
    private final ArrayBlockingQueue<Client> TakeOrders;
    private final ArrayBlockingQueue<Order> KitchenOrders;
    private final ArrayBlockingQueue<Order> ServeOrders;
    private final ArrayList<Client> clientsWait;
    private static volatile boolean isKitchenClosed = false;

    public Waiter(ArrayBlockingQueue<Client> in, ArrayBlockingQueue<Order> ko, ArrayBlockingQueue<Order> out, ArrayList<Client> cls) {
        this.TakeOrders = in;
        this.KitchenOrders = ko;
        this.ServeOrders = out;
        this.clientsWait = cls;
    }

    public void run() throws InterruptedException {
        while (!TakeOrders.isEmpty() || !ServeOrders.isEmpty() || !isKitchenClosed) {
            if (!this.ServeOrders.isEmpty()) {
                Order order = this.ServeOrders.take();
                for (Client client : clientsWait) {
                    if (client.getId() == order.getId()) {
                        System.out.println("[WAIT]: Order " + order.getId() + " has been served!");
                    }
                    this.clientsWait.remove(client);
                }
            }
            if (!this.TakeOrders.isEmpty() && !isKitchenClosed) {
                Order order = this.TakeOrders.take().getOrder(); // по сути клиент супер бесполезный зато реалистично
                if (order.isTimeToStop()) {
                    isKitchenClosed = true;
                    this.KitchenOrders.add(order);
                    System.out.println("[WAIT]: No more orders.");
                }
                this.KitchenOrders.add(order);
            } else {
                continue;
            }
        }
    }
}