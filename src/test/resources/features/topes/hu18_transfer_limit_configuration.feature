# language: en
@hu18 @limits @serial
Feature: Global transfer limit configuration
  As an administrator
  I want to configure the global transfer limits
  So that the same limits apply to every customer of the bank

  @critical @e2e
  Scenario: An administrator updates the global transfer limits
    Given an administrator is signed in with a backup of the current global limits
    When the administrator configures new valid global transfer limits
    Then the new global limits should be active for customers
