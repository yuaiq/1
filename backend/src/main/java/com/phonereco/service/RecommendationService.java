package com.phonereco.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.phonereco.dto.RecommendationResponse;
import com.phonereco.entity.PhoneVersion;
import com.phonereco.entity.Rating;
import com.phonereco.exception.NotFoundException;
import com.phonereco.repository.PhoneVersionRepository;
import com.phonereco.repository.RatingRepository;
import com.phonereco.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class RecommendationService {

	private static final int DEFAULT_LIMIT = 5;
	private static final int MAX_LIMIT = 20;

	private final RatingRepository ratingRepository;
	private final PhoneVersionRepository phoneVersionRepository;
	private final UserRepository userRepository;

	public RecommendationService(
			RatingRepository ratingRepository,
			PhoneVersionRepository phoneVersionRepository,
			UserRepository userRepository
	) {
		this.ratingRepository = ratingRepository;
		this.phoneVersionRepository = phoneVersionRepository;
		this.userRepository = userRepository;
	}

	public List<RecommendationResponse> getUserCfRecommendations(Long userId, Integer limit) {
		validateUser(userId);
		RecommendationContext context = buildContext();
		Map<Long, Integer> targetRatings = context.userRatings().get(userId);
		if (targetRatings == null || targetRatings.isEmpty()) {
			return List.of();
		}

		Map<Long, Double> userSimilarities = new HashMap<>();
		for (Map.Entry<Long, Map<Long, Integer>> entry : context.userRatings().entrySet()) {
			Long otherUserId = entry.getKey();
			if (otherUserId.equals(userId)) {
				continue;
			}

			double similarity = cosineSimilarity(targetRatings, entry.getValue());
			if (similarity > 0) {
				userSimilarities.put(otherUserId, similarity);
			}
		}

		Map<Long, Double> numerators = new HashMap<>();
		Map<Long, Double> denominators = new HashMap<>();
		Set<Long> ratedItems = targetRatings.keySet();

		for (Map.Entry<Long, Double> similarityEntry : userSimilarities.entrySet()) {
			Long otherUserId = similarityEntry.getKey();
			double similarity = similarityEntry.getValue();
			Map<Long, Integer> otherRatings = context.userRatings().get(otherUserId);

			for (Map.Entry<Long, Integer> ratingEntry : otherRatings.entrySet()) {
				Long phoneVersionId = ratingEntry.getKey();
				if (ratedItems.contains(phoneVersionId)) {
					continue;
				}

				numerators.merge(phoneVersionId, similarity * ratingEntry.getValue(), Double::sum);
				denominators.merge(phoneVersionId, Math.abs(similarity), Double::sum);
			}
		}

		return buildResponses(numerators, denominators, context.phoneVersions(), normalizeLimit(limit));
	}

	public List<RecommendationResponse> getItemCfRecommendations(Long userId, Integer limit) {
		validateUser(userId);
		RecommendationContext context = buildContext();
		Map<Long, Integer> targetRatings = context.userRatings().get(userId);
		if (targetRatings == null || targetRatings.isEmpty()) {
			return List.of();
		}

		Set<Long> ratedItems = new HashSet<>(targetRatings.keySet());
		Map<String, Double> itemSimilarityCache = new HashMap<>();
		Map<Long, Double> predictedScores = new HashMap<>();

		for (Long candidateItemId : context.phoneVersions().keySet()) {
			if (ratedItems.contains(candidateItemId)) {
				continue;
			}

			Map<Long, Integer> candidateRatings = context.itemRatings().get(candidateItemId);
			if (candidateRatings == null || candidateRatings.isEmpty()) {
				continue;
			}

			double numerator = 0D;
			double denominator = 0D;

			for (Map.Entry<Long, Integer> ratedEntry : targetRatings.entrySet()) {
				Long ratedItemId = ratedEntry.getKey();
				String cacheKey = similarityKey(candidateItemId, ratedItemId);
				double similarity = itemSimilarityCache.computeIfAbsent(
						cacheKey,
						key -> cosineSimilarity(candidateRatings, context.itemRatings().get(ratedItemId))
				);

				if (similarity <= 0) {
					continue;
				}

				numerator += similarity * ratedEntry.getValue();
				denominator += Math.abs(similarity);
			}

			if (denominator > 0) {
				predictedScores.put(candidateItemId, numerator / denominator);
			}
		}

		Map<Long, Double> denominators = new HashMap<>();
		predictedScores.keySet().forEach(itemId -> denominators.put(itemId, 1D));
		return buildResponses(predictedScores, denominators, context.phoneVersions(), normalizeLimit(limit));
	}

	private void validateUser(Long userId) {
		if (!userRepository.existsById(userId)) {
			throw new NotFoundException("User not found: " + userId);
		}
	}

	private RecommendationContext buildContext() {
		List<Rating> ratings = ratingRepository.findAllWithUserAndPhoneVersion();
		Map<Long, Map<Long, Integer>> userRatings = new HashMap<>();
		Map<Long, Map<Long, Integer>> itemRatings = new HashMap<>();

		for (Rating rating : ratings) {
			Long userId = rating.getUser().getId();
			Long phoneVersionId = rating.getPhoneVersion().getId();
			Integer score = rating.getScore();

			userRatings.computeIfAbsent(userId, ignored -> new HashMap<>()).put(phoneVersionId, score);
			itemRatings.computeIfAbsent(phoneVersionId, ignored -> new HashMap<>()).put(userId, score);
		}

		Map<Long, PhoneVersion> phoneVersions = new LinkedHashMap<>();
		for (PhoneVersion phoneVersion : phoneVersionRepository.findAllWithPhone()) {
			phoneVersions.put(phoneVersion.getId(), phoneVersion);
		}

		return new RecommendationContext(userRatings, itemRatings, phoneVersions);
	}

	private List<RecommendationResponse> buildResponses(
			Map<Long, Double> numerators,
			Map<Long, Double> denominators,
			Map<Long, PhoneVersion> phoneVersions,
			int limit
	) {
		List<ScoredVersion> scoredVersions = new ArrayList<>();

		for (Map.Entry<Long, Double> entry : numerators.entrySet()) {
			Long phoneVersionId = entry.getKey();
			Double denominator = denominators.get(phoneVersionId);
			PhoneVersion phoneVersion = phoneVersions.get(phoneVersionId);

			if (phoneVersion == null || denominator == null || denominator <= 0) {
				continue;
			}

			double score = entry.getValue() / denominator;
			scoredVersions.add(new ScoredVersion(phoneVersion, roundScore(score)));
		}

		return scoredVersions.stream()
				.sorted(Comparator
						.comparingDouble(ScoredVersion::score).reversed()
						.thenComparing(scoredVersion -> scoredVersion.phoneVersion().getPrice())
						.thenComparing(scoredVersion -> scoredVersion.phoneVersion().getId()))
				.limit(limit)
				.map(scoredVersion -> toResponse(scoredVersion.phoneVersion(), scoredVersion.score()))
				.toList();
	}

	private double cosineSimilarity(Map<Long, Integer> left, Map<Long, Integer> right) {
		if (left == null || right == null || left.isEmpty() || right.isEmpty()) {
			return 0D;
		}

		double dotProduct = 0D;
		double leftNorm = 0D;
		double rightNorm = 0D;
		int overlapCount = 0;

		for (Map.Entry<Long, Integer> entry : left.entrySet()) {
			Integer rightScore = right.get(entry.getKey());
			if (rightScore == null) {
				continue;
			}

			double leftScore = entry.getValue();
			double rightValue = rightScore;
			dotProduct += leftScore * rightValue;
			leftNorm += leftScore * leftScore;
			rightNorm += rightValue * rightValue;
			overlapCount++;
		}

		if (overlapCount == 0 || leftNorm == 0D || rightNorm == 0D) {
			return 0D;
		}

		return dotProduct / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
	}

	private int normalizeLimit(Integer limit) {
		if (limit == null || limit <= 0) {
			return DEFAULT_LIMIT;
		}
		return Math.min(limit, MAX_LIMIT);
	}

	private double roundScore(double score) {
		return BigDecimal.valueOf(score)
				.setScale(4, RoundingMode.HALF_UP)
				.doubleValue();
	}

	private String similarityKey(Long leftId, Long rightId) {
		long smaller = Math.min(leftId, rightId);
		long larger = Math.max(leftId, rightId);
		return smaller + ":" + larger;
	}

	private RecommendationResponse toResponse(PhoneVersion phoneVersion, double score) {
		return new RecommendationResponse(
				phoneVersion.getId(),
				phoneVersion.getPhone().getId(),
				phoneVersion.getPhone().getBrand(),
				phoneVersion.getPhone().getSeriesName(),
				phoneVersion.getPhone().getModelName(),
				phoneVersion.getVersionName(),
				phoneVersion.getRamGb(),
				phoneVersion.getRomGb(),
				phoneVersion.getColorName(),
				phoneVersion.getPrice(),
				score
		);
	}

	private record RecommendationContext(
			Map<Long, Map<Long, Integer>> userRatings,
			Map<Long, Map<Long, Integer>> itemRatings,
			Map<Long, PhoneVersion> phoneVersions
	) {
	}

	private record ScoredVersion(PhoneVersion phoneVersion, double score) {
	}
}
