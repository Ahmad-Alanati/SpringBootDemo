package com.ahmad.demo.task;

import io.swagger.v3.oas.annotations.media.Schema;

/** Error body returned for 400 and 404 responses. */
@Schema(description = "An error")
public record ApiError(
        @Schema(example = "404") int status,
        @Schema(example = "Task 42 not found") String message) {
}
