package com.store.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    /**
     * Builds a PageResponse from a Spring Data {@link Page} by mapping
     * each entity with the supplied function.
     *
     * <pre>{@code
     * PageResponse.of(productRepository.findAll(pageable), ProductSummaryResponse::from);
     * }</pre>
     */
    public static <E, R> PageResponse<R> of(Page<E> source, Function<E, R> mapper) {
        return PageResponse.<R>builder()
                .content(source.getContent().stream().map(mapper).toList())
                .page(source.getNumber())
                .size(source.getSize())
                .totalElements(source.getTotalElements())
                .totalPages(source.getTotalPages())
                .build();
    }
}