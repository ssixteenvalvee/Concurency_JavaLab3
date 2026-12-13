package management;
import domain.Order;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.LongAdder;

public class Metrics {
    private final ConcurrentLinkedQueue<Order> finishedOrders = new ConcurrentLinkedQueue<>();
    private final ConcurrentHashMap<Integer, LongAdder> busyTimes = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, LongAdder> shiftTimes = new ConcurrentHashMap<>();

    public void recordOrder(Order order) {
        finishedOrders.add(order);
    }

    public void recordBusyTime(int cookId, long timeMs) {
        busyTimes.computeIfAbsent(cookId, k -> new LongAdder()).add(timeMs);
    }

    public void recordShiftTime(int cookId, long timeMs) {
        shiftTimes.computeIfAbsent(cookId, k -> new LongAdder()).add(timeMs);
    }

    public void printStatistics() {
        System.out.println("\n=== WORKING DAY STATISTICS ===");
        if (finishedOrders.isEmpty()) {
            System.out.println("No orders. This place is awful I suppose.");
            return;
        }

        long totalWaitTime = 0;
        long totalCookingTime = 0;
        long maxWaitTime = 0;

        for (Order order : finishedOrders) {
            totalWaitTime += order.getWaitTime();
            totalCookingTime += order.getCookingTime();
            if (order.getWaitTime() > maxWaitTime) {
                maxWaitTime = order.getWaitTime();
            }
        }
        int count = finishedOrders.size();

        double avgWaitMin = (totalWaitTime / (double) count) / 17.0;
        double avgCookMin = (totalCookingTime / (double) count) / 17.0;
        double maxWaitMin = maxWaitTime / 17.0;

        System.out.printf("Orders done: %d\n", count);
        System.out.printf("Average time clients spent in queue: %.2f min.\n", avgWaitMin);
        System.out.printf("Average cooking time: %.2f min.\n", avgCookMin);
        System.out.printf("Maximum waiting time: %.2f min.\n", maxWaitMin);

        System.out.println("\n=== COOKS PERFORMANCE ===");
        shiftTimes.forEach((cookId, shiftAdder) -> {
            long totalShift = shiftAdder.sum();
            long totalBusy = busyTimes.getOrDefault(cookId, new LongAdder()).sum();
            double utilization = (totalShift == 0) ? 0 : ((double) totalBusy / totalShift) * 100;
            System.out.printf("Cook #%d: Busy %.0f ms / Shift %.0f ms. Utilization: %.1f%%\n",
                    cookId, (double)totalBusy, (double)totalShift, utilization);
        });
    }
}