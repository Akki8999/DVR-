package com.Doritech.Dahua.Service;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AutomationService {

    public void performDahuaLogin() {

        // ✅ Path to ChromeDriver
        System.setProperty("webdriver.chrome.driver",
                "C:\\Users\\Aakas\\Downloads\\chromedriver-win64\\chromedriver- \\chromedriver.exe");

        // Optional: Run Chrome in headless mode if needed
        ChromeOptions options = new ChromeOptions();
        // options.addArguments("--headless"); // uncomment if you want no UI
        options.addArguments("--start-maximized");

        WebDriver driver = new ChromeDriver(options);

        try {
            driver.get("http://192.168.1.23:80");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            // Locate username and password fields
            WebElement usernameField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("loginUsername-inputEl")));
            WebElement passwordField = driver.findElement(By.id("loginPassword-inputEl"));

            // Fill credentials
            usernameField.sendKeys("admin");
            passwordField.sendKeys("admin@123");

            // Click login button
            WebElement loginButton = driver.findElement(By.id("loginButton-btnIconEl"));
            loginButton.click();

            // Wait for live view shortcut and click
            WebElement liveShortcut = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("div.ux_desktop_shortcut_box.radius3")));
            liveShortcut.click();

            // Wait to observe action (optional)
            Thread.sleep(5000);

        } catch (Exception e) {
            throw new RuntimeException("Error during Dahua login: " + e.getMessage(), e);
        } finally {
            // Optional: close browser after operation
            // driver.quit();
        }
    }
}
