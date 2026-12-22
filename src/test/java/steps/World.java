package steps;

import shop.Cart;
import shop.CartException;

/**
 * Shared state injected into every step and hook class by cucumber-picocontainer.
 * Because all glue classes declare a {@code World} constructor parameter, they
 * receive the SAME instance for the duration of a single scenario, giving them a
 * common cart and a place to stash a caught exception for "expected error" checks.
 */
public class World {

    /** The cart under test. Replaced with a fresh one by the @Before hook. */
    public Cart cart = new Cart();

    /** The last exception caught in a "tries to ..." step, or null if none. */
    public CartException caughtException;
}
