package com.phonereco.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.phonereco.dto.PhoneListItemResponse;
import com.phonereco.entity.Phone;

public interface PhoneRepository extends JpaRepository<Phone, Long> {

	@Query("""
			select new com.phonereco.dto.PhoneListItemResponse(
				p.id,
				p.brand,
				p.seriesName,
				p.modelName,
				min(v.price),
				max(v.price),
				count(v.id)
			)
			from Phone p
			left join p.versions v
			group by p.id, p.brand, p.seriesName, p.modelName
			order by p.id
			""")
	List<PhoneListItemResponse> findPhoneList();
}
