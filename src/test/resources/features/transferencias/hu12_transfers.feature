
# language: en
@hu12 @transfers
Feature: Bank transfers

  As an authenticated customer
  I want to transfer money between bank accounts
  So that I can send money securely

  @critical @e2e
  Scenario: Successfully transfer money between accounts
    Given I have two customers with active bank accounts
    And the source account has sufficient funds
    When I transfer a valid amount to the destination account
    Then the transfer should be registered successfully
    And both account balances should be updated correctly

  @critical @e2e
  Scenario: Reject a transfer with insufficient funds
    Given I am a signed-in customer with an account balance lower than the transfer amount
    When I attempt to transfer more money than my available balance
    Then the transfer should be rejected
    And the account balances should remain unchanged

  @critical @e2e
  Scenario: Reject a transfer from another customer's account
    Given I am a signed-in customer and another customer owns a funded account
    When I attempt to transfer money using the other customer's source account
    Then the transfer should be rejected due to insufficient authorization
    And no transfer should be registered
