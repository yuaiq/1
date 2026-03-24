package com.phonereco.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.phonereco.dto.RatingRequest;
import com.phonereco.dto.RatingResponse;
import com.phonereco.service.RatingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/ratings")
@Validated
public class RatingController {

	private final RatingService ratingService;

	public RatingController(RatingService ratingService) {
		this.ratingService = ratingService;
	}

	@PostMapping
	public RatingResponse saveRating(@Valid @RequestBody RatingRequest request) {
		return ratingService.saveRating(request);
	}
}
