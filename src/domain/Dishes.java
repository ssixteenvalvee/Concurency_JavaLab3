package domain;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public enum Dishes {
    // Блюдо        время (мс)   Оборудование
    PASTA(17 * 15, EquipmentType.SAUCEPAN),
    SOUP(17 * 20, EquipmentType.POT),
    STEAK(17 * 30, EquipmentType.PAN),
    SALAD(17 * 10, EquipmentType.BOWL),
    LEMONADE(17 * 5, EquipmentType.BOWL),
    VENGEANCE(17 * 1, EquipmentType.BOWL),
    PIZZA(17 * 35, EquipmentType.OVEN),
    PIE(17 * 40, EquipmentType.OVEN);

    private final int time;
    private final EquipmentType equipment;

    Dishes(int t, EquipmentType eq) {
        this.time = t;
        this.equipment = eq;
    }

    public int getTime() { return time; }
    public EquipmentType getEquipment() { return equipment; }

    public static ArrayList<Dish> generateRandomOrder() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int ordSize = random.nextInt(1, 4);
        ArrayList<Dish> order = new ArrayList<>(ordSize);
        for (int i = 0; i < ordSize; i++) {
            int randomIdx = random.nextInt(Dishes.values().length);
            order.add(new Dish(Dishes.values()[randomIdx]));
        }
        return order;
    }
}