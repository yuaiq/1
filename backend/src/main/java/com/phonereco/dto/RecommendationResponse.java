package com.phonereco.dto;

import java.math.BigDecimal;

public record RecommendationResponse(
		Long phoneVersionId,
		Long phoneId,
		String brand,
		String seriesName,
		String modelName,
		String versionName,
		Integer ramGb,
		Integer romGb,
		String colorName,
		BigDecimal price,
		Double recommendScore
) {
}
