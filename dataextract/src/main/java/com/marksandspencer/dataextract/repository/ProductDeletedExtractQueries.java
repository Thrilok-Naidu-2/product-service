package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.deletedupc.ProductDeleted;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

@Component
public class ProductDeletedExtractQueries implements DataExtractQueries<ProductDeleted> {

    private final ProductDeletedRepository productDeletedRepository;

    @Value("${processing.productextract.queryTimeInDays}")
    private int daysToMinus;

    @Autowired
    public ProductDeletedExtractQueries(final ProductDeletedRepository productDeletedRepository) {
        this.productDeletedRepository = productDeletedRepository;
    }

    @Override
    public long count() {
        Instant queryTime = ZonedDateTime.now(ZoneOffset.UTC).minusDays(daysToMinus).toInstant();
        return productDeletedRepository.countByLastUpdatedSourceAfter(queryTime);
    }

    @Override
    public Page<ProductDeleted> findAll(final Pageable pageable) {
        Instant queryTime = ZonedDateTime.now(ZoneOffset.UTC).minusDays(daysToMinus).toInstant();
        return productDeletedRepository.findByLastUpdatedSourceAfter(queryTime, pageable);
    }
}
