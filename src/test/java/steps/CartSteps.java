package steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.CartException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Step definitions for the shopping cart. They do no arithmetic of their own:
 * every rule is delegated to {@link shop.Cart}. State is shared through the
 * injected {@link World}, so these steps are reused freely across scenarios.
 */
public class CartSteps {

    private static final double DELTA = 0.001;

    private final World world;

    public CartSteps(World world) {
        this.world = world;
    }

    // ---------- Given ----------

    @Given("the cart is empty")
    public void theCartIsEmpty() {
        assertTrue(world.cart.isEmpty(), "Cart should start empty");
    }

    /** Set-up form of adding. Quantities of 0 are skipped so it is safe in outlines. */
    @Given("the customer has added {int} {string}")
    public void theCustomerHasAdded(int quantity, String item) {
        if (quantity > 0) {
            world.cart.addItem(item, quantity);
        }
    }

    // ---------- When ----------

    @When("the customer adds {int} {string}")
    public void theCustomerAdds(int quantity, String item) {
        world.cart.addItem(item, quantity);
    }

    @When("the customer removes {string}")
    public void theCustomerRemoves(String item) {
        world.cart.removeItem(item);
    }

    @When("the customer adds these items:")
    public void theCustomerAddsTheseItems(DataTable table) {
        List<Map<String, String>> rows = table.asMaps();
        for (Map<String, String> row : rows) {
            world.cart.addItem(row.get("item"), Integer.parseInt(row.get("quantity")));
        }
    }

    @When("the customer applies the discount code {code}")
    public void theCustomerAppliesTheDiscountCode(String code) {
        world.cart.applyCode(code);
    }

    /** NONE means "no code"; valid codes are applied; invalid codes are caught. */
    @When("the customer tries to apply the discount code {code}")
    public void theCustomerTriesToApplyTheDiscountCode(String code) {
        if ("NONE".equals(code)) {
            return;
        }
        try {
            world.cart.applyCode(code);
        } catch (CartException e) {
            world.caughtException = e;
        }
    }

    @When("the customer tries to add {int} {string}")
    public void theCustomerTriesToAdd(int quantity, String item) {
        try {
            world.cart.addItem(item, quantity);
        } catch (CartException e) {
            world.caughtException = e;
        }
    }

    // ---------- Then ----------

    @Then("the cart should contain {int} {string}")
    public void theCartShouldContain(int quantity, String item) {
        assertEquals(quantity, world.cart.quantityOf(item),
                "Unexpected quantity of " + item);
    }

    @Then("the cart should not contain {string}")
    public void theCartShouldNotContain(String item) {
        assertFalse(world.cart.contains(item),
                item + " should not be in the cart");
    }

    @Then("the cart should be empty")
    public void theCartShouldBeEmpty() {
        assertTrue(world.cart.isEmpty(), "Cart should be empty");
    }

    @Then("the subtotal should be {money}")
    public void theSubtotalShouldBe(double expected) {
        assertEquals(expected, world.cart.subtotal(), DELTA);
    }

    @Then("the discounted subtotal should be {money}")
    public void theDiscountedSubtotalShouldBe(double expected) {
        assertEquals(expected, world.cart.discountedSubtotal(), DELTA);
    }

    @Then("the shipping should be {money}")
    public void theShippingShouldBe(double expected) {
        assertEquals(expected, world.cart.shipping(), DELTA);
    }

    @Then("the cart total should be {money}")
    public void theCartTotalShouldBe(double expected) {
        assertEquals(expected, world.cart.total(), DELTA);
    }

    @Then("the error message should be {string}")
    public void theErrorMessageShouldBe(String expectedMessage) {
        assertNotNull(world.caughtException,
                "Expected an error, but none was raised");
        assertEquals(expectedMessage, world.caughtException.getMessage());
    }
}
