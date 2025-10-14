package com.Doritech.Dahua.Controller;

import com.Doritech.Dahua.Service.AutomationService;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/automation")
public class AutomationController {

    @Autowired
    private AutomationService automationService;

    @GetMapping("/dahuaLogin")
    public String dahuaLogin() {
        try {
            automationService.performDahuaLogin();
            return "✅ Dahua login automation executed successfully!";
        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Dahua login automation failed: " + e.getMessage();
        }
    }





    @GetMapping("/run-dahua-login")
    public String performDahuaLogin() {
        System.setProperty("webdriver.chrome.driver",
                "C:\\Users\\Aakas\\Downloads\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        WebDriver driver = new ChromeDriver(options);

        try {
            driver.get("http://192.168.1.23:80");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            WebElement usernameField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("loginUsername-inputEl")));
            WebElement passwordField = driver.findElement(By.id("loginPassword-inputEl"));

            usernameField.sendKeys("admin");
            passwordField.sendKeys("admin@123");

            WebElement loginButton = driver.findElement(By.id("loginButton-btnIconEl"));
            loginButton.click();

            wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("div.ux_desktop_shortcut_box.radius3"))).click();

            return "✅ Dahua login successful";

        } catch (Exception e) {
            return "❌ Error during login: " + e.getMessage();
        }
    }










}
