package com.phonereco.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.phonereco.entity.Rating;

public interface RatingRepository extends JpaRepository<Rating, Long> {

	Optional<Rating> findByUser_IdAndPhoneVersion_Id(Long userId, Long phoneVersionId);

	@Query("""
			select r
			from Rating r
			join fetch r.user u
			join fetch r.phoneVersion pv
			join fetch pv.phone p
			""")
	List<Rating> findAllWithUserAndPhoneVersion();
}
