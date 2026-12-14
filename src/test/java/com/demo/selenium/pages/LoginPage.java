package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("btn-login");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SUCCESS_MSG = By.id("success-msg");
    private static final By REGISTER_LINK = By.id("link-register");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitVisible(LOGIN_BUTTON);
        return this;
    }

    public void login(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        clickAndWaitForReload(LOGIN_BUTTON);
    }

    public RegisterPage goToRegister() {
        click(REGISTER_LINK);
        return new RegisterPage(driver);
    }

    public String getErrorMessage() {
        return waitVisible(ERROR_MSG).getText().trim();
    }

    public String getSuccessMessage() {
        return waitVisible(SUCCESS_MSG).getText().trim();
    }

    public boolean isAtLoginPage() {
        return isElementPresent(LOGIN_BUTTON) && driver.getCurrentUrl().contains("/login");
    }
}
