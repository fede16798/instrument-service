package com.example.instrumentservice.api.dto;

import java.util.Collections;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic API response wrapper that always exposes a {@code data} list. The API
 * contract specifies that successful responses must return a list of items
 * regardless of whether a single element or multiple elements are returned.
 *
 * @param <T> the type of items contained in the response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    /**
     * The payload returned by the API. Even when a single element is returned,
     * this list will contain exactly one item.
     */
    private List<T> data = Collections.emptyList();

    /**
     * Convenience factory to wrap a single element into a list. This avoids
     * callers having to create a singleton list explicitly.
     *
     * @param element the element to wrap
     * @param <T>     the type of the element
     * @return an ApiResponse containing the single element wrapped in a list
     */
    public static <T> ApiResponse<T> of(T element) {
        return new ApiResponse<>(Collections.singletonList(element));
    }

    /**
     * Convenience factory to wrap an existing list. If {@code list} is null,
     * an empty list will be used instead.
     *
     * @param list the list of elements to wrap
     * @param <T>  the type of elements
     * @return an ApiResponse containing the list
     */
    public static <T> ApiResponse<T> ofList(List<T> list) {
        return new ApiResponse<>(list == null ? Collections.emptyList() : list);
    }
}