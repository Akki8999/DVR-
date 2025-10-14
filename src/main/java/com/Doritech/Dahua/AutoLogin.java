package com.Doritech.Dahua;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class AutoLogin {
    public static void main(String[] args) {
        // Set path to your ChromeDriver executable
        System.setProperty("webdriver.chrome.driver", "C:\\Users\\Aakas\\Downloads\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");

        // Launch Chrome browser
        WebDriver driver = new ChromeDriver();

        // Open your Spring Boot login page
        driver.get("http://192.168.1.23:80");

        // Wait briefly for page to load
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement usernameField1 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginUsername-inputEl")));

        // Locate username and password fields (adjust selectors as needed)
        WebElement usernameField = driver.findElement(By.id("loginUsername-inputEl")); // or By.name("loginUsername-inputEl")
        WebElement passwordField = driver.findElement(By.id("loginPassword-inputEl")); // or By.name("loginPassword-inputEl")
        // Fill in credentials
        usernameField.sendKeys("admin");
        passwordField.sendKeys("admin@123");

        // Click login button

        WebElement loginButton = driver.findElement(By.id("loginButton-btnIconEl"));
        loginButton.click();
        WebElement liveShortcut = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("div.ux_desktop_shortcut_box.radius3")));

        liveShortcut.click();

        // Optional: Wait and close
        try { Thread.sleep(5000); } catch (InterruptedException e) { e.printStackTrace(); }
      //  driver.quit();
    }
}
