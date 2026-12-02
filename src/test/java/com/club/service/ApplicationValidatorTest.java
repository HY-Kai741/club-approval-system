package com.club.service;

import com.club.common.ApiException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApplicationValidatorTest {
    private final ApplicationValidator validator = new ApplicationValidator();

    @Test
    void acceptsValidApplication() {
        assertDoesNotThrow(() -> validator.validate(
                "冬日校园摄影漫步", "校园北门", "2026-12-06T15:00", "2026-12-06T17:30",
                35, new BigDecimal("200"), "沿校园经典景观路线进行主题拍摄。"));
    }

    @Test
    void rejectsEndTimeBeforeStartTime() {
        ApiException exception = assertThrows(ApiException.class, () -> validator.validate(
                "活动", "操场", "2026-12-06T18:00", "2026-12-06T17:00",
                10, BigDecimal.TEN, "内容"));

        assertEquals(400, exception.status());
        assertEquals("活动结束时间必须晚于开始时间", exception.getMessage());
    }

    @Test
    void rejectsInvalidTimeFormat() {
        ApiException exception = assertThrows(ApiException.class, () -> validator.validate(
                "活动", "操场", "2026/12/06 18:00", "2026-12-06T19:00",
                10, BigDecimal.TEN, "内容"));

        assertEquals("活动时间格式不正确", exception.getMessage());
    }

    @Test
    void rejectsNegativeBudget() {
        ApiException exception = assertThrows(ApiException.class, () -> validator.validate(
                "活动", "操场", "2026-12-06T18:00", "2026-12-06T19:00",
                10, new BigDecimal("-1"), "内容"));

        assertEquals("预算不能为负数", exception.getMessage());
    }
}
