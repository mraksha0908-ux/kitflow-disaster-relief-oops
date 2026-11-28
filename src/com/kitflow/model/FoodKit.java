package com.kitflow.model;

import com.kitflow.exception.InvalidInputException;

/**
 * INHERITANCE & RUNTIME POLYMORPHISM (CO2): Dry ration food kit (weight 1.00).
 */
public class FoodKit extends ReliefKit {
    private final int shelfLifeDays;

    public FoodKit(String id, String name, int stock, int shelfLifeDays) throws InvalidInputException {
        super(id, name, stock);
        if (shelfLifeDays <= 0) {
            throw new InvalidInputException("Shelf life must be positive");
        }
        this.shelfLifeDays = shelfLifeDays;
    }

    public int getShelfLifeDays() {
        return shelfLifeDays;
    }

    @Override
    public double getUrgencyWeight() {
        return 1.00;
    }

    @Override
    public String getCategory() {
        return "FOOD";
    }

    @Override
    protected String extraInfo() {
        return String.valueOf(shelfLifeDays);
    }

    @Override
    public String describe() {
        return super.describe() + " | shelfLife=" + shelfLifeDays + " days";
    }
}
