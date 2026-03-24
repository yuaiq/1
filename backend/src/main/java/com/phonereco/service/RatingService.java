package com.phonereco.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.phonereco.dto.RatingRequest;
import com.phonereco.dto.RatingResponse;
import com.phonereco.entity.PhoneVersion;
import com.phonereco.entity.Rating;
import com.phonereco.entity.User;
import com.phonereco.exception.NotFoundException;
import com.phonereco.repository.PhoneVersionRepository;
import com.phonereco.repository.RatingRepository;
import com.phonereco.repository.UserRepository;

@Service
@Transactional
public class RatingService {

	private final RatingRepository ratingRepository;
	private final UserRepository userRepository;
	private final PhoneVersionRepository phoneVersionRepository;

	public RatingService(
			RatingRepository ratingRepository,
			UserRepository userRepository,
			PhoneVersionRepository phoneVersionRepository
	) {
		this.ratingRepository = ratingRepository;
		this.userRepository = userRepository;
		this.phoneVersionRepository = phoneVersionRepository;
	}

	public RatingResponse saveRating(RatingRequest request) {
		User user = userRepository.findById(request.userId())
				.orElseThrow(() -> new NotFoundException("User not found: " + request.userId()));
		PhoneVersion phoneVersion = phoneVersionRepository.findById(request.phoneVersionId())
				.orElseThrow(() -> new NotFoundException("Phone version not found: " + request.phoneVersionId()));

		Rating rating = ratingRepository.findByUser_IdAndPhoneVersion_Id(request.userId(), request.phoneVersionId())
				.orElseGet(Rating::new);

		if (rating.getId() == null) {
			rating.setUser(user);
			rating.setPhoneVersion(phoneVersion);
		}

		rating.setScore(request.score());
		rating.setComment(request.comment());

		Rating savedRating = ratingRepository.save(rating);
		return new RatingResponse(
				savedRating.getId(),
				savedRating.getUser().getId(),
				savedRating.getPhoneVersion().getId(),
				savedRating.getScore(),
				savedRating.getComment(),
				savedRating.getCreatedAt()
		);
	}
}
