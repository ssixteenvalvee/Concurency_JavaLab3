package workers;
import java.util.HashMap;
import java.util.concurrent.*;
import domain.*;
import management.Metrics;

public class Cooker implements Runnable {
    private final int cookId;
    private final ArrayBlockingQueue<Order> in;
    private final ArrayBlockingQueue<Order> out;
    private final HashMap<EquipmentType, Semaphore> equipmentAvailable;
    private final Metrics metrics;
    //private static volatile boolean work_finished = false;

    public Cooker(int cId, ArrayBlockingQueue<Order> takeOrderQueue, ArrayBlockingQueue<Order> storeOrderQueue, HashMap<EquipmentType, Semaphore> eq, Metrics metrics) {
        this.cookId = cId;
        this.in = takeOrderQueue;
        this.out = storeOrderQueue;
        this.equipmentAvailable = eq;
        this.metrics = metrics;
    }

    public void run() {
        long shiftStartTime = System.currentTimeMillis();
        while (true) {
            Order order = null;
            try {
                order = in.take();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (order.isTimeToStop()) {
                //work_finished = true;
                metrics.recordShiftTime(cookId, System.currentTimeMillis() - shiftStartTime);
                /*
                try {
                    this.out.put(order);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

                 */
                System.out.println("[COOK " + cookId + "]: The work is done. Going home.");
                return;
            }
            order.setAcceptedAt(System.currentTimeMillis());
            long busyStartTime = System.currentTimeMillis();
            for (Dishes dish : order.getOrder()) {
                Semaphore equipmentTaken = equipmentAvailable.get(dish.getEquipment());
                if (!equipmentTaken.tryAcquire()) {
                    System.out.println("[COOK " +cookId+ "]: I can't cook " + dish.name() + "! I need " + dish.getEquipment() +"! I'll wait.");
                    try {
                        equipmentTaken.acquire();

                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                try {
                    System.out.println("[COOK " + cookId + "]: Cooking " + dish.name() + "...");
                    Thread.sleep(dish.getTime());
                } catch (InterruptedException e) {
                    System.out.println("[COOK " + cookId +"] Exception: Interrupted");
                    return;
                }
                finally {
                    equipmentTaken.release();
                }
            }
            order.setReadyAt(System.currentTimeMillis());
            long busyTime = System.currentTimeMillis() - busyStartTime;
            metrics.recordBusyTime(cookId, busyTime);
            System.out.println("[COOK " + cookId + "]: Order with id: (" + order.getId() + ") is ready!");
            try {
                this.out.put(order);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            //metrics
        }
    }
}