
package demo;

import java.time.LocalDate;

import demo.wrappers.Wrappers;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

public class TestCases {

    ChromeDriver driver;

    String formUrl =
            "https://docs.google.com/forms/d/e/1FAIpQLSep9LTMntH5YqIXa5nkiPKSs283kdwitBBhXWyZdAS-e4CxBQ/viewform";

    // Open the Chrome browser before the test.
    @BeforeTest
    public void startBrowser() {

        try {
            Wrappers.resetAssessmentLog();

            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            options.addArguments("--remote-allow-origins=*");

            driver = new ChromeDriver(options);

            System.out.println("Browser opened");

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to open browser", e
            );
        }
    }

    // Main test case for automating the Google Form.
    @Test
    public void testCase01() {

        try {
            // Open the Google Form.
            driver.get(formUrl);

            Wrappers.logAssessment(
                    "Navigate to google forms",
                    "Google Form opened"
            );

            // Enter the learner name.
            WebElement nameQuestion =
                    Wrappers.getQuestion(driver, "Name");

            Wrappers.enterText(
                    driver,
                    nameQuestion,
                    "Crio Learner"
            );

            Wrappers.logAssessment(
                    "TypeElement Crio Learner",
                    "Name entered"
            );

            // Enter the automation practice reason.
            WebElement practiceQuestion =
                    Wrappers.getQuestion(
                            driver,
                            "Why are you practicing Automation?"
                    );

            String motivation =
                    "I want to be the best QA Engineer! "
                    + Wrappers.getEpochTime();

            Wrappers.enterText(
                    driver,
                    practiceQuestion,
                    motivation
            );

            Wrappers.logAssessment(
                    "TypeElement I want to be the best QA Engineer",
                    "Motivation entered"
            );

            // Select the automation testing experience.
            WebElement experienceQuestion =
                    Wrappers.getQuestion(
                            driver,
                            "How much experience do you have in Automation Testing?"
                    );

            Wrappers.selectRadioButton(
                    driver,
                    experienceQuestion,
                    "0 - 2"
            );

            Wrappers.logAssessment(
                    "ClickElement experience option",
                    "Experience selected"
            );

            // Select the technologies learned in Crio.
            WebElement skillsQuestion =
                    Wrappers.getQuestion(
                            driver,
                            "Which of the following have you learned"
                    );

            Wrappers.selectCheckbox(
                    driver, skillsQuestion, "Java");

            Wrappers.selectCheckbox(
                    driver, skillsQuestion, "Selenium");

            Wrappers.selectCheckbox(
                    driver, skillsQuestion, "TestNG");

            Wrappers.logAssessment(
                    "ClickElement skills options",
                    "Skills selected"
            );

            // Select the address preference.
            WebElement addressQuestion =
                    Wrappers.getQuestion(
                            driver,
                            "How should you be addressed?"
                    );

            Wrappers.selectDropdown(
                    driver,
                    addressQuestion,
                    "Rather not say"
            );

            Wrappers.logAssessment(
                    "ClickElement address option",
                    "Address option selected"
            );

            // Enter the date from seven days ago.
            WebElement dateQuestion =
                    Wrappers.getQuestion(
                            driver,
                            "What was the date 7 days ago?"
                    );

            LocalDate sevenDaysAgo =
                    LocalDate.now().minusDays(7);

            Wrappers.enterDate(
                    driver,
                    dateQuestion,
                    sevenDaysAgo
            );

            // Enter the requested time.
            WebElement timeQuestion =
                    Wrappers.getQuestion(
                            driver,
                            "What is the time right now?"
                    );

            Wrappers.enterTime(
                    driver,
                    timeQuestion,
                    "07",
                    "30"
            );

            Wrappers.logAssessment(
                    "TypeElement 07:30",
                    "Time entered"
            );

            // Submit the Google Form.
            Wrappers.submitForm(driver);

            // Verify that the form submission succeeded.
            Assert.assertTrue(
                    Wrappers.isSubmitted(driver),
                    "Google Form submission failed"
            );

            Wrappers.logAssessment(
                    "GetElementText submission confirmation",
                    "Thanks for your response"
            );

            // Flush the previous response record for the assessment parser.
            Wrappers.logAssessment(
                    "AssessmentComplete",
                    "AssessmentComplete"
            );

            System.out.println("TEST CASE PASSED");

        } catch (Exception e) {
            System.out.println(
                    "TEST CASE FAILED: " + e.getMessage()
            );

            Assert.fail(
                    "TEST CASE FAILED: " + e.getMessage(),
                    e
            );
        }
    }

    // Close the browser after the test.
    @AfterTest
    public void endTest() {

        if (driver != null) {
            driver.quit();
            System.out.println("Browser closed");
        }
    }
}
