package exception;

public class InvalidCurrencyException extends Exception {

    private String invalidValue;

    // Constructor with invalid value
    public InvalidCurrencyException(String invalidValue) {
        super("Invalid currency value entered: " + invalidValue +
              ". Amount must be a positive numeric value.");
        this.invalidValue = invalidValue;
    }

    // Getter (optional but professional)
    public String getInvalidValue() {
        return invalidValue;
    }
}
