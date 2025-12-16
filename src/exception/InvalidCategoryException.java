package exception;

public class InvalidCategoryException extends Exception {
    public InvalidCategoryException(String invalidInput) {
        super("❌ ERROR: '" + invalidInput + "' is not a valid category!");
    }
}