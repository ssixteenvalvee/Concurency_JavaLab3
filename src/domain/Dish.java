package domain;

public class Dish {
    private final String name;
    private final int cookTimeMs;
    private final EquipmentType required;

    Dish(String n, int time, EquipmentType t) {
        this.name = n;
        this.cookTimeMs = time;
        this.required = t;
    }

    public String getName() {
        return this.name;
    }
    public int getCookingTime() {
        return this.cookTimeMs;
    }
    public EquipmentType getEqReq() {
        return this.required;
    }
}