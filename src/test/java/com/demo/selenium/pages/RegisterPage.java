package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("username");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By CONFIRM_PASSWORD_INPUT = By.id("confirmPassword");
    private static final By REGISTER_BUTTON = By.id("btn-register");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By LOGIN_LINK = By.id("link-login");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        waitVisible(REGISTER_BUTTON);
        return this;
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type(USERNAME_INPUT, username);
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        type(CONFIRM_PASSWORD_INPUT, confirmPassword);
        clickAndWaitForReload(REGISTER_BUTTON);
    }

    public String getErrorMessage() {
        return waitVisible(ERROR_MSG).getText().trim();
    }

    public String getUsernameValue() {
        return waitVisible(USERNAME_INPUT).getDomProperty("value");
    }

    public String getEmailValue() {
        return waitVisible(EMAIL_INPUT).getDomProperty("value");
    }

    public LoginPage goToLogin() {
        click(LOGIN_LINK);
        return new LoginPage(driver);
    }

    public boolean isAtRegisterPage() {
        return isElementPresent(REGISTER_BUTTON);
    }
}
