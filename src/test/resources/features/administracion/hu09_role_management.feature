# language: en
@hu09 @administration
Feature: Role administration
  As an administrator
  I want to change the role assigned to another user
  So that only authorized users can perform administrative operations

  @critical @e2e
  Scenario: An administrator changes the role of another user
    Given an administrator is signed in
    And a disposable customer has been registered
    When the administrator changes the customer's role to "ADMIN"
    Then the role change should be confirmed for that customer
    And the customer should be identified with the new role when signing in again

  @critical @e2e
  Scenario: A customer tries to change the role of another user
    Given a signed-in customer without administration permissions
    And another disposable customer has been registered
    When the customer tries to change the other customer's role to "ADMIN"
    Then the role change should be rejected with a forbidden error
    And the target customer should still be identified as a customer when signing in
