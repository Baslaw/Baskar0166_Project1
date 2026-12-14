
package demo.wrappers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Wrappers {

    private static final String LOG_FILE = "build/chromedriver.log";

    // Create an explicit wait for Selenium elements.
    // Wait for elements instead of using fixed delays.
    // This keeps the automation stable when the page loads slowly.
    private static WebDriverWait getWait(ChromeDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // Clear the previous assessment log before a new test run.
    public static void resetAssessmentLog() {
        try {
            Path logPath = Paths.get(LOG_FILE);
            Files.createDirectories(logPath.getParent());
            Files.write(
                    logPath,
                    new byte[0],
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException e) {
            throw new RuntimeException("Unable to create assessment log", e);
        }
    }

    // Write command and response records in the format expected by Crio.
    public static void logAssessment(String command, String response) {
        String commandLine = "[INFO] COMMAND " + command;
        String endLine = "[INFO] END";
        String responseLine = "[INFO] RESPONSE " + response;

        System.out.println(commandLine);
        System.out.println(endLine);
        System.out.println(responseLine);

        String logEntry = commandLine + System.lineSeparator()
                + endLine + System.lineSeparator()
                + responseLine + System.lineSeparator();

        try {
            Files.write(
                    Paths.get(LOG_FILE),
                    logEntry.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new RuntimeException("Unable to write assessment log", e);
        }
    }

    public static WebElement getQuestion(
            ChromeDriver driver, String questionText) {

        WebDriverWait wait = getWait(driver);

        return wait.until(d -> {
            List<WebElement> questions =
                    d.findElements(By.xpath("//div[@role='listitem']"));

            for (WebElement question : questions) {
                if (question.isDisplayed()
                        && question.getText().contains(questionText)) {
                    return question;
                }
            }
            return null;
        });
    }

    public static void enterText(
            ChromeDriver driver,
            WebElement question,
            String value) {

        WebDriverWait wait = getWait(driver);

        WebElement field = wait.until(d -> {
            List<WebElement> fields = question.findElements(
                    By.cssSelector("input[type='text'], textarea"));

            for (WebElement element : fields) {
                if (element.isDisplayed() && element.isEnabled()) {
                    return element;
                }
            }
            return null;
        });

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", field);

        wait.until(ExpectedConditions.elementToBeClickable(field));

        field.click();
        field.clear();
        field.sendKeys(value);
    }

    public static String getEpochTime() {
        return String.valueOf(Instant.now().getEpochSecond());
    }

    private static String xpathLiteral(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        }

        if (!text.contains("\"")) {
            return "\"" + text + "\"";
        }

        String[] parts = text.split("'", -1);
        StringBuilder result = new StringBuilder("concat(");

        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                result.append(", \"'\", ");
            }
            result.append("'").append(parts[i]).append("'");
        }

        result.append(")");
        return result.toString();
    }

    public static void selectRadioButton(
            ChromeDriver driver,
            WebElement question,
            String optionText) {

        WebDriverWait wait = getWait(driver);

        List<WebElement> radios = wait.until(d -> {
            List<WebElement> elements =
                    question.findElements(By.cssSelector("[role='radio']"));

            return elements.isEmpty() ? null : elements;
        });

        WebElement selectedOption = null;

        for (WebElement radio : radios) {
            String text = radio.getText();
            String label = radio.getAttribute("aria-label");

            if ((text != null && text.trim()
                    .toLowerCase().contains(optionText.trim().toLowerCase()))
                    || (label != null && label.trim()
                    .toLowerCase().contains(optionText.trim().toLowerCase()))) {

                selectedOption = radio;
                break;
            }
        }

        if (selectedOption == null) {
            throw new RuntimeException(
                    "Radio option '" + optionText
                    + "' not found. Check the available options.");
        }

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                selectedOption);

        wait.until(ExpectedConditions.elementToBeClickable(selectedOption));
        selectedOption.click();
    }

    public static void selectCheckbox(
            ChromeDriver driver,
            WebElement question,
            String optionText) {

        WebDriverWait wait = getWait(driver);

        List<WebElement> checkboxes = wait.until(d -> {
            List<WebElement> elements =
                    question.findElements(
                            By.cssSelector("[role='checkbox']"));

            return elements.isEmpty() ? null : elements;
        });

        WebElement selectedOption = null;

        for (WebElement checkbox : checkboxes) {
            String text = checkbox.getText();
            String label = checkbox.getAttribute("aria-label");

            if ((text != null && text.trim()
                    .equalsIgnoreCase(optionText.trim()))
                    || (label != null && label.trim()
                    .equalsIgnoreCase(optionText.trim()))) {

                selectedOption = checkbox;
                break;
            }
        }

        if (selectedOption == null) {
            throw new RuntimeException(
                    "Checkbox option '" + optionText
                    + "' not found. Check the available options.");
        }

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                selectedOption);

        wait.until(ExpectedConditions.elementToBeClickable(selectedOption));

        if (!"true".equals(selectedOption.getAttribute("aria-checked"))) {
            selectedOption.click();
        }
    }

    public static void selectDropdown(
            ChromeDriver driver,
            WebElement question,
            String optionText) {

        WebDriverWait wait = getWait(driver);

        WebElement dropdown = wait.until(
                ExpectedConditions.elementToBeClickable(
                        question.findElement(
                                By.cssSelector("[role='listbox']"))));

        dropdown.click();

        String xpath = "//*[@role='option' and normalize-space(.)="
                + xpathLiteral(optionText) + "]";

        WebElement option = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath(xpath)));

        option.click();
    }

    public static void enterDate(
            ChromeDriver driver,
            WebElement question,
            LocalDate date) {

        WebDriverWait wait = getWait(driver);

        WebElement dateField = wait.until(d -> {
            List<WebElement> fields = question.findElements(
                    By.cssSelector("input[type='date']"));

            for (WebElement field : fields) {
                if (field.isDisplayed() && field.isEnabled()) {
                    return field;
                }
            }
            return null;
        });

        String dateValue = date.toString();

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});"
                + "arguments[0].value = arguments[1];"
                + "arguments[0].dispatchEvent(new Event('input',"
                + "{bubbles:true}));"
                + "arguments[0].dispatchEvent(new Event('change',"
                + "{bubbles:true}));",
                dateField, dateValue);
    }

    public static void enterTime(
            ChromeDriver driver,
            WebElement question,
            String hour,
            String minute) {

        WebDriverWait wait = getWait(driver);

        WebElement hourField = wait.until(
                ExpectedConditions.visibilityOf(
                        question.findElement(
                                By.xpath(".//input[contains(@aria-label,'Hour')]"))));

        WebElement minuteField = wait.until(
                ExpectedConditions.visibilityOf(
                        question.findElement(
                                By.xpath(".//input[contains(@aria-label,'Minute')]"))));

        hourField.clear();
        hourField.sendKeys(hour);

        minuteField.clear();
        minuteField.sendKeys(minute);
    }

    public static void submitForm(ChromeDriver driver) {

        WebDriverWait wait = getWait(driver);

        WebElement submitButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[@role='button' and .//span[normalize-space()='Submit']]")
                )
        );

        submitButton.click();
    }

    public static boolean isSubmitted(ChromeDriver driver) {

        try {
            WebDriverWait wait = getWait(driver);

            wait.until(
                    ExpectedConditions.textToBePresentInElementLocated(
                            By.tagName("body"),
                            "Thanks for your response"
                    )
            );

            return true;

        } catch (Exception e) {
            return false;
        }
    }
}
