package com.phonereco.dto;

import java.math.BigDecimal;

public record PhoneListItemResponse(
		Long id,
		String brand,
		String seriesName,
		String modelName,
		BigDecimal minPrice,
		BigDecimal maxPrice,
		Long versionCount
) {
}
