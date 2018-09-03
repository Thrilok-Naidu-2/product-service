package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusEventRepository {

    Page<ProductStatusEvent> findEarliestProductStatusEvent(final String status, final Pageable pageable);

    long findGroupedProductCount(final String status);

}
