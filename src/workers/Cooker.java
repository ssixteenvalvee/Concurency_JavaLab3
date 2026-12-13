package workers;
import java.util.HashMap;
import java.util.concurrent.*;
import domain.*;

public class Cooker implements Runnable {
    private final ArrayBlockingQueue<Order> in;
    private final ArrayBlockingQueue<Order> out;
    private final HashMap<EquipmentType, Semaphore> equipmentAvailable;
    private static volatile boolean work_finished = false;

    public Cooker(ArrayBlockingQueue<Order> takeOrderQueue, ArrayBlockingQueue<Order> storeOrderQueue, HashMap<EquipmentType, Semaphore> eq) {
        this.in = takeOrderQueue;
        this.out = storeOrderQueue;
        this.equipmentAvailable = eq;
    }

    public void run() {
        while (true) {
            if (work_finished) {
                System.out.println("[COOK]: The work is done. Going home.");
                return;
            }
            Order order = null;
            try {
                order = in.take();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (order.isTimeToStop()) {
                work_finished = true;
                try {
                    this.out.put(order);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                System.out.println("[COOK]: The work is done. Going home.");
                return;
            }
            for (Dish dish : order.getOrder()) {
                Semaphore equipmentTaken = equipmentAvailable.get(dish.getEqReq());
                try {
                    equipmentTaken.acquire();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                try {
                    System.out.println("[COOK]: Cooking " + dish.getName() + "...");
                    Thread.sleep(dish.getCookingTime());
                } catch (InterruptedException e) {
                    System.out.println("[COOK] Exception: Interrupted");
                    return;
                }
                finally {
                    equipmentTaken.release();
                }
            }
            System.out.println("[COOK]: Order with id: (" + order.getId() + ") is ready!");
            try {
                this.out.put(order);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}