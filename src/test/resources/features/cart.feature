Feature: Shopping cart
  As a customer of the shop
  I want items, discounts and shipping to be priced by clear rules
  So that I always pay the correct total

  Background:
    Given the cart is empty

  # ---------- Task 1B: core behaviour (one behaviour per scenario) ----------

  @smoke @regression
  Scenario: Add a single item to the cart
    When the customer adds 1 "Notebook"
    Then the cart should contain 1 "Notebook"
    And the subtotal should be $5

  @regression
  Scenario: Adding the same item twice increases its quantity
    Given the customer has added 1 "Pen"
    When the customer adds 1 "Pen"
    Then the cart should contain 2 "Pen"
    But the cart should not contain "Notebook"

  @regression
  Scenario: Remove an item from the cart
    Given the customer has added 1 "Backpack"
    And the customer has added 2 "Pen"
    When the customer removes "Backpack"
    Then the cart should not contain "Backpack"
    And the cart should contain 2 "Pen"

  @smoke @regression
  Scenario: An empty cart totals zero
    Then the cart total should be $0

  @regression
  Scenario: Subtotal of mixed items
    Given the customer has added 1 "Pen"
    And the customer has added 1 "Notebook"
    And the customer has added 1 "Backpack"
    Then the subtotal should be $47

  @regression
  Scenario: Shipping is charged below fifty dollars
    Given the customer has added 1 "Backpack"
    Then the shipping should be $5
    And the cart total should be $45

  @smoke @regression
  Scenario: Shipping is free at fifty dollars or more
    Given the customer has added 1 "Headphones"
    Then the shipping should be $0
    And the cart total should be $60

  # ---------- Task 1E: negative scenarios (something refused or absent) ----------

  @negative
  Scenario: A quantity of zero is refused
    When the customer tries to add 0 "Pen"
    Then the error message should be "Quantity must be at least 1"
    And the cart should be empty

  @negative
  Scenario: An eleventh unit of an item is refused
    Given the customer has added 10 "Pen"
    When the customer tries to add 1 "Pen"
    Then the error message should be "Cannot have more than 10 of any item"
    And the cart should contain 10 "Pen"

  @negative
  Scenario: A removed item no longer appears in the cart
    Given the customer has added 3 "Notebook"
    When the customer removes "Notebook"
    Then the cart should not contain "Notebook"
    And the cart should be empty

  # ---------- Task 2B: data table ----------

  @regression
  Scenario: Add several items from a table
    When the customer adds these items:
      | item       | quantity |
      | Pen        | 3        |
      | Notebook   | 2        |
      | Headphones | 1        |
    Then the cart should contain 3 "Pen"
    And the cart should contain 2 "Notebook"
    And the subtotal should be $76

  # ---------- Task 2G: expected errors (all three error rules) ----------

  @negative
  Scenario: An invalid discount code is rejected with a clear message
    Given the customer has added 1 "Notebook"
    When the customer tries to apply the discount code BOGUS
    Then the error message should be "Invalid code"

  # ---------- Task 2A: Scenario Outline covering discounts and the shipping boundary ----------

  @regression
  Scenario Outline: Discount codes and the fifty-dollar shipping boundary
    Given the customer has added <backpacks> "Backpack"
    And the customer has added <notebooks> "Notebook"
    And the customer has added <pens> "Pen"
    When the customer tries to apply the discount code <code>
    Then the cart total should be $<total>

    Examples:
      | backpacks | notebooks | pens | code   | total | note                                    |
      | 0         | 2         | 0    | SAVE10 | 14    | $10 - 10% = $9, plus $5 shipping         |
      | 2         | 3         | 2    | SAVE20 | 99    | subtotal $99: SAVE20 does not apply yet  |
      | 2         | 4         | 0    | SAVE20 | 80    | subtotal $100: SAVE20 gives 20% off      |
      | 0         | 4         | 0    | BOGUS  | 25    | invalid code ignored: $20 plus $5        |
      | 1         | 2         | 0    | NONE   | 50    | subtotal $50: free shipping              |
      | 0         | 9         | 2    | NONE   | 54    | subtotal $49: $5 shipping charged        |
