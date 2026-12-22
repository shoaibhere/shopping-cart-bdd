# Part A — Shopping Cart (Cucumber BDD)

Behaviour-Driven Development for a small `shop.Cart` system, using **Java 17+,
Maven, Cucumber 7 and JUnit 5**. No Spring, database or browser is required.

## System under test

`src/main/java/shop/Cart.java` — all business logic lives here.

| Rule        | Detail |
|-------------|--------|
| Catalogue   | Pen $2, Notebook $5, Backpack $40, Headphones $60. Max 10 of any one item. |
| Adding      | Quantity ≥ 1 (else *"Quantity must be at least 1"*). Re-adding an item increases its quantity. Over 10 → *"Cannot have more than 10 of any item"*. |
| Discounts   | `SAVE10` = 10% off any subtotal. `SAVE20` = 20% off once the subtotal is $100+. Anything else → *"Invalid code"*. |
| Shipping    | $5, free once the **discounted** subtotal is $50+. |

## Project layout

```
pom.xml
src/main/java/shop/
    Cart.java              # business logic
    CartException.java     # clear errors for invalid actions
src/test/java/runner/
    RunCucumberTest.java   # @Suite JUnit Platform runner
src/test/java/steps/
    CartSteps.java         # @Given/@When/@Then step definitions
    Hooks.java             # @Before / @After / @AfterStep
    ParameterTypes.java    # @ParameterType {money} and {code}
    World.java             # shared state injected by picocontainer
src/test/resources/features/cart.feature
src/test/resources/junit-platform.properties
reports/                   # committed HTML + JSON reports
```

## Setup

Requires JDK 17 or newer and Maven 3.9+.

```bash
mvn clean test        # downloads dependencies and runs every scenario
```

## Run commands

| Goal | Command |
|------|---------|
| Run everything | `mvn test` |
| Only smoke tests | `mvn test -Dcucumber.filter.tags="@smoke"` |
| Only regression | `mvn test -Dcucumber.filter.tags="@regression"` |
| Only negative | `mvn test -Dcucumber.filter.tags="@negative"` |
| Exclude negatives | `mvn test -Dcucumber.filter.tags="not @negative"` |
| Smoke but not negative | `mvn test -Dcucumber.filter.tags="@smoke and not @negative"` |

Defaults (plugins, glue, report paths) live in
`src/test/resources/junit-platform.properties`.

## Reports (Task 2F)

Running the suite writes:

- `target/cucumber-report/cucumber.html` — open in a browser
- `target/cucumber-report/cucumber.json`

A committed copy of both is kept in [`reports/`](reports/) so the output is in
the repository without needing to run the build first.

## What maps to the brief

**Task 1** — `@Suite` runner (1A); `cart.feature` with 6+ core scenarios using
Given/When/Then/And/But (1B); step definitions with `{string}`, `{int}` and a
custom `{money}` type, reusing well over 8 steps (1C); `Cart.java` makes every
scenario pass (1D); 3 negative scenarios — quantity 0, an eleventh unit, and an
item absent after removal (1E).

**Task 2** — `Background` plus a `Scenario Outline` with a 6-row Examples table
covering SAVE10, SAVE20 at $99 and $100, an invalid code and the $50 shipping
boundary (2A); a `DataTable` step read with `asMaps()` (2B); `@ParameterType`
`{money}` and `{code}` (2C); `@Before`/`@After`/`@AfterStep` hooks (2D);
`@smoke`/`@regression`/`@negative` tags with the commands above (2E); HTML + JSON
reporting (2F); a shared `World` injected by **cucumber-picocontainer**, with the
cart throwing `CartException` for all three error rules and the exact message
asserted in a Then step (2G).
