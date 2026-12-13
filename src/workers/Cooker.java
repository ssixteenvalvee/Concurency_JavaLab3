package workers;
import java.util.HashMap;
import java.util.concurrent.*;
import domain.*;

public class Cooker {
    private final ArrayBlockingQueue<Order> in;
    private final ArrayBlockingQueue<Order> out;
    private final HashMap<EquipmentType, Semaphore> equipmentAvailable;
    private static volatile boolean work_finished = false;

    public Cooker(ArrayBlockingQueue<Order> takeOrderQueue, ArrayBlockingQueue<Order> storeOrderQueue, HashMap<EquipmentType, Semaphore> eq) {
        this.in = takeOrderQueue;
        this.out = storeOrderQueue;
        this.equipmentAvailable = eq;
    }

    public void work() throws InterruptedException {
        while (!in.isEmpty() || !work_finished) {
            Order order = in.take();
            if (order.isTimeToStop()) {
                work_finished = true;
            }
            for (Dish dish : order.getOrder()) {
                Semaphore equipmentTaken = equipmentAvailable.get(dish.getEqReq());
                equipmentTaken.acquire();
                try {
                    Thread.sleep(dish.getCookingTime());
                } catch (InterruptedException e) {
                    System.out.println("[COOK] Exception: Interrupted");
                    return;
                }
                finally {
                    equipmentTaken.release();
                }
            }
            this.out.add(order);
        }
    }
}