@checkout
Feature: Checkout

  @smoke @screenshots
  Scenario: A new customer places an order with cash on delivery
    Given a new customer has these items in the cart:
      | product id | quantity |
      | 12         | 1        |
    When I open the cart
    And I check out to this address paying by cash on delivery:
      | fullName | line1              | city   | pincode | phone      |
      | Asha Rao | Lake View Street 4 | Mysuru | 570001  | 9000000002 |
    Then I see this message:
      """
      Thank you! Your order #<order id> has been placed.
      """
    And the order status is "Placed"

  Scenario Outline: Paying by <payment> also places the order
    Given a new customer has these items in the cart:
      | product id | quantity |
      | 1          | 1        |
    When I open the cart
    And I check out to this address paying by <payment>:
      | fullName | line1              | city   | pincode | phone      |
      | Asha Rao | Lake View Street 4 | Mysuru | 570001  | 9000000002 |
    Then the order status is "Placed"

    Examples:
      | payment |
      | UPI     |
      | card    |
