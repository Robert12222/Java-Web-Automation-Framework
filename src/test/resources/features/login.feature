@regression @login
Feature: User authentication

  As a SauceDemo customer
  I want to log in to my account
  So that I can browse and purchase products

  Background:
    Given the user is on the login page

  @smoke
  Scenario: Successful login with valid credentials
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the products page should be displayed

  Scenario: Login with a locked out account
    When the user logs in with username "locked_out_user" and password "secret_sauce"
    Then the login error should contain "Sorry, this user has been locked out"

  Scenario Outline: Login with invalid credentials
    When the user logs in with username "<username>" and password "<password>"
    Then the login error should contain "<error>"

    Examples:
      | username      | password     | error                               |
      | invalid_user  | secret_sauce | Username and password do not match  |
      | standard_user |              | Password is required                |
      |               | secret_sauce | Username is required                |