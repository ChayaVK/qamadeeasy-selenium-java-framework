@search
Feature: Search and sort products
  Customers find products by searching and sorting the list.

  Background:
    Given I am on the products page

  @smoke
  Scenario Outline: Searching for "<term>" shows the matching products
    When I search for "<term>"
    Then I see <count> products
    And every product name contains "<word>"

    Examples:
      | term   | count | word   |
      | nova   | 5     | Nova   |
      | laptop | 6     | Laptop |

  Scenario: Searching for "buds" shows exactly these products
    When I search for "buds"
    Then I see these products:
      | Pulse Buds Pro  |
      | Pulse Buds Lite |

  Scenario: A search with no matches shows nothing
    When I search for "qwerty"
    Then I see 0 products

  Scenario: Sorting by price from low to high
    When I sort by price from low to high
    Then the prices go up
