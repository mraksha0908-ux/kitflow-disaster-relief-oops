package com.kitflow.model;

import com.kitflow.exception.InvalidInputException;

/**
 * FACTORY & POLYMORPHISM (CO2, CO5): Reconstructs the appropriate ReliefKit subclass
 * from a comma-separated inventory file line.
 */
public class KitFactory {
    public static ReliefKit fromCsv(String line) throws InvalidInputException {
        String[] parts = line.split(",");
        if (parts.length < 5) {
            throw new InvalidInputException("Bad kit line: " + line);
        }
        String type = parts[0].trim().toUpperCase();
        String id = parts[1].trim();
        String name = parts[2].trim();
        String stockStr = parts[3].trim();
        String extra = parts[4].trim();

        try {
            int stock = Integer.parseInt(stockStr);
            switch (type) {
                case "FOOD":
                    return new FoodKit(id, name, stock, Integer.parseInt(extra));
                case "WATER":
                    return new WaterKit(id, name, stock, Integer.parseInt(extra));
                case "MEDICAL":
                    return new MedicalKit(id, name, stock, Boolean.parseBoolean(extra));
                case "SHELTER":
                    return new ShelterKit(id, name, stock, Integer.parseInt(extra));
                default:
                    throw new InvalidInputException("Unknown kit type: " + type);
            }
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Number expected in kit line: " + line);
        }
    }
}
