package domain;

public enum EquipmentType {
    OVEN(2),
    SAUCEPAN(3),
    PAN(4),
    POT(2),
    BOWL(4),
    COFFEE_MACHINE(3);
    private final int capacity;

    EquipmentType(int capacity) {
        this.capacity = capacity;
    }

    public int getCapacity() {
        return this.capacity;
    }
}