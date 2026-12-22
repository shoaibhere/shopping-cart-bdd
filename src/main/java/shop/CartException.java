package shop;

/**
 * Raised by {@link Cart} when the customer attempts an action the business rules
 * forbid (bad quantity, exceeding the per-item limit, or an unknown discount code).
 * Carrying a clear message lets the step definitions assert the exact wording.
 */
public class CartException extends RuntimeException {

    public CartException(String message) {
        super(message);
    }
}
