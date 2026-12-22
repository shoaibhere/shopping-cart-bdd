package shop;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A small in-memory shopping cart. All business rules live here, never in the
 * step definitions, so the same logic is exercised whether it is called from
 * Cucumber, a unit test, or real code.
 *
 * Catalogue:  Pen $2, Notebook $5, Backpack $40, Headphones $60.
 * Limits:     at most 10 of any one item.
 * Discounts:  SAVE10 = 10% off any subtotal; SAVE20 = 20% off, but only once the
 *             subtotal reaches $100.
 * Shipping:   $5, free once the discounted subtotal reaches $50.
 */
public class Cart {

    private static final int MAX_PER_ITEM = 10;
    private static final double SHIPPING_FEE = 5.0;
    private static final double FREE_SHIPPING_THRESHOLD = 50.0;
    private static final double SAVE20_THRESHOLD = 100.0;

    private static final Map<String, Double> CATALOGUE = new LinkedHashMap<>();
    static {
        CATALOGUE.put("Pen", 2.0);
        CATALOGUE.put("Notebook", 5.0);
        CATALOGUE.put("Backpack", 40.0);
        CATALOGUE.put("Headphones", 60.0);
    }

    /** Insertion-ordered so dumps and iteration are predictable. */
    private final Map<String, Integer> items = new LinkedHashMap<>();
    private String appliedCode = null;

    /**
     * Adds {@code quantity} of {@code name}. Adding an item already present
     * increases its quantity.
     *
     * @throws CartException if the quantity is below 1, the item is unknown,
     *                       or the total would exceed 10 of that item.
     */
    public void addItem(String name, int quantity) {
        if (quantity < 1) {
            throw new CartException("Quantity must be at least 1");
        }
        if (!CATALOGUE.containsKey(name)) {
            throw new CartException("Unknown item: " + name);
        }
        int newQuantity = items.getOrDefault(name, 0) + quantity;
        if (newQuantity > MAX_PER_ITEM) {
            throw new CartException("Cannot have more than 10 of any item");
        }
        items.put(name, newQuantity);
    }

    /** Removes an item entirely from the cart (no error if it was not present). */
    public void removeItem(String name) {
        items.remove(name);
    }

    public int quantityOf(String name) {
        return items.getOrDefault(name, 0);
    }

    public boolean contains(String name) {
        return items.containsKey(name);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** Price of all items before any discount or shipping. */
    public double subtotal() {
        double sum = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            sum += CATALOGUE.get(entry.getKey()) * entry.getValue();
        }
        return sum;
    }

    /**
     * Records a discount code for later use.
     *
     * @throws CartException "Invalid code" for anything other than SAVE10 / SAVE20.
     */
    public void applyCode(String code) {
        if (!"SAVE10".equals(code) && !"SAVE20".equals(code)) {
            throw new CartException("Invalid code");
        }
        this.appliedCode = code;
    }

    /** Subtotal after the applied discount (SAVE20 only bites at $100+). */
    public double discountedSubtotal() {
        double subtotal = subtotal();
        if ("SAVE10".equals(appliedCode)) {
            return subtotal * 0.90;
        }
        if ("SAVE20".equals(appliedCode) && subtotal >= SAVE20_THRESHOLD) {
            return subtotal * 0.80;
        }
        return subtotal;
    }

    /** $5, or free once the discounted subtotal reaches $50. Empty cart ships nothing. */
    public double shipping() {
        if (isEmpty()) {
            return 0.0;
        }
        return discountedSubtotal() >= FREE_SHIPPING_THRESHOLD ? 0.0 : SHIPPING_FEE;
    }

    /** Final amount the customer pays: discounted subtotal plus shipping. */
    public double total() {
        if (isEmpty()) {
            return 0.0;
        }
        return discountedSubtotal() + shipping();
    }
}
