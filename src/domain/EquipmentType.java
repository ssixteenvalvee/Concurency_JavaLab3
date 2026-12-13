package domain;

public enum EquipmentType {
    OVEN(2),
    SAUCEPAN(2),
    PAN(3),
    POT(2),
    BOWL(4),
    STOVE(4);
    private final int capacity;

    EquipmentType(int capacity) {
        this.capacity = capacity;
    }

    public int getCapacity() {
        return this.capacity;
    }
}