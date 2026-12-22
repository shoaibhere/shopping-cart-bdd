package steps;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import shop.Cart;

/**
 * Lifecycle hooks. World is injected so the hooks and the step class share the
 * same cart instance within a scenario.
 */
public class Hooks {

    private final World world;

    public Hooks(World world) {
        this.world = world;
    }

    /** Fresh, empty cart before each scenario. */
    @Before
    public void setUp() {
        world.cart = new Cart();
        world.caughtException = null;
    }

    /** Clean up after each scenario. */
    @After
    public void tearDown() {
        world.cart = null;
        world.caughtException = null;
    }

    /** On a failed step, attach a diagnostic message using the Scenario object. */
    @AfterStep
    public void afterStep(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.log("A step failed in scenario: " + scenario.getName()
                    + " [" + scenario.getStatus() + "]");
        }
    }
}
