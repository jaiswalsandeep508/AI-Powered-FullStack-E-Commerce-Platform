package com.ecommerce.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PageResponse<T> {

    // Records available on the current page.
    private List<T> content;

    // Current page number (zero-based).
    private int page;

    // Maximum number of records per page.
    private int size;

    // Total number of matching records across all pages.
    private long totalElements;

    // Total number of pages available.
    private int totalPages;

    // Indicates whether this is the first page.
    private boolean first;

    // Indicates whether this is the last page.
    private boolean last;

    // Indicates whether another page exists after the current page.
    private boolean hasNext;

    // Indicates whether a previous page exists.
    private boolean hasPrevious;
}
