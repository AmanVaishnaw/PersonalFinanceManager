package model;

import java.time.LocalDate;

public class Income extends Transaction {

    public Income(double amount, Category category, LocalDate date) {
        super(amount, category, date);
    }

    @Override
    public String getType() {
        return "INCOME";
    }
}
