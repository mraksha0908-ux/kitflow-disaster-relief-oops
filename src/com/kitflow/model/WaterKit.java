package com.kitflow.model;

import com.kitflow.exception.InvalidInputException;

/**
 * INHERITANCE & RUNTIME POLYMORPHISM (CO2): Drinking water pack (weight 1.25).
 */
public class WaterKit extends ReliefKit {
    private final int litres;

    public WaterKit(String id, String name, int stock, int litres) throws InvalidInputException {
        super(id, name, stock);
        if (litres <= 0) {
            throw new InvalidInputException("Litres per pack must be positive");
        }
        this.litres = litres;
    }

    public int getLitres() {
        return litres;
    }

    @Override
    public double getUrgencyWeight() {
        return 1.25;
    }

    @Override
    public String getCategory() {
        return "WATER";
    }

    @Override
    protected String extraInfo() {
        return String.valueOf(litres);
    }

    @Override
    public String describe() {
        return super.describe() + " | litres/pack=" + litres;
    }
}
