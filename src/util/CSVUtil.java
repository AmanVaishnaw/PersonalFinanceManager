package util;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Category;
import model.Expense;
import model.Income;
import model.Transaction;

public class CSVUtil {

    // READ transactions
	public static List<Transaction> readTransactions(String path) {

	    List<Transaction> list = new ArrayList<>();

	    try (BufferedReader br = new BufferedReader(new FileReader(path))) {

	        String line;
	        boolean skipHeader = true;

	        while ((line = br.readLine()) != null) {

	            if (line.trim().isEmpty())
	                continue;

	            if (skipHeader) {
	                skipHeader = false;
	                continue;
	            }

	            String[] r = line.split(",");

	            if (r.length < 4)
	                continue;

	            String type = r[0];
	            double amt = Double.parseDouble(r[1]);
	            Category cat = Category.valueOf(r[2]);

	            LocalDate date;
	            try {
	                date = LocalDate.parse(r[3]); // yyyy-MM-dd
	            } catch (DateTimeParseException e) {
	                DateTimeFormatter f =
	                        DateTimeFormatter.ofPattern("dd-MM-yyyy");
	                date = LocalDate.parse(r[3], f);
	            }

	            if (type.equals("INCOME"))
	                list.add(new Income(amt, cat, date));
	            else
	                list.add(new Expense(amt, cat, date));
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return list;
	}



    // ⭐ ADD TRANSACTION (THIS IS THE IMPORTANT ONE)
	public static void addTransaction(String path, String row) {
	    try (BufferedWriter bw =
	            new BufferedWriter(new FileWriter(path, true))) {

	        bw.write(row);
	        bw.newLine();   // newline AFTER writing

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

}
