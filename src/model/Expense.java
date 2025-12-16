package model;

import java.time.LocalDate;

public class Expense extends Transaction {

    public Expense(double amount, Category category, LocalDate date) {
        super(amount, category, date);
    }

    @Override
    public String getType() {
        return "EXPENSE";
    }
}
