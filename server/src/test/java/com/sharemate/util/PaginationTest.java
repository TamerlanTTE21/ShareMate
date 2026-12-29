package com.sharemate.util;


import com.sharemate.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PaginationTest {
    @Test
    void of_whenFromIs20AndSizeIs10_returnsPage2() {
        Pageable pageable = Pagination.of(20, 10);

        assertEquals(2, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());
    }

    @Test
    void of_whenFromIsZero_returnsFirstPage() {
        Pageable pageable = Pagination.of(0, 10);

        assertEquals(0, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());
    }

    @Test
    void of_whenFromIsNegative_throwsValidationException() {
        assertThrows(ValidationException.class, () -> Pagination.of(-1, 10));
    }

    @Test
    void of_whenSizeIsZero_throwsValidationException() {
        assertThrows(ValidationException.class, () -> Pagination.of(0, 0));
    }
}
