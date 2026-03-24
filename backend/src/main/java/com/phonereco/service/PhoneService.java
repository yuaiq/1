package com.phonereco.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.phonereco.dto.PhoneDetailResponse;
import com.phonereco.dto.PhoneListItemResponse;
import com.phonereco.dto.PhoneVersionResponse;
import com.phonereco.entity.Phone;
import com.phonereco.entity.PhoneVersion;
import com.phonereco.exception.NotFoundException;
import com.phonereco.repository.PhoneRepository;
import com.phonereco.repository.PhoneVersionRepository;

@Service
@Transactional(readOnly = true)
public class PhoneService {

	private final PhoneRepository phoneRepository;
	private final PhoneVersionRepository phoneVersionRepository;

	public PhoneService(PhoneRepository phoneRepository, PhoneVersionRepository phoneVersionRepository) {
		this.phoneRepository = phoneRepository;
		this.phoneVersionRepository = phoneVersionRepository;
	}

	public List<PhoneListItemResponse> getPhones() {
		return phoneRepository.findPhoneList();
	}

	public PhoneDetailResponse getPhone(Long id) {
		Phone phone = phoneRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Phone not found: " + id));
		return new PhoneDetailResponse(
				phone.getId(),
				phone.getBrand(),
				phone.getSeriesName(),
				phone.getModelName(),
				phone.getReleaseYear(),
				phone.getOsName(),
				phone.getProcessorName(),
				phone.getScreenSizeInch(),
				phone.getScreenResolution(),
				phone.getRefreshRateHz(),
				phone.getScreenType(),
				phone.getScreenForm(),
				phone.getRearCameraCount(),
				phone.getRearMainCameraMp(),
				phone.getRearUltraWideCameraMp(),
				phone.getRearTelephotoCameraMp(),
				phone.getRearMacroCameraMp(),
				phone.getRearCameraTypes(),
				phone.getFrontCameraMp(),
				phone.getBatteryCapacityMah(),
				phone.getWiredChargeW(),
				phone.getWirelessChargeW(),
				phone.getBackMaterial(),
				phone.getFrameMaterial(),
				phone.getCreatedAt()
		);
	}

	public List<PhoneVersionResponse> getPhoneVersions(Long phoneId) {
		if (!phoneRepository.existsById(phoneId)) {
			throw new NotFoundException("Phone not found: " + phoneId);
		}
		return phoneVersionRepository.findByPhone_IdOrderByPriceAscIdAsc(phoneId).stream()
				.map(this::toVersionResponse)
				.toList();
	}

	private PhoneVersionResponse toVersionResponse(PhoneVersion version) {
		return new PhoneVersionResponse(
				version.getId(),
				version.getPhone().getId(),
				version.getVersionName(),
				version.getRamGb(),
				version.getRomGb(),
				version.getColorName(),
				version.getPrice(),
				version.getStockStatus(),
				version.getCreatedAt()
		);
	}
}
