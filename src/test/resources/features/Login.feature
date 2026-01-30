Feature: Login Functionality
  As a user
  I want to login to the application
  So that I can access my account

  Background:
    Given user is on login page

  @smoke @positive
  Scenario: Successful login with valid credentials
    When user enters username "student"
    And user enters password "Password123"
    And user clicks on submit button
    Then user should be redirected to success page
    And success message should be displayed

  @regression @negative
  Scenario: Login fails with invalid username
    When user enters username "invaliduser"
    And user enters password "Password123"
    And user clicks on submit button
    Then error message should be displayed
    And user should remain on login page

  @regression @negative
  Scenario: Login fails with invalid password
    When user enters username "student"
    And user enters password "WrongPassword"
    And user clicks on submit button
    Then error message should be displayed
    And user should remain on login page

  @regression @negative
  Scenario: Login fails with empty username
    When user enters username ""
    And user enters password "Password123"
    And user clicks on submit button
    Then error message should be displayed

  @regression @negative
  Scenario: Login fails with empty password
    When user enters username "student"
    And user enters password ""
    And user clicks on submit button
    Then error message should be displayed

  @dataDriven
  Scenario Outline: Login with multiple credentials
    When user enters username "<username>"
    And user enters password "<password>"
    And user clicks on submit button
    Then login result should be "<result>"

    Examples:
      | username    | password     | result  |
      | student     | Password123  | success |
      | wronguser   | Password123  | fail    |
      | student     | WrongPass    | fail    |
      |             | Password123  | fail    |
      | student     |              | fail    |