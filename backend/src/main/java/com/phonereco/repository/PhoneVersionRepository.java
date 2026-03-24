package com.phonereco.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.phonereco.entity.PhoneVersion;

public interface PhoneVersionRepository extends JpaRepository<PhoneVersion, Long> {

	List<PhoneVersion> findByPhone_IdOrderByPriceAscIdAsc(Long phoneId);

	@Query("""
			select pv
			from PhoneVersion pv
			join fetch pv.phone p
			order by pv.id asc
			""")
	List<PhoneVersion> findAllWithPhone();
}
