package com.automation.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class APITests {

    private static Logger logger = LogManager.getLogger(APITests.class);
    private static String baseURI = "https://jsonplaceholder.typicode.com";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = baseURI;
        logger.info("Base URI set to: " + baseURI);
        logger.info("========== API Testing Started ==========");
    }

    //  GET Requests

    @Test(priority = 1, description = "Get all posts - Verify status code 200")
    public void testGetAllPosts() {
        logger.info("Test: Get all posts");

        Response response = given()
                .header("Content-Type", "application/json")
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .contentType("application/json")
                .body("size()", greaterThan(0))
                .extract().response();

        logger.info("Status Code: " + response.getStatusCode());
        logger.info("Response Time: " + response.getTime() + "ms");
        logger.info("Total Posts: " + response.jsonPath().getList("$").size());

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        logger.info("✓ Test Passed: Get all posts");
    }

    @Test(priority = 2, description = "Get single post by ID")
    public void testGetPostById() {
        logger.info("Test: Get post by ID");

        int postId = 1;

        Response response = given()
                .pathParam("id", postId)
                .when()
                .get("/posts/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo(postId))
                .body("userId", notNullValue())
                .body("title", notNullValue())
                .body("body", notNullValue())
                .extract().response();

        logger.info("Post ID: " + response.jsonPath().getInt("id"));
        logger.info("User ID: " + response.jsonPath().getInt("userId"));
        logger.info("Title: " + response.jsonPath().getString("title"));

        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("✓ Test Passed: Get post by ID");
    }

    @Test(priority = 3, description = "Get posts by user ID")
    public void testGetPostsByUserId() {
        logger.info("Test: Get posts by user ID");

        int userId = 1;

        Response response = given()
                .queryParam("userId", userId)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("userId", everyItem(equalTo(userId)))
                .extract().response();

        int postCount = response.jsonPath().getList("$").size();
        logger.info("Posts found for user " + userId + ": " + postCount);

        Assert.assertTrue(postCount > 0, "User should have at least one post");
        logger.info("✓ Test Passed: Get posts by user ID");
    }

    //  POST Requests

    @Test(priority = 4, description = "Create new post")
    public void testCreatePost() {
        logger.info("Test: Create new post");

        JSONObject requestBody = new JSONObject();
        requestBody.put("title", "Test Post Title");
        requestBody.put("body", "This is a test post body");
        requestBody.put("userId", 1);

        Response response = given()
                .header("Content-Type", "application/json")
                .body(requestBody.toString())
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .body("title", equalTo("Test Post Title"))
                .body("body", equalTo("This is a test post body"))
                .body("userId", equalTo(1))
                .body("id", notNullValue())
                .extract().response();

        int newPostId = response.jsonPath().getInt("id");
        logger.info("New post created with ID: " + newPostId);
        logger.info("Response: " + response.asString());

        Assert.assertEquals(response.getStatusCode(), 201, "Status should be 201 Created");
        logger.info("✓ Test Passed: Create new post");
    }

    //  PUT Requests

    @Test(priority = 5, description = "Update existing post")
    public void testUpdatePost() {
        logger.info("Test: Update existing post");

        int postId = 1;

        JSONObject requestBody = new JSONObject();
        requestBody.put("id", postId);
        requestBody.put("title", "Updated Post Title");
        requestBody.put("body", "Updated post body content");
        requestBody.put("userId", 1);

        Response response = given()
                .header("Content-Type", "application/json")
                .pathParam("id", postId)
                .body(requestBody.toString())
                .when()
                .put("/posts/{id}")
                .then()
                .statusCode(200)
                .body("title", equalTo("Updated Post Title"))
                .body("body", equalTo("Updated post body content"))
                .extract().response();

        logger.info("Post updated: " + response.jsonPath().getString("title"));

        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("✓ Test Passed: Update existing post");
    }

    //  PATCH Requests

    @Test(priority = 6, description = "Partially update post")
    public void testPatchPost() {
        logger.info("Test: Partially update post");

        int postId = 1;

        JSONObject requestBody = new JSONObject();
        requestBody.put("title", "Patched Title Only");

        Response response = given()
                .header("Content-Type", "application/json")
                .pathParam("id", postId)
                .body(requestBody.toString())
                .when()
                .patch("/posts/{id}")
                .then()
                .statusCode(200)
                .body("title", equalTo("Patched Title Only"))
                .extract().response();

        logger.info("Post patched: " + response.jsonPath().getString("title"));

        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("✓ Test Passed: Partially update post");
    }

    //  DELETE Requests

    @Test(priority = 7, description = "Delete post")
    public void testDeletePost() {
        logger.info("Test: Delete post");

        int postId = 1;

        Response response = given()
                .pathParam("id", postId)
                .when()
                .delete("/posts/{id}")
                .then()
                .statusCode(200)
                .extract().response();

        logger.info("Post deleted with ID: " + postId);
        logger.info("Response: " + response.asString());

        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("✓ Test Passed: Delete post");
    }

    //  Validation Tests

    @Test(priority = 8, description = "Validate response headers")
    public void testResponseHeaders() {
        logger.info("Test: Validate response headers");

        Response response = given()
                .when()
                .get("/posts/1")
                .then()
                .statusCode(200)
                .header("Content-Type", containsString("application/json"))
                .extract().response();

        logger.info("Content-Type: " + response.getHeader("Content-Type"));

        Assert.assertTrue(response.getHeader("Content-Type").contains("application/json"));
        logger.info("✓ Test Passed: Validate response headers");
    }

    @Test(priority = 9, description = "Validate response time")
    public void testResponseTime() {
        logger.info("Test: Validate response time");

        Response response = given()
                .when()
                .get("/posts")
                .then()
                .time(lessThan(3000L))
                .extract().response();

        long responseTime = response.getTime();
        logger.info("Response time: " + responseTime + "ms");

        Assert.assertTrue(responseTime < 3000, "Response time should be less than 3000ms");
        logger.info("✓ Test Passed: Validate response time");
    }

    @Test(priority = 10, description = "Test invalid endpoint - 404")
    public void testInvalidEndpoint() {
        logger.info("Test: Invalid endpoint should return 404");

        Response response = given()
                .when()
                .get("/invalid-endpoint")
                .then()
                .statusCode(404)
                .extract().response();

        logger.info("Status Code for invalid endpoint: " + response.getStatusCode());

        Assert.assertEquals(response.getStatusCode(), 404);
        logger.info("✓ Test Passed: Invalid endpoint returns 404");
    }

    //  JSON Schema Validation

    @Test(priority = 11, description = "Validate JSON structure")
    public void testJsonStructure() {
        logger.info("Test: Validate JSON structure");

        given()
                .when()
                .get("/posts/1")
                .then()
                .statusCode(200)
                .body("$", hasKey("userId"))
                .body("$", hasKey("id"))
                .body("$", hasKey("title"))
                .body("$", hasKey("body"))
                .body("userId", isA(Integer.class))
                .body("id", isA(Integer.class))
                .body("title", isA(String.class))
                .body("body", isA(String.class));

        logger.info("✓ Test Passed: JSON structure is valid");
    }

    //   Comments API Tests

    @Test(priority = 12, description = "Get comments for a post")
    public void testGetCommentsByPostId() {
        logger.info("Test: Get comments for a post");

        int postId = 1;

        Response response = given()
                .pathParam("id", postId)
                .when()
                .get("/posts/{id}/comments")
                .then()
                .statusCode(200)
                .body("postId", everyItem(equalTo(postId)))
                .extract().response();

        int commentCount = response.jsonPath().getList("$").size();
        logger.info("Comments found for post " + postId + ": " + commentCount);

        Assert.assertTrue(commentCount > 0);
        logger.info("✓ Test Passed: Get comments for a post");
    }
}