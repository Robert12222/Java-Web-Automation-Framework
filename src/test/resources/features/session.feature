@regression @session
Feature: User session management

  As a SauceDemo customer
  I want my session to be managed securely
  So that protected pages cannot be accessed without authentication

  @smoke
  Scenario: Successfully log out
    Given the user is on the login page
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the products page should be displayed
    When the user logs out
    Then the user should be logged out

  Scenario: Prevent unauthenticated access to inventory
    Given the user is on the login page
    When the user attempts to access "inventory.html" directly
    Then the user should be logged out
    And the login error should contain "You can only access"