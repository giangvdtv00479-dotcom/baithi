package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@Listeners(ExtentTestNGListener.class)
public class LoginServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private HttpSession session;
    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private LoginServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new LoginServlet(authService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_01 - LoginServlet.doGet khi chưa đăng nhập forward về /WEB-INF/views/login.jsp")
    public void testDoGetWhenNotLoggedInForwardsToLoginJsp() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_02 - [BUG #2 - BR-AUTH-01] LoginServlet.doGet khi đã đăng nhập phải redirect sang /shows")
    public void testDoGetWhenAlreadyLoggedInShouldRedirectToShows() throws Exception {
        User currentUser = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(currentUser);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/shows");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_03 - LoginServlet.doPost đăng nhập thành công lưu currentUser vào session và redirect /shows")
    public void testDoPostLoginSuccessSetsSessionAndRedirects() throws Exception {
        User admin = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(request.getSession(true)).thenReturn(session);

        servlet.doPost(request, response);

        verify(session).setAttribute("currentUser", admin);
        verify(response).sendRedirect("/shows");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_04 - LoginServlet.doPost sai mật khẩu hoặc tài khoản bị khóa hiển thị error và forward login.jsp")
    public void testDoPostLoginFailureAndLockedAccount() throws Exception {
        // Trường hợp 1: Sai thông tin đăng nhập (trả về null)
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("wrong");
        when(authService.login("admin", "wrong")).thenReturn(null);

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng");
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());

        // Trường hợp 2: Tài khoản bị khóa (ném IllegalStateException)
        reset(request, response, dispatcher, authService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }
}
