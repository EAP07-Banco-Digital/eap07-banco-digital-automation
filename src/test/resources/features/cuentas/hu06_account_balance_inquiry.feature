# language: en
@hu06 @accounts
Feature: Account balance inquiry
  As an authenticated customer
  I want to check the balance of my own active account
  So that I know how much money I have available

  @critical @e2e
  Scenario: Check the balance of my own active account
    Given I am a signed-in customer with an active account holding a known balance
    When I request the balance of my account
    Then I should see the available balance of my account
    And the balance should correspond to my own active account
