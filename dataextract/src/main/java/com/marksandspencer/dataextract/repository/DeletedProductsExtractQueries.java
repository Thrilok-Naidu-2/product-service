package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductDeleted;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

@Component
public class DeletedProductsExtractQueries implements DataExtractQueries<ProductDeleted>{

	private final DeletedProductRepository deletedProductRepository;

	@Value("${processing.deletedProductsExtract.queryTimeInMonths}")
	private int monthsToMinus;

	@Autowired
	public DeletedProductsExtractQueries(final DeletedProductRepository deletedProductRepository) {
		this.deletedProductRepository = deletedProductRepository;
	}

	@Override
	public long count() {
		Instant queryTime = ZonedDateTime.now(ZoneOffset.UTC).minusMonths(monthsToMinus).toInstant();
		return deletedProductRepository.countByLastUpdatedSourceAfter(queryTime);
	}

	@Override
	public Page<ProductDeleted> findAll(final Pageable pageable) {
		Instant queryTime = ZonedDateTime.now(ZoneOffset.UTC).minusMonths(monthsToMinus).toInstant();
		return deletedProductRepository.findByLastUpdatedSourceAfter(queryTime, pageable);
	}
}
