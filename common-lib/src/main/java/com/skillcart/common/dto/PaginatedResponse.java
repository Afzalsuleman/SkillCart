package com.skillcart.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Standard paginated response for list endpoints.
 * Provides consistent pagination structure across all microservices.
 *
 * @param <T> the type of items in the list
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaginatedResponse<T> {

    /**
     * List of items for the current page
     */
    private List<T> content;

    /**
     * Current page number (0-indexed)
     */
    private int pageNumber;

    /**
     * Number of items per page
     */
    private int pageSize;

    /**
     * Total number of elements across all pages
     */
    private long totalElements;

    /**
     * Total number of pages
     */
    private int totalPages;

    /**
     * Whether this is the first page
     */
    private boolean first;

    /**
     * Whether this is the last page
     */
    private boolean last;

    /**
     * Whether there are more pages after this one
     */
    private boolean hasNext;

    /**
     * Whether there are pages before this one
     */
    private boolean hasPrevious;

    /**
     * Number of elements in the current page
     */
    private int numberOfElements;

    /**
     * Whether the current page is empty
     */
    private boolean empty;

    /**
     * Creates a paginated response from Spring Data Page
     */
    public static <T> PaginatedResponse<T> of(List<T> content, int pageNumber, int pageSize,
                                               long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / pageSize);

        return PaginatedResponse.<T>builder()
                .content(content)
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .first(pageNumber == 0)
                .last(pageNumber >= totalPages - 1)
                .hasNext(pageNumber < totalPages - 1)
                .hasPrevious(pageNumber > 0)
                .numberOfElements(content.size())
                .empty(content.isEmpty())
                .build();
    }
}
