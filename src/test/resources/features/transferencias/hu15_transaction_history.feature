
# language: en
@hu15 @transactions
Feature: Transaction history

  As an authenticated customer
  I want to consult my account transaction history
  So that I can review my banking activity

  @critical @e2e
  Scenario: Consult account transaction history without filters
    Given I am a signed-in customer with an account containing transactions
    When I consult my account transaction history without filters
    Then the transaction history should be returned successfully
    And the history should contain the previously generated transactions
