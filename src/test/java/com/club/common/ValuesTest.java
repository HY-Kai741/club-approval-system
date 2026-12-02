package com.club.common;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValuesTest {
    @Test
    void convertsJsonNumbersAndNumericStrings() {
        assertEquals(12L, Values.longValue(Map.of("id", 12), "id"));
        assertEquals(8L, Values.longValue("8", 0));
        assertEquals(List.of(1L, 2L), Values.longList(List.of(1, "2")));
    }

    @Test
    void rejectsMalformedNumericInputAsBadRequest() {
        ApiException exception = assertThrows(ApiException.class,
                () -> Values.longValue("not-a-number", 0));

        assertEquals(400, exception.status());
    }
}
