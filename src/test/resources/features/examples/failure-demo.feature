# Fails on purpose, to show a failure screenshot in the report and the rerun file.
# The runner skips @demo. Run it with: -Dcucumber.filter.tags=@demo
@demo
Feature: Failure demo

  Scenario: The greeting has the wrong name on purpose
    Given I am on the login page
    When I log in as the "customer" user
    Then the header greets me with "Hi, Ravi"
