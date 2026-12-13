package domain;

public class Dish {
    private final Dishes dish;
    //private final EquipmentType required;

    Dish(Dishes d) {
        this.dish = d;
    }

    public String getName() {
        return this.dish.name();
    }
    public int getCookingTime() {
        return this.dish.getTime();
    }
    /*
    public EquipmentType getEqReq() {
        return this.required;
    }

     */
}