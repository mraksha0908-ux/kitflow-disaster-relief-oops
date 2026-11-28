package com.kitflow.model;

import com.kitflow.exception.InvalidInputException;

/**
 * INHERITANCE & RUNTIME POLYMORPHISM (CO2): Medical kit with cold-chain priority
 * (weight 1.50 for cold-chain insulin/vaccines, 1.35 for general first-aid).
 */
public class MedicalKit extends ReliefKit {
    private final boolean coldChain;

    public MedicalKit(String id, String name, int stock, boolean coldChain) throws InvalidInputException {
        super(id, name, stock);
        this.coldChain = coldChain;
    }

    public boolean isColdChain() {
        return coldChain;
    }

    @Override
    public double getUrgencyWeight() {
        return coldChain ? 1.50 : 1.35;
    }

    @Override
    public String getCategory() {
        return "MEDICAL";
    }

    @Override
    protected String extraInfo() {
        return String.valueOf(coldChain);
    }

    @Override
    public String describe() {
        return super.describe() + " | coldChain=" + coldChain;
    }
}
