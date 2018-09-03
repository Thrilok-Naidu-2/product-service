package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
public class StatusEventExtractQueries implements DataExtractQueries<ProductStatusEvent> {

	private final StatusEventRepository statusEventRepository;

	@Autowired
	public StatusEventExtractQueries(final StatusEventRepository statusEventRepository, final MongoTemplate mongoTemplate) {
		this.statusEventRepository = statusEventRepository;
	}

	@Override
	public long count(final String status) {
		return statusEventRepository.findGroupedProductCount(status);
	}

	@Override
	public Page<ProductStatusEvent> findAllByMatchSortGroup(final Pageable pageable, final String status) {
		return statusEventRepository.findEarliestProductStatusEvent(status, pageable);
	}

}
