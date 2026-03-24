package com.phonereco.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "phone")
@Getter
@Setter
@NoArgsConstructor
public class Phone {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 50)
	private String brand;

	@Column(name = "series_name", nullable = false, length = 100)
	private String seriesName;

	@Column(name = "model_name", nullable = false, length = 100)
	private String modelName;

	@Column(name = "release_year")
	private Integer releaseYear;

	@Column(name = "os_name", length = 50)
	private String osName;

	@Column(name = "processor_name", length = 100)
	private String processorName;

	@Column(name = "screen_size_inch", precision = 3, scale = 1)
	private BigDecimal screenSizeInch;

	@Column(name = "screen_resolution", length = 50)
	private String screenResolution;

	@Column(name = "refresh_rate_hz")
	private Integer refreshRateHz;

	@Column(name = "screen_type", length = 50)
	private String screenType;

	@Column(name = "screen_form", length = 50)
	private String screenForm;

	@Column(name = "rear_camera_count")
	private Integer rearCameraCount;

	@Column(name = "rear_main_camera_mp", precision = 5, scale = 1)
	private BigDecimal rearMainCameraMp;

	@Column(name = "rear_ultra_wide_camera_mp", precision = 5, scale = 1)
	private BigDecimal rearUltraWideCameraMp;

	@Column(name = "rear_telephoto_camera_mp", precision = 5, scale = 1)
	private BigDecimal rearTelephotoCameraMp;

	@Column(name = "rear_macro_camera_mp", precision = 5, scale = 1)
	private BigDecimal rearMacroCameraMp;

	@Column(name = "rear_camera_types", length = 255)
	private String rearCameraTypes;

	@Column(name = "front_camera_mp", precision = 5, scale = 1)
	private BigDecimal frontCameraMp;

	@Column(name = "battery_capacity_mah")
	private Integer batteryCapacityMah;

	@Column(name = "wired_charge_w")
	private Integer wiredChargeW;

	@Column(name = "wireless_charge_w")
	private Integer wirelessChargeW;

	@Column(name = "back_material", length = 50)
	private String backMaterial;

	@Column(name = "frame_material", length = 50)
	private String frameMaterial;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@OneToMany(mappedBy = "phone", fetch = FetchType.LAZY)
	private List<PhoneVersion> versions = new ArrayList<>();

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}
}
