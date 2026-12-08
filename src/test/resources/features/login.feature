@login
Feature: Login
  As a shop customer
  I want to log in with my email and password
  So that I can see my cart and orders

  Background:
    Given I am on the login page

  @smoke
  Scenario: A registered customer can log in
    When I log in as the "customer" user
    Then I see the products page
    And the header greets me with "Hi, Asha"

  Scenario Outline: Wrong details show an error (<case>)
    When I log in with email "<email>" and password "<password>"
    Then I see an error containing "<message>"

    Examples:
      | case           | email                    | password     | message   |
      | locked account | locked@qamadeeasy.shop   | Locked@123   | locked    |
      | wrong password | customer@qamadeeasy.shop | Wrong@1234   | incorrect |
      | unknown email  | nobody@qamadeeasy.shop   | Customer@123 | incorrect |
