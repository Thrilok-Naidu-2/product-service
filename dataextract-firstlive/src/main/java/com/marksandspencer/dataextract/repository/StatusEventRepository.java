package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatusEventRepository extends MongoRepository<ProductStatusEvent, String> {

    long countByStatusAndAssortmentListTypeIn(final String status, final List<String> assortmentListTypes);

    Page<ProductStatusEvent> findByStatusAndAssortmentListTypeIn(final String status, final List<String> assortmentListTypes, final Pageable pageable);

}
