package com.aimock.interview.common.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Serialization-friendly representation of a Spring Data {@link Page}. Avoids
 * leaking the full {@code PageImpl} structure (and its instability warning) over
 * the wire while keeping the fields clients actually need.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
