package com.kitflow.model;

import com.kitflow.api.Persistable;
import com.kitflow.exception.InsufficientStockException;
import com.kitflow.exception.InvalidInputException;
import java.util.Locale;

/**
 * ENCAPSULATION, ABSTRACTION & SYNCHRONIZATION (CO2, CO3, CO4):
 * Abstract parent for all disaster relief kits with thread-safe stock operations.
 */
public abstract class ReliefKit implements Persistable {
    private final String kitId;
    private final String name;
    private int stock;

    protected ReliefKit(String kitId, String name, int stock) throws InvalidInputException {
        if (kitId == null || kitId.isBlank()) {
            throw new InvalidInputException("Kit id cannot be empty");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Kit name cannot be empty");
        }
        if (stock < 0) {
            throw new InvalidInputException("Stock cannot be negative");
        }
        this.kitId = kitId.trim().toUpperCase();
        this.name = name.trim();
        this.stock = stock;
    }

    public String getKitId() {
        return kitId;
    }

    public String getName() {
        return name;
    }

    public synchronized int getStock() {
        return stock;
    }

    /** Compile-time polymorphism (Overload 1): add stock without note. */
    public synchronized void addStock(int qty) throws InvalidInputException {
        if (qty <= 0) {
            throw new InvalidInputException("Restock quantity must be positive");
        }
        stock += qty;
    }

    /** Compile-time polymorphism (Overload 2): add stock with supplier/batch note. */
    public synchronized void addStock(int qty, String note) throws InvalidInputException {
        addStock(qty);
    }

    /** Thread-safe stock deduction throwing InsufficientStockException when stock is short. */
    public synchronized void removeStock(int qty) throws InsufficientStockException, InvalidInputException {
        if (qty <= 0) {
            throw new InvalidInputException("Quantity must be positive");
        }
        if (qty > stock) {
            throw new InsufficientStockException(name, qty, stock);
        }
        stock -= qty;
    }

    /** How much more urgent this kit category is (medical > water > food > shelter). */
    public abstract double getUrgencyWeight();

    public abstract String getCategory();

    protected abstract String extraInfo();

    public String describe() {
        return String.format(Locale.US, "[%s] %s (%s) | stock=%d | weight=%.2f",
                getCategory(), name, kitId, getStock(), getUrgencyWeight());
    }

    @Override
    public String toCsv() {
        return getCategory() + "," + kitId + "," + name + "," + getStock() + "," + extraInfo();
    }

    @Override
    public String toString() {
        return name + " (" + kitId + ")";
    }
}
