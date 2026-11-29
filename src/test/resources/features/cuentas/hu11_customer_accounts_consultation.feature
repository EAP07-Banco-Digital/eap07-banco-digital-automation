# language: en
@hu11 @accounts
Feature: Customer accounts consultation
  As an authenticated customer
  I want to see my bank accounts
  So that I know the type and status of each of them

  @critical @e2e
  Scenario: View only my own active accounts
    Given I am a signed-in customer with an active savings account and an active checking account
    And another customer also has an active account in the bank
    When I request to view my accounts
    Then I should see exactly my savings and checking accounts as active
    And I should not see accounts that belong to other customers
