package com.kitflow.model;

import com.kitflow.exception.InvalidInputException;

/**
 * INHERITANCE & RUNTIME POLYMORPHISM (CO2): Shelter kit (weight 0.90).
 */
public class ShelterKit extends ReliefKit {
    private final int capacityPersons;

    public ShelterKit(String id, String name, int stock, int capacityPersons) throws InvalidInputException {
        super(id, name, stock);
        if (capacityPersons <= 0) {
            throw new InvalidInputException("Shelter capacity must be positive");
        }
        this.capacityPersons = capacityPersons;
    }

    public int getCapacityPersons() {
        return capacityPersons;
    }

    @Override
    public double getUrgencyWeight() {
        return 0.90;
    }

    @Override
    public String getCategory() {
        return "SHELTER";
    }

    @Override
    protected String extraInfo() {
        return String.valueOf(capacityPersons);
    }

    @Override
    public String describe() {
        return super.describe() + " | shelters=" + capacityPersons + " persons";
    }
}
