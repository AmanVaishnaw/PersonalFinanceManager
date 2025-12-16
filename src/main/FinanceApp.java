package main;

import exception.InvalidCategoryException;
import exception.InvalidCurrencyException;
import exception.OverBudgetException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner; // 1. IMPORT NEW EXCEPTION
import model.*;
import report.Report;
import util.CSVUtil;

public class FinanceApp {

    static Scanner sc = new Scanner(System.in);
    static String path = "data/transactions.csv";

    // Constants
    private static final double BUDGET_LIMIT = 20000;
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_RESET = "\u001B[0m";

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nSelect an action:");
            System.out.println("1. Add Transaction");
            System.out.println("2. View All Transactions");
            System.out.println("3. Search Transactions");
            System.out.println("4. Generate Monthly Report");
            System.out.println("5. Exit");
            System.out.print("> ");

            String choiceStr = sc.next();
            int choice = -1;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1 ->
                    addTransaction();
                case 2 ->
                    viewTransactions();
                case 3 ->
                    searchTransactions();
                case 4 ->
                    generateReport();
                case 5 ->
                    System.exit(0);
                default ->
                    System.out.println("Invalid choice");
            }
        }
    }

    // ---------------- ADD TRANSACTION ----------------
    static void addTransaction() {
        try {
            System.out.print("Type (INCOME/EXPENSE): ");
            String type = sc.next().toUpperCase();

            // Currency Check
            System.out.print("Amount: ");
            String amountStr = sc.next();
            double amount;
            try {
                amount = Double.parseDouble(amountStr);
                if (amount < 0) {
                    throw new InvalidCurrencyException(amountStr);
                }
            } catch (NumberFormatException e) {
                throw new InvalidCurrencyException(amountStr);
            }

            // Budget Check
            if (type.equals("EXPENSE") && amount > BUDGET_LIMIT) {
                throw new OverBudgetException("❌ ERROR: Expense exceeds the limit of " + BUDGET_LIMIT + "!");
            }

            // 2. CATEGORY CHECK LOGIC
            System.out.print("Category: ");
            String categoryStr = sc.next().toUpperCase();
            Category category;
            try {
                // Try to convert string to Enum
                category = Category.valueOf(categoryStr);
            } catch (IllegalArgumentException e) {
                // If it fails, throw our new RED Alert Exception
                throw new InvalidCategoryException(categoryStr);
            }

            System.out.print("Date (yyyy-MM-dd): ");
            String dateStr = sc.next();
            LocalDate date = LocalDate.parse(dateStr);

            String row = type + "," + amount + "," + category + "," + date;
            CSVUtil.addTransaction(path, row);

            System.out.println("Transaction added successfully!");

        } catch (InvalidCurrencyException e) {
            System.out.println(ANSI_RED + e.getMessage() + ANSI_RESET);
        } catch (OverBudgetException e) {
            System.out.println(ANSI_RED + e.getMessage() + ANSI_RESET);
        } catch (InvalidCategoryException e) {
            // 3. CATCH AND PRINT CATEGORY ERROR
            System.out.println(ANSI_RED + e.getMessage() + ANSI_RESET);
            System.out.println("Allowed Categories: " + Arrays.toString(Category.values()));
        } catch (Exception e) {
            System.out.println("Invalid input! Check your date format.");
        }
    }

    // ---------------- VIEW ALL ----------------
    static void viewTransactions() {
        CSVUtil.readTransactions(path)
                .forEach(t
                        -> System.out.println(
                        t.getType() + " | "
                        + t.getAmount() + " | "
                        + t.getCategory() + " | "
                        + t.getDate()));
    }

    // ---------------- SEARCH ----------------
    static void searchTransactions() {
        System.out.print("Enter category: ");
        String catInput = sc.next().toUpperCase();
        try {
            // Also added check here for consistency
            Category cat;
            try {
                cat = Category.valueOf(catInput);
            } catch (IllegalArgumentException e) {
                throw new InvalidCategoryException(catInput);
            }

            CSVUtil.readTransactions(path).stream()
                    .filter(t -> t.getCategory() == cat)
                    .forEach(t
                            -> System.out.println(
                            t.getType() + " | "
                            + t.getAmount() + " | "
                            + t.getDate()));

        } catch (InvalidCategoryException e) {
            System.out.println(ANSI_RED + e.getMessage() + ANSI_RESET);
            System.out.println("Allowed: " + Arrays.toString(Category.values()));
        }
    }

    // ---------------- REPORT ----------------
    static void generateReport() {
        List<Transaction> list = CSVUtil.readTransactions(path);

        double income = list.stream()
                .filter(t -> t instanceof Income)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double expense = list.stream()
                .filter(t -> t instanceof Expense)
                .mapToDouble(Transaction::getAmount)
                .sum();

        if (income == 0) {
            System.out.println("No income data available.");
            return;
        }

        double savingsRatio = (income - expense) / income;

        try {
            if (expense > BUDGET_LIMIT) {
                throw new OverBudgetException("⚠ WARNING: Total monthly expenses have exceeded " + BUDGET_LIMIT + "!");
            }
        } catch (OverBudgetException e) {
            System.out.println(ANSI_RED + e.getMessage() + ANSI_RESET);
        }

        Report report = new Report.Builder()
                .income(income)
                .expense(expense)
                .savings(savingsRatio)
                .build();

        report.print();
        writeMonthlySummary(income, expense, savingsRatio);
    }

    static void writeMonthlySummary(double income, double expense, double savingsRatio) {
        String summaryPath = "data/monthly_summary.csv";
        try {
            File file = new File(summaryPath);
            boolean isNewFile = !file.exists();
            BufferedWriter bw = new BufferedWriter(new FileWriter(file, true));

            if (isNewFile) {
                bw.write("TotalIncome,TotalExpense,SavingsRatio");
                bw.newLine();
            }
            bw.write(income + "," + expense + "," + savingsRatio);
            bw.newLine();
            bw.close();
            System.out.println("Monthly summary saved.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
