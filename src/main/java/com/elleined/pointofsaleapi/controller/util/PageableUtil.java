package com.elleined.pointofsaleapi.controller.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageableUtil {
    private PageableUtil() {
    }

    public static Pageable of(int pageNumber, int pageSize, Sort.Direction direction, String sortBy) {
        int zeroBasedPage = Math.max(pageNumber - 1, 0);
        int safeSize = Math.max(pageSize, 1);
        return PageRequest.of(zeroBasedPage, safeSize, direction, sortBy);
    }
}
