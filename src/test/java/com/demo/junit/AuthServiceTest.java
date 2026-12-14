package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - AuthService Unit Tests")
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01 - Đăng nhập thành công với tài khoản hợp lệ (trim & không phân biệt hoa thường username)")
    void testLoginSuccessValidAccount() {
        User admin = authService.login("admin", "Admin123");
        assertNotNull(admin);
        assertEquals("admin", admin.getUsername());
        assertEquals("ADMIN", admin.getRole());
        assertTrue(admin.isActive());

        User adminTrimAndUpper = authService.login("  ADMIN  ", "Admin123");
        assertNotNull(adminTrimAndUpper);
        assertEquals("admin", adminTrimAndUpper.getUsername());

        User staff = authService.login("staff", "Staff123");
        assertNotNull(staff);
        assertEquals("USER", staff.getRole());
    }

    @ParameterizedTest(name = "[{index}] username=''{0}'', password=''{1}'' -> null")
    @CsvSource(value = {
            "admin, admin123",
            "admin, WrongPass1",
            "nonexistent, Admin123",
            "'', Admin123",
            "'   ', Admin123",
            "admin, ''",
            "null, Admin123",
            "admin, null"
    }, nullValues = "null")
    @DisplayName("TC_JU_02 - Đăng nhập thất bại khi sai mật khẩu, phân biệt hoa thường password, hoặc dữ liệu rỗng/null")
    void testLoginFailureInvalidCredentials(String username, String password) {
        User result = authService.login(username, password);
        assertNull(result, "Phải trả về null khi thông tin đăng nhập sai hoặc rỗng/null");
    }

    @Test
    @DisplayName("TC_JU_03 - Đăng nhập thất bại với tài khoản bị khóa (active=false) ném IllegalStateException")
    void testLoginLockedAccountThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertTrue(ex.getMessage().contains("Tài khoản đã bị khóa"));
    }

    @ParameterizedTest(name = "[{index}] password=''{0}'' -> expectedValid={1}")
    @CsvSource(value = {
            "ab123, false",
            "ab1234, true",
            "abcdef1234567890abcdef1234567890, true",
            "abcdef1234567890abcdef12345678901, false",
            "pass 123, false",
            "abcdef, false",
            "123456, false",
            "null, false"
    }, nullValues = "null")
    @DisplayName("TC_JU_04 - Kiểm tra giá trị biên và phân vùng mật khẩu hợp lệ (6-32 ký tự, không khoảng trắng, có chữ & số)")
    void testIsValidPasswordBoundaryAndPartitions(String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_05 - Đăng ký tài khoản mới thành công tạo User role=USER, active=true, ID tự tăng")
    void testRegisterSuccess() {
        User created = authService.register("  new_user_01  ", "  new01@cinema.local  ", "Pass1234", "Pass1234");
        assertNotNull(created);
        assertTrue(created.getId() > 3);
        assertEquals("new_user_01", created.getUsername());
        assertEquals("new01@cinema.local", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());

        User loggedIn = authService.login("new_user_01", "Pass1234");
        assertNotNull(loggedIn);
        assertEquals(created.getId(), loggedIn.getId());
    }

    @ParameterizedTest(name = "[{index}] user=''{0}'', email=''{1}'', pass=''{2}'', confirm=''{3}''")
    @CsvSource({
            "ADMIN, unique1@cinema.local, Pass123, Pass123",
            "newuser1, ADMIN@cinema.local, Pass123, Pass123",
            "ab, unique2@cinema.local, Pass123, Pass123",
            "user_name_exceed_20_chars, unique3@cinema.local, Pass123, Pass123",
            "user@name, unique4@cinema.local, Pass123, Pass123",
            "validuser1, invalid-email, Pass123, Pass123",
            "validuser2, unique5@cinema.local, abcde, abcde",
            "validuser3, unique6@cinema.local, Pass123, Pass124"
    })
    @DisplayName("TC_JU_06 - Đăng ký thất bại khi trùng username/email, sai format hoặc xác nhận mật khẩu không khớp")
    void testRegisterValidationFailures(String username, String email, String password, String confirmPassword) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirmPassword)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("TC_JU_06b - Đăng ký thất bại khi username rỗng hoặc null")
    void testRegisterBlankUsernameFails(String blankUsername) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(blankUsername, "blank@cinema.local", "Pass123", "Pass123")
        );
    }
}
