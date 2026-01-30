package com.automation.stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.Assert;

public class APIStepDefinitions {

    private static Logger logger = LogManager.getLogger(APIStepDefinitions.class);
    private RequestSpecification request;
    private Response response;
    private JSONObject requestBody;

    @Given("API base URI is set to {string}")
    public void apiBaseUriIsSetTo(String baseUri) {
        logger.info("Setting base URI to: " + baseUri);
        RestAssured.baseURI = baseUri;
        request = RestAssured.given();
        request.header("Content-Type", "application/json");
    }

    @When("I send GET request to {string}")
    public void iSendGetRequestTo(String endpoint) {
        logger.info("Sending GET request to: " + endpoint);
        response = request.when().get(endpoint);
        logger.info("Response received. Status code: " + response.getStatusCode());
        logger.info("Response time: " + response.getTime() + "ms");
    }

    @When("I send POST request to {string}")
    public void iSendPostRequestTo(String endpoint) {
        logger.info("Sending POST request to: " + endpoint);

        if (requestBody != null) {
            response = request.body(requestBody.toString()).when().post(endpoint);
        } else {
            response = request.when().post(endpoint);
        }

        logger.info("Response received. Status code: " + response.getStatusCode());
        logger.info("Response: " + response.asString());
    }

    @When("I send PUT request to {string}")
    public void iSendPutRequestTo(String endpoint) {
        logger.info("Sending PUT request to: " + endpoint);

        if (requestBody != null) {
            response = request.body(requestBody.toString()).when().put(endpoint);
        } else {
            response = request.when().put(endpoint);
        }

        logger.info("Response received. Status code: " + response.getStatusCode());
    }

    @When("I send DELETE request to {string}")
    public void iSendDeleteRequestTo(String endpoint) {
        logger.info("Sending DELETE request to: " + endpoint);
        response = request.when().delete(endpoint);
        logger.info("Response received. Status code: " + response.getStatusCode());
    }

    @Then("response status code should be {int}")
    public void responseStatusCodeShouldBe(int expectedStatusCode) {
        logger.info("Verifying status code. Expected: " + expectedStatusCode +
                ", Actual: " + response.getStatusCode());

        Assert.assertEquals(response.getStatusCode(), expectedStatusCode,
                "Status code should be " + expectedStatusCode);
        logger.info("✓ Status code verified: " + expectedStatusCode);
    }

    @And("response should contain list of posts")
    public void responseShouldContainListOfPosts() {
        logger.info("Verifying response contains list of posts");

        int postCount = response.jsonPath().getList("$").size();
        logger.info("Posts found: " + postCount);

        Assert.assertTrue(postCount > 0, "Response should contain at least one post");
        logger.info("✓ Response contains " + postCount + " posts");
    }

    @And("response time should be less than {int} milliseconds")
    public void responseTimeShouldBeLessThanMilliseconds(int maxTime) {
        long responseTime = response.getTime();
        logger.info("Response time: " + responseTime + "ms, Max allowed: " + maxTime + "ms");

        Assert.assertTrue(responseTime < maxTime,
                "Response time should be less than " + maxTime + "ms");
        logger.info("✓ Response time is acceptable");
    }

    @And("response should have field {string}")
    public void responseShouldHaveField(String fieldName) {
        logger.info("Verifying field exists: " + fieldName);

        Object fieldValue = response.jsonPath().get(fieldName);
        Assert.assertNotNull(fieldValue, "Field '" + fieldName + "' should exist");

        logger.info("✓ Field '" + fieldName + "' exists with value: " + fieldValue);
    }

    @And("response should have field {string} with value {int}")
    public void responseShouldHaveFieldWithValue(String fieldName, int expectedValue) {
        logger.info("Verifying field: " + fieldName + " = " + expectedValue);

        int actualValue = response.jsonPath().getInt(fieldName);
        Assert.assertEquals(actualValue, expectedValue,
                "Field '" + fieldName + "' should have value " + expectedValue);

        logger.info("✓ Field verified: " + fieldName + " = " + actualValue);
    }

    @And("response should have field {string} with value {string}")
    public void responseShouldHaveFieldWithStringValue(String fieldName, String expectedValue) {
        logger.info("Verifying field: " + fieldName + " = " + expectedValue);

        String actualValue = response.jsonPath().getString(fieldName);
        Assert.assertEquals(actualValue, expectedValue,
                "Field '" + fieldName + "' should have value '" + expectedValue + "'");

        logger.info("✓ Field verified: " + fieldName + " = " + actualValue);
    }

    @Given("I have post data with title {string} and body {string}")
    public void iHavePostDataWithTitleAndBody(String title, String body) {
        logger.info("Creating post data with title: " + title);

        requestBody = new JSONObject();
        requestBody.put("title", title);
        requestBody.put("body", body);
        requestBody.put("userId", 1);

        logger.info("Request body created: " + requestBody.toString());
    }

    @Given("I have updated post data with title {string}")
    public void iHaveUpdatedPostDataWithTitle(String title) {
        logger.info("Creating updated post data with title: " + title);

        requestBody = new JSONObject();
        requestBody.put("id", 1);
        requestBody.put("title", title);
        requestBody.put("body", "Updated body content");
        requestBody.put("userId", 1);

        logger.info("Request body created: " + requestBody.toString());
    }
}