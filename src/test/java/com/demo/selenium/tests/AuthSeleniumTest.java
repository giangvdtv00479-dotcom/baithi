package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ShowsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Luồng Đăng nhập & Đăng xuất (/login, /logout)")
class AuthSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_03 - Đăng nhập thành công với tài khoản admin/Admin123 chuyển sang /shows")
    void testLoginSuccessAdmin() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");

        ShowsPage showsPage = new ShowsPage(driver);
        assertTrue(showsPage.isDisplayed(), "Phải hiển thị trang quản lý suất chiếu /shows");
        assertTrue(driver.getCurrentUrl().contains("/shows"));
        assertTrue(showsPage.getWelcomeText().contains("Xin chào, admin"));
        assertTrue(showsPage.getRowCount() >= 5, "Phải hiển thị danh sách suất chiếu mẫu");
    }

    @Test
    @DisplayName("TC_SE_04 - Đăng nhập thất bại với tài khoản bị khóa locked/Locked123 hiển thị lỗi tại #error-msg")
    void testLoginFailLockedAccount() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("locked", "Locked123");

        assertTrue(loginPage.isAtLoginPage(), "Phải ở lại trang đăng nhập khi tài khoản bị khóa");
        assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"),
                "Phải hiển thị thông báo 'Tài khoản đã bị khóa' tại #error-msg");
    }

    @Test
    @DisplayName("TC_SE_05 - Đăng xuất thành công chuyển về /login và chặn truy cập trực tiếp /shows khi chưa đăng nhập")
    void testLogoutAndProtectShowsEndpoint() {
        ShowsPage showsPage = loginAsAdmin();
        assertTrue(showsPage.isDisplayed());

        LoginPage loginPage = showsPage.logout();
        assertTrue(loginPage.isAtLoginPage(), "Phải chuyển hướng về /login sau khi bấm Đăng xuất");

        // Cố truy cập trực tiếp /shows sau khi đã đăng xuất -> phải bị redirect về /login (BR-SHOW-01)
        showsPage.open(baseUrl);
        assertTrue(loginPage.isAtLoginPage(),
                "Truy cập /shows sau khi đăng xuất phải bị chuyển hướng về /login");
    }
}
