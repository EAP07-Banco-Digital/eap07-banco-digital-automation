# language: en
@hu05 @accounts
Feature: Bank account opening
  As an authenticated customer
  I want to open a bank account of an allowed type
  So that I can manage my money in the digital bank

  @critical @e2e
  Scenario: Open a savings account as an authenticated customer
    Given I am a signed-in customer without a savings account
    When I request to open a savings account
    Then my savings account should be opened as active with a zero balance
    And the new savings account should appear among my accounts

  @critical
  Scenario: Reject opening a second active savings account
    Given I am a signed-in customer who already has an active savings account
    When I request to open another savings account
    Then my account opening request should be rejected as a duplicate
    And I should see the duplicate account message "El cliente ya posee una cuenta activa del tipo AHORROS"
    And I should still have only my original active savings account
