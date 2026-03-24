package com.phonereco.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PhoneVersionResponse(
		Long id,
		Long phoneId,
		String versionName,
		Integer ramGb,
		Integer romGb,
		String colorName,
		BigDecimal price,
		String stockStatus,
		LocalDateTime createdAt
) {
}
