package com.phonereco.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

	@GetMapping("/health")
	public Map<String, String> health() {
		Map<String, String> response = new LinkedHashMap<>();
		response.put("status", "UP");
		response.put("service", "phone-reco-backend");
		return response;
	}
}
