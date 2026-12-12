@regression @e2e @purchase
Feature: End-to-end customer purchase

  As a SauceDemo customer
  I want to purchase products successfully
  So that I can receive confirmation of my order

  Background:
    Given the user is on the login page
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the products page should be displayed

  @smoke
  Scenario: Complete a single product purchase
    When the user adds "Sauce Labs Backpack" to the cart
    Then the cart should contain 1 item
    When the user opens the shopping cart
    Then the shopping cart should contain "Sauce Labs Backpack"
    When the user proceeds to checkout
    And the user enters first name "Robert", last name "Tester" and postal code "WD17"
    And the user continues checkout
    Then the order overview should be displayed
    And the order should contain the following products:
      | Sauce Labs Backpack |
    And the order totals should be correct
    When the user completes the purchase
    Then the order confirmation should be displayed
    When the user returns to the products page
    Then the products page should be displayed
    And the cart should be empty

  Scenario: Complete a multiple product purchase
    When the user adds the following products to the cart:
      | Sauce Labs Backpack    |
      | Sauce Labs Bike Light  |
      | Sauce Labs Bolt T-Shirt |
    Then the cart should contain 3 items
    When the user opens the shopping cart
    And the user proceeds to checkout
    And the user enters first name "Robert", last name "Tester" and postal code "WD17"
    And the user continues checkout
    Then the order overview should be displayed
    And the order should contain the following products:
      | Sauce Labs Backpack    |
      | Sauce Labs Bike Light  |
      | Sauce Labs Bolt T-Shirt |
    And the order totals should be correct
    When the user completes the purchase
    Then the order confirmation should be displayed
    When the user returns to the products page
    Then the products page should be displayed
    And the cart should be empty