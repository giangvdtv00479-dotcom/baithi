package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ExtentTestNGListener.class)
public class LogoutServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private HttpSession session;

    private AutoCloseable mocks;
    private LogoutServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new LogoutServlet(authService);
        when(request.getContextPath()).thenReturn("");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_07 - LogoutServlet.doGet hủy session hiện tại và redirect về /login")
    public void testDoGetInvalidatesSessionAndRedirects() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        servlet.doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/login");
    }

    @Test(groups = {"regression"},
            description = "TC_NG_08 - LogoutServlet.doPost khi không có session vẫn redirect về /login an toàn")
    public void testDoPostWithoutSessionStillRedirects() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doPost(request, response);

        verify(session, never()).invalidate();
        verify(response).sendRedirect("/login");
    }
}
