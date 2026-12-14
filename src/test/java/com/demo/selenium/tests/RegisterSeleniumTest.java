package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.ShowsPage;
import com.demo.selenium.utils.TestDataUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Luồng Đăng ký (/register)")
class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01 - Đăng ký tài khoản mới thành công với dữ liệu động và đăng nhập được bằng tài khoản mới")
    void testRegisterSuccessWithDynamicData() {
        String username = TestDataUtil.uniqueUsername();
        String email = TestDataUtil.uniqueEmail(username);

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Cinema123", "Cinema123");

        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký thành công"),
                "Phải hiển thị thông báo đăng ký thành công trên trang đăng nhập");

        // Xác minh tài khoản mới có thể đăng nhập ngay
        loginPage.login(username, "Cinema123");
        ShowsPage showsPage = new ShowsPage(driver);
        assertTrue(showsPage.isDisplayed(), "Phải chuyển sang trang /shows sau khi đăng nhập tài khoản mới");
        assertTrue(showsPage.getWelcomeText().contains(username));
    }

    @Test
    @DisplayName("TC_SE_02 - Đăng ký thất bại khi xác nhận mật khẩu không khớp, hiển thị lỗi và giữ lại username/email")
    void testRegisterFailPasswordMismatchRetainsInputs() {
        String username = TestDataUtil.uniqueUsername();
        String email = TestDataUtil.uniqueEmail(username);

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Cinema123", "Cinema999");

        assertTrue(registerPage.isAtRegisterPage(), "Phải giữ người dùng ở lại trang đăng ký");
        assertTrue(registerPage.getErrorMessage().contains("không khớp"),
                "Phải hiển thị lỗi xác nhận mật khẩu không khớp tại #error-msg");
        assertEquals(username, registerPage.getUsernameValue(), "Phải giữ lại giá trị username");
        assertEquals(email, registerPage.getEmailValue(), "Phải giữ lại giá trị email");
    }
}
