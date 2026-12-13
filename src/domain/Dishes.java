package domain;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public enum Dishes {
    PASTA(17 * 15, EquipmentType.SAUCEPAN),
    SOUP(17 * 20, EquipmentType.POT),
    STEAK(17 * 30, EquipmentType.PAN),
    SALAD(17 * 10, EquipmentType.BOWL),
    LEMONADE(17 * 5, EquipmentType.BOWL),
    DUMPLINGS(17 * 15, EquipmentType.POT),
    ENGLISH_BREAKFAST(17 * 10, EquipmentType.PAN),
    PIZZA(17 * 35, EquipmentType.OVEN),
    PIE(17 * 40, EquipmentType.OVEN),
    MEATBALLS(17 * 25, EquipmentType.SAUCEPAN),
    WOK(17 * 15, EquipmentType.BOWL),
    COFFEE(17 * 3, EquipmentType.COFFEE_MACHINE),
    BURGER(17 * 10, EquipmentType.PAN);

    private final int time;
    private final EquipmentType equipment;

    Dishes(int t, EquipmentType eq) {
        this.time = t;
        this.equipment = eq;
    }

    public int getTime() { return time; }
    public EquipmentType getEquipment() { return equipment; }

    public static ArrayList<Dishes> generateRandomOrder() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int ordSize = random.nextInt(1, 5);
        ArrayList<Dishes> order = new ArrayList<>(ordSize);
        for (int i = 0; i < ordSize; i++) {
            int randomIdx = random.nextInt(Dishes.values().length);
            order.add(Dishes.values()[randomIdx]);
        }
        return order;
    }
}