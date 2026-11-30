# language: en
@hu17 @limits
Feature: Transfer limit consultation
  As an authenticated customer
  I want to consult the transfer limits that apply to me
  So that I can know the maximum amounts I may transfer

  @critical @e2e
  Scenario: Consult the limits applicable to a customer without custom limits
    Given I am a signed-in customer without custom transfer limits
    When I request my applicable transfer limits
    Then I should see the active global transfer limits
