package com.phonereco.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PhoneDetailResponse(
		Long id,
		String brand,
		String seriesName,
		String modelName,
		Integer releaseYear,
		String osName,
		String processorName,
		BigDecimal screenSizeInch,
		String screenResolution,
		Integer refreshRateHz,
		String screenType,
		String screenForm,
		Integer rearCameraCount,
		BigDecimal rearMainCameraMp,
		BigDecimal rearUltraWideCameraMp,
		BigDecimal rearTelephotoCameraMp,
		BigDecimal rearMacroCameraMp,
		String rearCameraTypes,
		BigDecimal frontCameraMp,
		Integer batteryCapacityMah,
		Integer wiredChargeW,
		Integer wirelessChargeW,
		String backMaterial,
		String frameMaterial,
		LocalDateTime createdAt
) {
}
