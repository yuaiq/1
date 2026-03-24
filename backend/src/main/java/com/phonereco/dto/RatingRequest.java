package com.phonereco.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RatingRequest(
		@NotNull(message = "userId is required")
		Long userId,
		@NotNull(message = "phoneVersionId is required")
		Long phoneVersionId,
		@NotNull(message = "score is required")
		@Min(value = 1, message = "score must be between 1 and 5")
		@Max(value = 5, message = "score must be between 1 and 5")
		Integer score,
		@Size(max = 255, message = "comment length must be less than or equal to 255")
		String comment
) {
}
