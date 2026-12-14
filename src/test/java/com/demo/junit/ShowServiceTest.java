package com.demo.junit;

import com.demo.model.MovieShow;
import com.demo.repository.DataStore;
import com.demo.service.ShowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - ShowService Unit Tests")
class ShowServiceTest {

    private ShowService showService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        showService = new ShowService();
    }

    @Test
    @DisplayName("TC_JU_07 - Tạo suất chiếu mới thành công tại các giá trị biên hợp lệ (code thường -> hoa, seats=0, price=5.000.000)")
    void testCreateShowSuccessAtValidBoundaries() {
        String maxGenre = "A".repeat(50);
        MovieShow created = showService.create("  mv-901  ", "  Up  ", 5_000_000.0, 0, maxGenre);

        assertNotNull(created);
        assertTrue(created.getId() > 5);
        assertEquals("MV-901", created.getCode());
        assertEquals("Up", created.getTitle());
        assertEquals(5_000_000.0, created.getTicketPrice());
        assertEquals(0, created.getSeats());
        assertEquals(maxGenre, created.getGenre());
        assertNotNull(showService.findById(created.getId()));

        MovieShow boundaryMaxSeats = showService.create("AB1", "T".repeat(100), 1.0, 500, "Drama");
        assertEquals(500, boundaryMaxSeats.getSeats());
        assertEquals(1.0, boundaryMaxSeats.getTicketPrice());
    }

    @ParameterizedTest(name = "[{index}] price={0}, seats={1} -> IllegalArgumentException")
    @CsvSource({
            "0, 50",
            "-10000, 50",
            "5000001, 50",
            "100000, -1",
            "100000, 501"
    })
    @DisplayName("TC_JU_08 - Tạo suất chiếu thất bại khi giá vé (<=0, >5.000.000) hoặc số ghế (<0, >500) ngoài biên")
    void testCreateShowInvalidPriceOrSeats(double ticketPrice, int seats) {
        assertThrows(
                IllegalArgumentException.class,
                () -> showService.create("MV-888", "Valid Movie", ticketPrice, seats, "Action")
        );
    }

    @ParameterizedTest(name = "[{index}] code=''{0}'', title=''{1}'', genre=''{2}'' -> IllegalArgumentException")
    @CsvSource(value = {
            "mv-001, Duplicate Code Movie, Action",
            "AB, Short Code, Action",
            "ABCDEFGHIJKLMNOP, Too Long Code 16, Action",
            "MV_009, Invalid Underscore, Action",
            "null, Null Code, Action",
            "MV-902, A, Action",
            "MV-903, '', Action",
            "MV-904, Valid Title, ''"
    }, nullValues = "null")
    @DisplayName("TC_JU_09 - Tạo suất chiếu thất bại khi trùng mã hoặc code/title/genre sai định dạng")
    void testCreateShowInvalidCodeTitleGenre(String code, String title, String genre) {
        assertThrows(
                IllegalArgumentException.class,
                () -> showService.create(code, title, 100_000.0, 50, genre)
        );
    }

    @Test
    @DisplayName("TC_JU_10 - Cập nhật suất chiếu giữ nguyên code của chính nó thành công; cập nhật ID không tồn tại ném lỗi")
    void testUpdateShowKeepOwnCodeAndNotFound() {
        MovieShow updated = showService.update(1, "mv-001", "Mai 2024 Special", 105_000.0, 90, "Drama");
        assertEquals(1, updated.getId());
        assertEquals("MV-001", updated.getCode());
        assertEquals("Mai 2024 Special", updated.getTitle());
        assertEquals(105_000.0, updated.getTicketPrice());
        assertEquals(90, updated.getSeats());

        // Không được phép đổi trùng sang mã của suất chiếu khác (MV-002)
        assertThrows(
                IllegalArgumentException.class,
                () -> showService.update(1, "MV-002", "Conflict", 100_000.0, 50, "Drama")
        );

        // Cập nhật ID không tồn tại
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> showService.update(999, "MV-999", "Ghost Movie", 100_000.0, 50, "Horror")
        );
        assertEquals("Không tìm thấy suất chiếu với ID: 999", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_11 - Xóa suất chiếu thành công với ID tồn tại và ném IllegalArgumentException khi ID không tồn tại")
    void testDeleteShowSuccessAndNotFound() {
        int initialCount = showService.findAll().size();
        showService.delete(1);
        assertEquals(initialCount - 1, showService.findAll().size());
        assertNull(showService.findById(1));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> showService.delete(999)
        );
        assertEquals("Không tìm thấy suất chiếu với ID: 999", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_12 - Tìm kiếm suất chiếu theo code, title, genre không phân biệt hoa thường và khi keyword null/rỗng")
    void testSearchShowsByKeyword() {
        assertEquals(5, showService.search(null).size());
        assertEquals(5, showService.search("   ").size());

        List<MovieShow> byCode = showService.search("mv-002");
        assertEquals(1, byCode.size());
        assertEquals("MV-002", byCode.get(0).getCode());

        List<MovieShow> byTitle = showService.search("panda");
        assertEquals(1, byTitle.size());
        assertEquals("MV-003", byTitle.get(0).getCode());

        List<MovieShow> byGenre = showService.search("sci-fi");
        assertEquals(2, byGenre.size());

        assertTrue(showService.search("KhongTonTaiXYZ").isEmpty());
    }
}
