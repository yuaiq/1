package com.phonereco.dto;

import java.time.LocalDateTime;

public record RatingResponse(
		Long id,
		Long userId,
		Long phoneVersionId,
		Integer score,
		String comment,
		LocalDateTime createdAt
) {
}
