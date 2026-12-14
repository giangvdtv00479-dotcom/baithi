package com.demo.selenium.tests;

import com.demo.selenium.pages.ShowsPage;
import com.demo.selenium.utils.TestDataUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Luồng CRUD & Tìm kiếm Suất chiếu (/shows)")
class ShowsCrudSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_06 - Thêm suất chiếu mới thành công với mã động và hiển thị trong bảng #show-table")
    void testCreateShowSuccess() {
        ShowsPage showsPage = loginAsAdmin();
        String code = TestDataUtil.uniqueShowCode();
        String title = "Inside Out " + code;

        showsPage.saveShow(code, title, "115000", "90", "Animation");

        assertTrue(showsPage.getSuccessMessage().contains("Thêm suất chiếu mới thành công"));
        assertTrue(showsPage.hasShowCode(code), "Suất chiếu mới phải xuất hiện trong bảng");
        assertTrue(showsPage.getRowTextByCode(code).contains(title));
    }

    @Test
    @DisplayName("TC_SE_07 - Thêm suất chiếu thất bại khi giá vé âm hiển thị lỗi tại #error-msg và không lưu")
    void testCreateShowFailNegativePrice() {
        ShowsPage showsPage = loginAsAdmin();
        String code = TestDataUtil.uniqueShowCode();

        showsPage.saveShow(code, "Negative Price Movie", "-50000", "50", "Action");

        assertTrue(showsPage.getErrorMessage().contains("Giá vé"),
                "Phải hiển thị thông báo lỗi giá vé tại #error-msg");
        assertFalse(showsPage.hasShowCode(code), "Không được lưu suất chiếu có giá vé âm");
    }

    @Test
    @DisplayName("TC_SE_08 - Cập nhật suất chiếu thành công (bấm Sửa, đổi tên phim & giá vé, giữ nguyên mã)")
    void testUpdateShowSuccess() {
        ShowsPage showsPage = loginAsAdmin();
        String code = TestDataUtil.uniqueShowCode();
        showsPage.saveShow(code, "Original Title", "100000", "50", "Drama");
        assertTrue(showsPage.hasShowCode(code));

        String showId = showsPage.getShowIdByCode(code);
        showsPage.clickEditById(showId);
        assertEquals(showId, showsPage.getShowIdFormValue(), "Form phải điền đúng #show-id khi bấm Sửa");

        String updatedTitle = "Updated Title " + code;
        showsPage.saveShow(code, updatedTitle, "135000", "75", "Sci-Fi");

        assertTrue(showsPage.getSuccessMessage().contains("Cập nhật suất chiếu thành công"));
        assertTrue(showsPage.hasShowCode(code));
        String rowText = showsPage.getRowTextByCode(code);
        assertTrue(rowText.contains(updatedTitle), "Tên phim phải được cập nhật trong bảng");
        assertTrue(rowText.contains("135000"), "Giá vé phải được cập nhật trong bảng");
    }

    @Test
    @DisplayName("TC_SE_09 - Xóa suất chiếu thành công loại bỏ dòng khỏi bảng #show-table")
    void testDeleteShowSuccess() {
        ShowsPage showsPage = loginAsAdmin();
        String code = TestDataUtil.uniqueShowCode();
        showsPage.saveShow(code, "Movie To Delete", "90000", "30", "Comedy");
        assertTrue(showsPage.hasShowCode(code));

        String showId = showsPage.getShowIdByCode(code);
        showsPage.clickDeleteById(showId);

        assertTrue(showsPage.getSuccessMessage().contains("Đã xóa suất chiếu thành công"));
        assertFalse(showsPage.hasShowCode(code), "Suất chiếu đã xóa không được còn trong bảng");
    }

    @Test
    @DisplayName("TC_SE_10 - [BUG #3 - BR-SHOW-08] Tìm kiếm suất chiếu trên UI theo từ khóa 'Dune' phải lọc đúng kết quả")
    void testSearchShowByKeywordOnUi() {
        ShowsPage showsPage = loginAsAdmin();
        showsPage.search("Dune");

        List<WebElement> rows = showsPage.getAllRows();
        assertFalse(rows.isEmpty(), "Phải có ít nhất 1 suất chiếu khớp từ khóa 'Dune'");
        for (WebElement row : rows) {
            String rowText = row.getText().toLowerCase();
            assertTrue(rowText.contains("dune"),
                    "Vi phạm BR-SHOW-08: Kết quả tìm kiếm 'Dune' chứa dòng không khớp: [" + row.getText()
                            + "] (Tổng số dòng hiển thị: " + rows.size() + ")");
        }
    }
}
