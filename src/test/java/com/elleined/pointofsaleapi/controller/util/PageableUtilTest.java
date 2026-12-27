package com.elleined.pointofsaleapi.controller.util;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

class PageableUtilTest {

    @Test
    void of_validOneBasedPage_returnsZeroBasedPageable() {
        // Arrange
        int pageNumber = 2;
        int pageSize = 10;

        // Act
        Pageable pageable = PageableUtil.of(pageNumber, pageSize, Sort.Direction.DESC, "name");

        // Assert
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(10);
        assertThat(pageable.getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "name"));
    }

    @Test
    void of_nonPositivePageNumberOrSize_clampsToSafeMinimums() {
        // Arrange
        int pageNumber = 0;
        int pageSize = 0;

        // Act
        Pageable pageable = PageableUtil.of(pageNumber, pageSize, Sort.Direction.ASC, "id");

        // Assert
        assertThat(pageable.getPageNumber()).isZero();
        assertThat(pageable.getPageSize()).isEqualTo(1);
    }
}
