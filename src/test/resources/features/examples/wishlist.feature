# A feature still being written: its steps have no Java code yet.
# The runner skips @wip, so it never breaks a normal run.
@wip
Feature: Wishlist

  Scenario: Saving a product for later
    Given I am logged in as a new customer
    When I save "Pulse Buds Pro" to my wishlist
    Then my wishlist has 1 product
