package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ShowsPage extends BasePage {

    private static final By WELCOME_USER = By.id("welcome-user");
    private static final By LOGOUT_BUTTON = By.id("btn-logout");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SUCCESS_MSG = By.id("success-msg");
    private static final By SHOW_ID_INPUT = By.id("show-id");
    private static final By CODE_INPUT = By.id("code");
    private static final By TITLE_INPUT = By.id("title");
    private static final By PRICE_INPUT = By.id("ticketPrice");
    private static final By SEATS_INPUT = By.id("seats");
    private static final By GENRE_INPUT = By.id("genre");
    private static final By SAVE_BUTTON = By.id("btn-save");
    private static final By RESET_BUTTON = By.id("btn-reset");
    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By SEARCH_BUTTON = By.id("btn-search");
    private static final By TABLE_ROWS = By.cssSelector("#show-table tbody tr");

    public ShowsPage(WebDriver driver) {
        super(driver);
    }

    public ShowsPage open(String baseUrl) {
        driver.get(baseUrl + "/shows");
        return this;
    }

    public boolean isDisplayed() {
        return isElementPresent(WELCOME_USER) && isElementPresent(By.id("show-table"));
    }

    public String getWelcomeText() {
        return waitVisible(WELCOME_USER).getText().trim();
    }

    public LoginPage logout() {
        clickAndWaitForReload(LOGOUT_BUTTON);
        return new LoginPage(driver);
    }

    public void fillShowForm(String code, String title, String ticketPrice, String seats, String genre) {
        type(CODE_INPUT, code);
        type(TITLE_INPUT, title);
        type(PRICE_INPUT, ticketPrice);
        type(SEATS_INPUT, seats);
        type(GENRE_INPUT, genre);
    }

    public void saveShow(String code, String title, String ticketPrice, String seats, String genre) {
        fillShowForm(code, title, ticketPrice, seats, genre);
        clickAndWaitForReload(SAVE_BUTTON);
    }

    public void clickSave() {
        clickAndWaitForReload(SAVE_BUTTON);
    }

    public void clickReset() {
        click(RESET_BUTTON);
    }

    public String getShowIdFormValue() {
        return driver.findElement(SHOW_ID_INPUT).getDomProperty("value");
    }

    public String getErrorMessage() {
        return waitVisible(ERROR_MSG).getText().trim();
    }

    public String getSuccessMessage() {
        return waitVisible(SUCCESS_MSG).getText().trim();
    }

    public int getRowCount() {
        waitVisible(By.id("show-table"));
        return driver.findElements(TABLE_ROWS).size();
    }

    public boolean hasShowCode(String code) {
        By rowLocator = By.cssSelector("#show-table tbody tr[data-show-code='" + code.toUpperCase() + "']");
        return !driver.findElements(rowLocator).isEmpty();
    }

    public String getShowIdByCode(String code) {
        By rowLocator = By.cssSelector("#show-table tbody tr[data-show-code='" + code.toUpperCase() + "'] td:first-child");
        return waitVisible(rowLocator).getText().trim();
    }

    public String getRowTextByCode(String code) {
        By rowLocator = By.cssSelector("#show-table tbody tr[data-show-code='" + code.toUpperCase() + "']");
        return waitVisible(rowLocator).getText().trim();
    }

    public void clickEditById(String id) {
        click(By.id("btn-edit-" + id));
    }

    public void clickDeleteById(String id) {
        clickAndWaitForReload(By.id("btn-delete-" + id));
    }

    public void search(String keyword) {
        type(SEARCH_INPUT, keyword);
        clickAndWaitForReload(SEARCH_BUTTON);
    }

    public List<WebElement> getAllRows() {
        return driver.findElements(TABLE_ROWS);
    }
}
