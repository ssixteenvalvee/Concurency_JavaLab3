package management;
import domain.*;
import workers.Cooker;
import workers.Waiter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.*;

public class Simulation {
    private final static int COOKERS_NUMBER = 5;
    private final static int WAITERS_NUMBER = 2;
    private final static int QUEUE_CAPACITY = 10;
    private final static int WORK_DAY_MS = 12000;

    private final int waiterNum;
    private final int cookerNum;
    private final ArrayBlockingQueue<Client> clientsQueue = new ArrayBlockingQueue<>(QUEUE_CAPACITY*QUEUE_CAPACITY); // why? `cause why not.
    private final ArrayBlockingQueue<Order> ordersQueue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private final ArrayBlockingQueue<Order> ordersDoneQueue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private final HashMap<EquipmentType, Semaphore> equipmentAvailable = new HashMap<>();

    public Simulation(int wn, int cn) {
        this.waiterNum = wn;
        this.cookerNum = cn;
        for (EquipmentType equipment : EquipmentType.values()) {
            this.equipmentAvailable.put(equipment, new Semaphore(equipment.getCapacity()));
        }
    }
    public Simulation() {
        this.waiterNum = WAITERS_NUMBER;
        this.cookerNum = COOKERS_NUMBER;
        for (EquipmentType equipment : EquipmentType.values()) {
            this.equipmentAvailable.put(equipment, new Semaphore(equipment.getCapacity()));
        }
    }

    public void run() throws InterruptedException {
        ThreadLocalRandom TLrandom = ThreadLocalRandom.current();
        ExecutorService cookPool = Executors.newVirtualThreadPerTaskExecutor(); // modern & optimized approach
        ExecutorService waiterPool = Executors.newVirtualThreadPerTaskExecutor();
        Metrics metrics = new Metrics();
        for (int i = 0; i < waiterNum; i++) {
            waiterPool.execute(new Waiter(i, this.clientsQueue, this.ordersQueue, this.ordersDoneQueue, metrics));
        }
        for (int i = 0; i < cookerNum; i++) {
            cookPool.execute(new Cooker(i, this.ordersQueue, this.ordersDoneQueue, this.equipmentAvailable, metrics));
        }
        // general Producer
        try {
            int i = 0;
            long startTime = System.currentTimeMillis();
            while (System.currentTimeMillis() - startTime < WORK_DAY_MS) {
                long now = System.currentTimeMillis();
                ArrayList<Dishes> dishes = Dishes.generateRandomOrder();
                Order order = new Order(i, dishes, now);
                Client client = new Client(i, order);
                this.clientsQueue.put(client);
                Thread.sleep(TLrandom.nextInt(100, 301));
                i++;
                System.out.println("============[Working... " + ((System.currentTimeMillis() - startTime) / 1000) + "]============\n\n");
            }
            System.out.println("=== " + (WORK_DAY_MS / 1000) +" hours passed. Restaurant is closing ===");
            clientsQueue.put(new Client(-1, Order.STOP_PILL)); // stop. It's a poisoned pill method. for waiters.
            for (int j = 0; j < this.cookerNum; j++) {
                this.ordersQueue.put(Order.STOP_PILL); // for cookers
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waiterPool.shutdown();
        cookPool.shutdown();
        System.out.println("\t\tWait a bit...");
        try {
            cookPool.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        for (int i = 0; i < this.waiterNum; i++) {
            this.ordersDoneQueue.put(Order.STOP_PILL); // sim.run() throws InterruptedException because of this.
        }
        waiterPool.shutdown();
        try {
            waiterPool.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        metrics.printStatistics();
    }
}