@regression @cart
Feature: Shopping cart management

  As a SauceDemo customer
  I want to manage products in my shopping cart
  So that I can purchase my selected items

  Background:
    Given the user is on the login page
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the products page should be displayed

  @smoke
  Scenario: Add a single product to the cart
    When the user adds "Sauce Labs Backpack" to the cart
    Then the cart should contain 1 item

  Scenario: Add multiple products to the cart
    When the user adds the following products to the cart:
      | Sauce Labs Backpack     |
      | Sauce Labs Bike Light   |
      | Sauce Labs Bolt T-Shirt  |
    Then the cart should contain 3 items

  Scenario: Remove a product from the cart
    When the user adds "Sauce Labs Backpack" to the cart
    And the user removes "Sauce Labs Backpack" from the cart
    Then the cart should be empty

  Scenario: Remove one of multiple products
    When the user adds the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the user removes "Sauce Labs Backpack" from the cart
    Then the cart should contain 1 item