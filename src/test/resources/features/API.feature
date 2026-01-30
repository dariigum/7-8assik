Feature: API Testing with REST Assured
  As a QA engineer
  I want to test REST API endpoints
  So that I can verify API functionality

  Background:
    Given API base URI is set to "https://jsonplaceholder.typicode.com"

  @api @smoke
  Scenario: Get all posts
    When I send GET request to "/posts"
    Then response status code should be 200
    And response should contain list of posts
    And response time should be less than 3000 milliseconds

  @api @smoke
  Scenario: Get single post by ID
    When I send GET request to "/posts/1"
    Then response status code should be 200
    And response should have field "id" with value 1
    And response should have field "userId"
    And response should have field "title"
    And response should have field "body"

  @api @regression
  Scenario: Create new post
    Given I have post data with title "Test Post" and body "Test Body"
    When I send POST request to "/posts"
    Then response status code should be 201
    And response should have field "title" with value "Test Post"
    And response should have field "id"

  @api @regression
  Scenario: Update existing post
    Given I have updated post data with title "Updated Title"
    When I send PUT request to "/posts/1"
    Then response status code should be 200
    And response should have field "title" with value "Updated Title"

  @api @regression
  Scenario: Delete post
    When I send DELETE request to "/posts/1"
    Then response status code should be 200

  @api @negative
  Scenario: Get non-existent post returns 404
    When I send GET request to "/posts/99999"
    Then response status code should be 404

  @api @datadriven
  Scenario Outline: Get posts by different IDs
    When I send GET request to "/posts/<postId>"
    Then response status code should be 200
    And response should have field "id" with value <postId>

    Examples:
      | postId |
      | 1      |
      | 5      |
      | 10     |