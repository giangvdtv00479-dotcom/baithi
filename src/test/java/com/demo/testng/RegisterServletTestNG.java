package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@Listeners(ExtentTestNGListener.class)
public class RegisterServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private RegisterServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new RegisterServlet(authService);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_05 - RegisterServlet.doPost đăng ký thành công set success và forward về login.jsp")
    public void testDoPostRegisterSuccess() throws Exception {
        when(request.getParameter("username")).thenReturn("new_member");
        when(request.getParameter("email")).thenReturn("new_member@cinema.local");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(authService.register("new_member", "new_member@cinema.local", "Pass1234", "Pass1234"))
                .thenReturn(new User(4, "new_member", "new_member@cinema.local", "Pass1234", "USER", true));

        servlet.doPost(request, response);

        verify(authService).register("new_member", "new_member@cinema.local", "Pass1234", "Pass1234");
        verify(request).setAttribute(eq("success"), contains("Đăng ký thành công"));
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_06 - RegisterServlet.doPost thất bại giữ lại username/email, set error và forward register.jsp")
    public void testDoPostRegisterValidationError() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("email")).thenReturn("dup@cinema.local");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(authService.register("admin", "dup@cinema.local", "Pass1234", "Pass1234"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập đã tồn tại"));

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tên đăng nhập đã tồn tại");
        verify(request).setAttribute("username", "admin");
        verify(request).setAttribute("email", "dup@cinema.local");
        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }
}
