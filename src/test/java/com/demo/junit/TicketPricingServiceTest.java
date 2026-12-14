package com.demo.junit;

import com.demo.service.TicketPricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - TicketPricingService Unit Tests")
class TicketPricingServiceTest {

    private TicketPricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new TicketPricingService();
    }

    @ParameterizedTest(name = "[{index}] price={0}, qty={1}, promo=''{2}'' -> IllegalArgumentException")
    @CsvSource(value = {
            "0, 1, null",
            "-50000, 2, null",
            "100000, 0, null",
            "100000, -3, null",
            "100000, 2, INVALID_CODE",
            "100000, 4, SALE50"
    }, nullValues = "null")
    @DisplayName("TC_JU_13 - Ném IllegalArgumentException khi giá vé <= 0, số lượng < 1 hoặc mã khuyến mãi không hợp lệ")
    void testCalculateTotalInvalidInputs(double ticketPrice, int quantity, String promoCode) {
        assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.calculateTotal(ticketPrice, quantity, promoCode)
        );
    }

    @ParameterizedTest(name = "[{index}] price={0}, qty={1}, promo=''{2}'' -> expected={3}")
    @CsvSource(value = {
            "100000, 1, null, 100000",
            "100000, 3, '', 300000",
            "100000, 4, '   ', 360000",
            "100000, 7, null, 630000",
            "100000, 8, null, 680000",
            "100000, 10, null, 850000"
    }, nullValues = "null")
    @DisplayName("TC_JU_14 - Tính tổng tiền theo các giá trị biên giảm giá bậc số lượng (1-3: 0%, 4-7: 10%, >=8: 15%)")
    void testCalculateTotalBulkDiscountBoundaries(double ticketPrice, int quantity, String promoCode, double expected) {
        assertEquals(expected, pricingService.calculateTotal(ticketPrice, quantity, promoCode));
    }

    @Test
    @DisplayName("TC_JU_15 - Áp dụng mã POPCORN20 tại mốc dưới ngưỡng (<400k), đúng ngưỡng (400k) và chạm trần tối đa (150k)")
    void testCalculateTotalPopcorn20BoundariesAndCap() {
        // afterBulk = 360.000 < 400.000 -> không giảm thêm, không ném lỗi
        assertEquals(360_000.0, pricingService.calculateTotal(100_000, 4, "POPCORN20"));

        // afterBulk = 400.000 >= 400.000 -> giảm 20% = 80.000 -> còn 320.000
        assertEquals(320_000.0, pricingService.calculateTotal(200_000, 2, "  popcorn20  "));

        // subtotal = 1.200.000, bulk 15% -> afterBulk = 1.020.000
        // 20% của 1.020.000 = 204.000 > MAX_CAP 150.000 -> chỉ giảm tối đa 150.000 -> còn 870.000
        assertEquals(870_000.0, pricingService.calculateTotal(150_000, 8, "POPCORN20"));
    }

    @Test
    @DisplayName("TC_JU_16 - Áp dụng mã MEMBER10 khi dưới ngưỡng (<200k) và trong ngưỡng chưa chạm trần (200k - 800k)")
    void testCalculateTotalMember10BelowAndWithinCap() {
        // afterBulk = 190.000 < 200.000 -> không giảm thêm
        assertEquals(190_000.0, pricingService.calculateTotal(95_000, 2, "MEMBER10"));

        // afterBulk = 200.000 -> giảm 10% = 20.000 -> còn 180.000
        assertEquals(180_000.0, pricingService.calculateTotal(100_000, 2, "  member10  "));

        // afterBulk = 800.000 -> giảm 10% = 80.000 (đúng biên trần) -> còn 720.000
        assertEquals(720_000.0, pricingService.calculateTotal(400_000, 2, "MEMBER10"));
    }

    @Test
    @DisplayName("TC_JU_17 - [BUG #1 - BR-PRICE-03] Mã MEMBER10 phải áp dụng mức giảm tối đa MAX_CAP = 80.000 khi afterBulk > 800.000")
    void testCalculateTotalMember10RespectsMaxCap80000() {
        // subtotal = 150.000 * 8 = 1.200.000
        // bulk 15% -> afterBulk = 1.020.000
        // 10% của 1.020.000 = 102.000 > MAX_CAP (80.000) -> theo BR-PRICE-03 chỉ giảm tối đa 80.000
        // Expected = 1.020.000 - 80.000 = 940.000
        double actual = pricingService.calculateTotal(150_000, 8, "MEMBER10");
        assertEquals(940_000.0, actual,
                "Vi phạm BR-PRICE-03: Mã MEMBER10 phải giới hạn mức giảm tối đa 80.000 VNĐ (trả về 940.000)");
    }

    @Test
    @DisplayName("TC_JU_18 - Làm tròn kết quả tổng tiền đến hàng đơn vị theo Math.round (BR-PRICE-04)")
    void testCalculateTotalRoundingToNearestInteger() {
        // 33.333 * 4 = 133.332; giảm 10% -> 119.998,8 -> Math.round = 119.999
        assertEquals(119_999.0, pricingService.calculateTotal(33_333, 4, null));

        // 100.001 * 8 = 800.008; giảm 15% -> 680.006,8 -> Math.round = 680.007
        assertEquals(680_007.0, pricingService.calculateTotal(100_001, 8, ""));
    }
}
