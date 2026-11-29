# language: en
@hu14 @accounts
Feature: Account credits and debits
  As an authenticated customer
  I want to deposit money into and withdraw money from my own active account
  So that my balance reflects every credit and debit I make

  @critical @e2e
  Scenario: Deposit money into my own active account
    Given I am a signed-in customer with an active account and a known current balance
    When I deposit a valid amount into my account
    Then the deposit should be registered successfully
    And my account balance should increase by exactly the deposited amount

  @critical @e2e
  Scenario: Withdraw money from my own active account with sufficient funds
    Given I am a signed-in customer with an active account that has sufficient funds
    When I withdraw a valid amount from my account
    Then the withdrawal should be registered successfully
    And my account balance should decrease by exactly the withdrawn amount
