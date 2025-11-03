package com.test.task.useraggregatingservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "User response model representing a user record from any connected data source")
public class UserResponse {

    @Schema(description = "Unique identifier of the user", example = "42")
    private String id;

    @Schema(description = "User's first name", example = "John")
    private String name;

    @Schema(description = "User's last name or surname", example = "Smith")
    private String surname;

    @Schema(description = "Username or login identifier", example = "jsmith")
    private String username;
}
