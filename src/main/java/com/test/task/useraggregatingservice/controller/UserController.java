package com.test.task.useraggregatingservice.controller;

import com.test.task.useraggregatingservice.dto.response.PageResponse;
import com.test.task.useraggregatingservice.dto.response.UserResponse;
import com.test.task.useraggregatingservice.service.UserAggregationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@Tag(name = "Users", description = "Operations related to users retrieved from multiple databases")
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserAggregationService userAggregationService;

    @Operation(
            summary = "Get list of users",
            description = "Retrieves users from multiple databases with optional filtering by username, name, or surname.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successful retrieval",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = PageResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request parameters",
                            content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "500", description = "Internal server error",
                            content = @Content(mediaType = "application/json"))
            }
    )
    @GetMapping
    public PageResponse<UserResponse> getAllUsers(
            @Parameter(description = "Page number (zero-based index)", example = "0")
            @RequestParam(defaultValue = "0")
            @PositiveOrZero(message = "Page index must be 0 or greater")
            int page,
            @Parameter(description = "Number of elements per page", example = "10")
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Size must be at least 1")
            @Max(value = 100, message = "Size cannot exceed 100")
            int size,
            @Parameter(description = "Filter by user's first name", example = "John")
            @RequestParam(required = false)
            String name,
            @Parameter(description = "Filter by user's surname", example = "Smith")
            @RequestParam(required = false)
            String surname,
            @Parameter(description = "Filter by username (login)", example = "jsmith")
            @RequestParam(required = false)
            String username
    ) {
        return userAggregationService.getAllUsers(page, size, name, surname, username);
    }
}