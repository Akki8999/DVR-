package src.test.java;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;


public class GettingStarted {

    @Test
    public void testGoogleSearch() throws InterruptedException {
        // Set the path to your ChromeDriver executable
        System.setProperty("webdriver.chrome.driver", "C:\\Users\\Aakas\\Downloads\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");

        // Launch Chrome browser
        WebDriver driver = new ChromeDriver();

        // Navigate to Google
        driver.get("http://www.google.com/");

        // Wait briefly for the page to load
        Thread.sleep(5000);

        // Locate the search box and perform a search
        WebElement searchBox = driver.findElement(By.name("q"));
        searchBox.sendKeys("ChromeDriver");
        searchBox.submit();

        // Wait briefly to observe the results
        Thread.sleep(5000);

        // Close the browser
        driver.quit();
    }
}