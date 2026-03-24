package com.phonereco.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.phonereco.dto.RecommendationResponse;
import com.phonereco.service.RecommendationService;

@RestController
@RequestMapping("/recommend")
public class RecommendationController {

	private final RecommendationService recommendationService;

	public RecommendationController(RecommendationService recommendationService) {
		this.recommendationService = recommendationService;
	}

	@GetMapping("/usercf/{userId}")
	public List<RecommendationResponse> getUserCfRecommendations(
			@PathVariable Long userId,
			@RequestParam(defaultValue = "5") Integer limit
	) {
		return recommendationService.getUserCfRecommendations(userId, limit);
	}

	@GetMapping("/itemcf/{userId}")
	public List<RecommendationResponse> getItemCfRecommendations(
			@PathVariable Long userId,
			@RequestParam(defaultValue = "5") Integer limit
	) {
		return recommendationService.getItemCfRecommendations(userId, limit);
	}
}
