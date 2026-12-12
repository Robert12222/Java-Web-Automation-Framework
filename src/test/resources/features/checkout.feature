@regression @checkout
Feature: Checkout validation

  As a SauceDemo customer
  I want my checkout information to be validated
  So that I can complete my purchase correctly

  Background:
    Given the user is on the login page
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the products page should be displayed
    When the user adds "Sauce Labs Backpack" to the cart
    And the user opens the shopping cart
    And the user proceeds to checkout

  Scenario Outline: Checkout with missing customer information
    When the user enters first name "<firstName>", last name "<lastName>" and postal code "<postalCode>"
    And the user continues checkout
    Then the checkout error should contain "<error>"

    Examples:
      | firstName | lastName | postalCode | error                   |
      |           | Tester   | WD17       | First Name is required  |
      | Robert    |          | WD17       | Last Name is required   |
      | Robert    | Tester   |            | Postal Code is required |

  Scenario: Cancel checkout
    When the user cancels checkout
    Then the shopping cart page should be displayed
    And the shopping cart should contain "Sauce Labs Backpack"