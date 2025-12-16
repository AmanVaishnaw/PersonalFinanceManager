package model;

import java.time.LocalDate;

public abstract class Transaction {
    protected double amount;
    protected Category category;
    protected LocalDate date;

    public Transaction(double amount, Category category, LocalDate date) {
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public Category getCategory() {
        return category;
    }

    public LocalDate getDate() {
        return date;
    }

    public abstract String getType();
}
