package strategy;

public class DefaultTaxStrategy implements TaxStrategy {

    @Override
    public double calculateTax(double income) {
        return income * 0.10; // 10% tax
    }
}
