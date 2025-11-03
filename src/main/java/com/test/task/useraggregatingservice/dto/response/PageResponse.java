package com.test.task.useraggregatingservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Generic pagination response wrapper")
public class PageResponse<T> {

    @Schema(description = "List of items for the current page")
    private List<T> content;

    @Schema(description = "Current page index (zero-based)", example = "0")
    private int page;

    @Schema(description = "Number of elements per page", example = "10")
    private int size;

    @Schema(description = "Total number of elements across all pages", example = "125")
    private long totalElements;
}