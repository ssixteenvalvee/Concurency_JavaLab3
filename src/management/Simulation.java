package management;
import domain.*;

import java.util.HashMap;
import java.util.concurrent.*;

public class Simulation {
    private final static int COOKERS_NUMBER = 5;
    private final static int WAITERS_NUMBER = 2;
    private final static int QUEUE_CAPACITY = 10;

    private final int waiterNum;
    private final int cookerNum;
    private ArrayBlockingQueue<Order> ordersQueue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private ArrayBlockingQueue<Order> ordersDoneQueue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private final HashMap<EquipmentType, Semaphore> equipmentAvailable = new HashMap<>();

    public Simulation(int wn, int cn) {
        this.waiterNum = wn;
        this.cookerNum = cn;
        for (EquipmentType equipment : EquipmentType.values()) {
            this.equipmentAvailable.put(equipment, new Semaphore(equipment.getCapacity()));
        }
    }

    public void run() {
        ExecutorService cookPool = Executors.newVirtualThreadPerTaskExecutor(); // modern & optimized approach
        ExecutorService waiterPool = Executors.newVirtualThreadPerTaskExecutor();

        /*
        for(int i = 0; i < COOKERS_NUMBER; i++) {

        }
         */
    }

}