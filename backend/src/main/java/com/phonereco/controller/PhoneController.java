package com.phonereco.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.phonereco.dto.PhoneDetailResponse;
import com.phonereco.dto.PhoneListItemResponse;
import com.phonereco.dto.PhoneVersionResponse;
import com.phonereco.service.PhoneService;

@RestController
@RequestMapping("/phones")
public class PhoneController {

	private final PhoneService phoneService;

	public PhoneController(PhoneService phoneService) {
		this.phoneService = phoneService;
	}

	@GetMapping
	public List<PhoneListItemResponse> getPhones() {
		return phoneService.getPhones();
	}

	@GetMapping("/{id}")
	public PhoneDetailResponse getPhone(@PathVariable Long id) {
		return phoneService.getPhone(id);
	}

	@GetMapping("/{id}/versions")
	public List<PhoneVersionResponse> getPhoneVersions(@PathVariable Long id) {
		return phoneService.getPhoneVersions(id);
	}
}
