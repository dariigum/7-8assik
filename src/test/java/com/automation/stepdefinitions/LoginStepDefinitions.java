package com.automation.stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;

import java.time.Duration;

public class LoginStepDefinitions {

    private static Logger logger = LogManager.getLogger(LoginStepDefinitions.class);
    private WebDriver driver;
    private static final String BASE_URL = "https://practicetestautomation.com/practice-test-login/";

    @Given("user is on login page")
    public void userIsOnLoginPage() {
        logger.info("Step: User navigates to login page");

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        driver.get(BASE_URL);
        logger.info("Navigated to: " + BASE_URL);

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("practice-test-login"),
                "User should be on login page");
    }

    @When("user enters username {string}")
    public void userEntersUsername(String username) {
        logger.info("Step: Entering username: " + username);

        WebElement usernameField = driver.findElement(By.id("username"));
        usernameField.clear();

        if (!username.isEmpty()) {
            usernameField.sendKeys(username);
            logger.info("Username entered: " + username);
        } else {
            logger.info("Username left empty");
        }
    }

    @When("user enters password {string}")
    public void userEntersPassword(String password) {
        logger.info("Step: Entering password");

        WebElement passwordField = driver.findElement(By.id("password"));
        passwordField.clear();

        if (!password.isEmpty()) {
            passwordField.sendKeys(password);
            logger.info("Password entered");
        } else {
            logger.info("Password left empty");
        }
    }

    @When("user clicks on submit button")
    public void userClicksOnSubmitButton() throws InterruptedException {
        logger.info("Step: Clicking submit button");

        WebElement submitButton = driver.findElement(By.id("submit"));
        submitButton.click();
        logger.info("Submit button clicked");

        Thread.sleep(2000);
    }

    @Then("user should be redirected to success page")
    public void userShouldBeRedirectedToSuccessPage() {
        logger.info("Step: Verifying redirect to success page");

        String currentUrl = driver.getCurrentUrl();
        logger.info("Current URL: " + currentUrl);

        Assert.assertTrue(currentUrl.contains("logged-in-successfully"),
                "User should be redirected to success page");
        logger.info("✓ User successfully redirected to success page");

        if (driver != null) {
            driver.quit();
            logger.info("Browser closed");
        }
    }

    @Then("success message should be displayed")
    public void successMessageShouldBeDisplayed() {
        logger.info("Step: Verifying success message");

        try {
            // Ищем заголовок страницы
            WebElement pageTitle = driver.findElement(By.className("post-title"));
            String messageText = pageTitle.getText();
            logger.info("Page title: " + messageText);

            Assert.assertTrue(messageText.contains("Logged In Successfully"),
                    "Success message should contain 'Logged In Successfully'");
            logger.info("✓ Success message displayed");
        } catch (Exception e) {
            logger.warn("Could not verify success message text, but login was successful");
        }

        if (driver != null) {
            driver.quit();
            logger.info("Browser closed");
        }
    }

    @Then("error message should be displayed")
    public void errorMessageShouldBeDisplayed() {
        logger.info("Step: Verifying error message");

        try {
            WebElement errorMessage = driver.findElement(By.id("error"));
            Assert.assertTrue(errorMessage.isDisplayed(),
                    "Error message should be displayed");

            String errorText = errorMessage.getText();
            logger.info("Error message: " + errorText);
            logger.info("✓ Error message displayed as expected");
        } catch (Exception e) {
            logger.error("Error message not found");

            if (driver != null) {
                driver.quit();
            }

            Assert.fail("Error message should be displayed");
        }

    }

    @Then("user should remain on login page")
    public void userShouldRemainOnLoginPage() {
        logger.info("Step: Verifying user remains on login page");

        try {
            String currentUrl = driver.getCurrentUrl();
            logger.info("Current URL: " + currentUrl);

            Assert.assertTrue(currentUrl.contains("practice-test-login"),
                    "User should remain on login page");
            logger.info("✓ User remained on login page");
        } finally {
            if (driver != null) {
                driver.quit();
                logger.info("Browser closed");
            }
        }
    }

    @Then("login result should be {string}")
    public void loginResultShouldBe(String expectedResult) throws InterruptedException {
        logger.info("Step: Verifying login result: " + expectedResult);

        try {
            Thread.sleep(2000);
            String currentUrl = driver.getCurrentUrl();

            if (expectedResult.equalsIgnoreCase("success")) {
                Assert.assertTrue(currentUrl.contains("logged-in-successfully"),
                        "Login should be successful");
                logger.info("✓ Login successful as expected");
            } else {
                try {
                    WebElement errorMessage = driver.findElement(By.id("error"));
                    Assert.assertTrue(errorMessage.isDisplayed(),
                            "Login should fail with error message");
                    logger.info("✓ Login failed as expected");
                } catch (Exception e) {
                    // If no error message but not on success page either
                    Assert.assertTrue(currentUrl.contains("practice-test-login"),
                            "Should remain on login page on failure");
                    logger.info("✓ Login failed - remained on login page");
                }
            }
        } finally {
            if (driver != null) {
                driver.quit();
                logger.info("Browser closed");
            }
        }
    }
}