package domain;

public enum EquipmentType {
    OVEN(1),
    SAUCEPAN(2),
    PAN(4),
    POT(2),
    BOWL(5),
    STOVE(4);
    private final int capacity;

    EquipmentType(int capacity) {
        this.capacity = capacity;
    }

    public int getCapacity() {
        return this.capacity;
    }
}