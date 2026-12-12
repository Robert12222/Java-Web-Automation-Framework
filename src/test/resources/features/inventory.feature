@regression @inventory
Feature: Product inventory

  As a SauceDemo customer
  I want to browse and sort products
  So that I can find products to purchase

  Background:
    Given the user is on the login page
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the products page should be displayed

  @smoke
  Scenario: View available products
    Then 6 products should be displayed

  Scenario: Sort products by name in ascending order
    When the user sorts products by "Name (A to Z)"
    Then product names should be in ascending order

  Scenario: Sort products by price in ascending order
    When the user sorts products by "Price (low to high)"
    Then product prices should be in ascending order