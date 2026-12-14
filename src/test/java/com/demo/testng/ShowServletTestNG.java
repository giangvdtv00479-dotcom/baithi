package com.demo.testng;

import com.demo.model.MovieShow;
import com.demo.model.User;
import com.demo.service.ShowService;
import com.demo.servlet.ShowServlet;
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

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@Listeners(ExtentTestNGListener.class)
public class ShowServletTestNG {

    @Mock
    private ShowService showService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private HttpSession session;
    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private ShowServlet servlet;
    private User loggedInUser;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new ShowServlet(showService);
        loggedInUser = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    private void mockAuthenticatedSession() {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(loggedInUser);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_09 - ShowServlet.doGet và doPost khi chưa đăng nhập redirect về /login và không gọi ShowService")
    public void testUnauthenticatedGetAndPostRedirectToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);
        servlet.doPost(request, response);

        verify(response, times(2)).sendRedirect("/login");
        verifyNoInteractions(showService);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_10 - ShowServlet.doGet với keyword tìm kiếm gọi showService.search và forward shows.jsp")
    public void testDoGetAuthenticatedWithKeywordCallsSearch() throws Exception {
        mockAuthenticatedSession();
        List<MovieShow> matched = Collections.singletonList(
                new MovieShow(2, "MV-002", "Dune Part Two", 120000, 85, "Sci-Fi")
        );
        when(request.getParameter("keyword")).thenReturn("Sci-Fi");
        when(showService.search("Sci-Fi")).thenReturn(matched);

        servlet.doGet(request, response);

        verify(showService).search("Sci-Fi");
        verify(showService, never()).findAll();
        verify(request).setAttribute("shows", matched);
        verify(request).setAttribute("keyword", "Sci-Fi");
        verify(request).getRequestDispatcher("/WEB-INF/views/shows.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_11 - ShowServlet.doPost tạo mới (id rỗng) và cập nhật (có id) gọi đúng create/update")
    public void testDoPostCreateAndUpdateShow() throws Exception {
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("MV-010");
        when(request.getParameter("title")).thenReturn("Inside Out 2");
        when(request.getParameter("ticketPrice")).thenReturn("110000");
        when(request.getParameter("seats")).thenReturn("100");
        when(request.getParameter("genre")).thenReturn("Animation");
        when(showService.findAll()).thenReturn(Collections.emptyList());

        servlet.doPost(request, response);

        verify(showService).create("MV-010", "Inside Out 2", 110000.0, 100, "Animation");
        verify(request).setAttribute("success", "Thêm suất chiếu mới thành công");
        verify(dispatcher).forward(request, response);

        // Trường hợp cập nhật có id = "1"
        reset(request, response, dispatcher, showService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/shows.jsp")).thenReturn(dispatcher);
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("1");
        when(request.getParameter("code")).thenReturn("MV-001");
        when(request.getParameter("title")).thenReturn("Mai Updated");
        when(request.getParameter("ticketPrice")).thenReturn("99000");
        when(request.getParameter("seats")).thenReturn("80");
        when(request.getParameter("genre")).thenReturn("Romance");
        when(showService.findAll()).thenReturn(Collections.emptyList());

        servlet.doPost(request, response);

        verify(showService).update(1, "MV-001", "Mai Updated", 99000.0, 80, "Romance");
        verify(request).setAttribute("success", "Cập nhật suất chiếu thành công");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_12 - ShowServlet.doPost xóa suất chiếu và xử lý lỗi khi giá vé không phải số")
    public void testDoPostDeleteAndInvalidNumberError() throws Exception {
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("2");
        when(showService.findAll()).thenReturn(Collections.emptyList());

        servlet.doPost(request, response);

        verify(showService).delete(2);
        verify(request).setAttribute("success", "Đã xóa suất chiếu thành công");
        verify(dispatcher).forward(request, response);

        // Trường hợp nhập giá vé không hợp lệ ("abc")
        reset(request, response, dispatcher, showService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/shows.jsp")).thenReturn(dispatcher);
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("MV-011");
        when(request.getParameter("title")).thenReturn("Invalid Price");
        when(request.getParameter("ticketPrice")).thenReturn("abc");
        when(request.getParameter("seats")).thenReturn("50");
        when(request.getParameter("genre")).thenReturn("Drama");
        when(showService.findAll()).thenReturn(Collections.emptyList());

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Giá vé và số ghế phải là số hợp lệ");
        verify(showService, never()).create(anyString(), anyString(), anyDouble(), anyInt(), anyString());
        verify(dispatcher).forward(request, response);
    }
}
