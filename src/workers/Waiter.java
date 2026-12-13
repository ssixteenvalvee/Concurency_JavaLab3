package workers;
import domain.*;
import management.Metrics;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.*;

public class Waiter implements Runnable {
    private final int waitId;
    private final ArrayBlockingQueue<Client> TakeOrders;
    private final ArrayBlockingQueue<Order> KitchenOrders;
    private final ArrayBlockingQueue<Order> ServeOrders;
    //private final ArrayList<Client> clientsWait;
    private static volatile boolean isKitchenClosed = false;
    private final Metrics metrics;

    public Waiter(int wId, ArrayBlockingQueue<Client> in, ArrayBlockingQueue<Order> ko, ArrayBlockingQueue<Order> out, Metrics mtr) {
        this.waitId = wId;
        this.TakeOrders = in;
        this.KitchenOrders = ko;
        this.ServeOrders = out;
        //this.clientsWait = cls;
        this.metrics = mtr;
    }

    public void run() {
        while (true) {
            int pollTime = (isKitchenClosed) ? 500 : 50;
            Order readyOrder = null;
            try {
                readyOrder = this.ServeOrders.poll(pollTime, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (readyOrder != null) {
                if (readyOrder.isTimeToStop()) {
                    try {
                        this.ServeOrders.put(readyOrder);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    System.out.println("[WAIT" + this.waitId + "]: Kitchen does not work. I'm going home.");
                    return;
                }
                metrics.recordOrder(readyOrder);
                System.out.println("[WAIT" + this.waitId + "]: Order " + readyOrder.getId() + " has been served!");
                continue;
            }
            if (!isKitchenClosed) {
                Client client = null;
                try {
                    client = this.TakeOrders.poll(pollTime, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                if (client != null) {
                    Order order = client.getOrder();
                    if (order.isTimeToStop()) {
                        isKitchenClosed = true;
                        try {
                            this.KitchenOrders.put(order); // let cookers know that working day is over
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                        System.out.println("[WAIT" + this.waitId + "]: No more orders for today.");
                    } else {
                        try {
                            this.KitchenOrders.put(order); // simply pass the order
                            System.out.println("[WAIT " + waitId +"] Order ID: (" + order.getId() + ") has been put into work! It contains: " + order.getOrder().toString());
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            }
        }
    }
}