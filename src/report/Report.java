package report;

public class Report {
    private double income;
    private double expense;
    private double savingsRatio;

    private Report(Builder b) {
        this.income = b.income;
        this.expense = b.expense;
        this.savingsRatio = b.savingsRatio;
    }

    public void print() {
        System.out.println("Total Income  : " + income);
        System.out.println("Total Expense : " + expense);
        System.out.println("Savings Ratio : " + savingsRatio);
    }

    public static class Builder {
        private double income;
        private double expense;
        private double savingsRatio;

        public Builder income(double i) {
            this.income = i; return this;
        }
        public Builder expense(double e) {
            this.expense = e; return this;
        }
        public Builder savings(double s) {
            this.savingsRatio = s; return this;
        }
        public Report build() {
            return new Report(this);
        }
    }
}
