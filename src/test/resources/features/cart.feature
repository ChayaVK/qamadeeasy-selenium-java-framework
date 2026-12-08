@cart
Feature: Cart and coupons

  @smoke
  Scenario: Adding 2 of a product makes the line total price x 2
    Given I am logged in as a new customer
    When I add 2 of product 12 to the cart
    Then the line total of "Pulse Buds Pro" is 13998 rupees

  Scenario Outline: Coupon <code> gives the right discount
    Given a new customer has these items in the cart:
      | product id | quantity |
      | <product>  | <qty>    |
    When I open the cart
    And I apply the coupon "<code>"
    Then the discount is <discount> rupees
    And the total is the subtotal minus the discount

    Examples:
      | code       | product | qty | discount |
      | QA10       | 12      | 2   | 1400     |
      | WELCOME100 | 12      | 1   | 100      |
      | FLAT500    | 7       | 1   | 500      |

  Scenario: An expired coupon is rejected
    Given a new customer has these items in the cart:
      | product id | quantity |
      | 12         | 1        |
    When I open the cart
    And I apply the coupon "EXPIRED20"
    Then I see the coupon error "This coupon has expired"

  Scenario: Emptying the cart removes everything
    Given a new customer has these items in the cart:
      | product id | quantity |
      | 1          | 1        |
      | 12         | 2        |
    When I open the cart
    Then the cart has 2 items
    When I empty the cart
    Then the cart is empty on the page and on the server
