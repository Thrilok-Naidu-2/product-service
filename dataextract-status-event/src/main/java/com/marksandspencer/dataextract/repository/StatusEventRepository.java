package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusEventRepository extends MongoRepository<ProductStatusEvent, String> {

    long countByStatusAndFirstStatusEvent(final String status, final Boolean firstStatusEvent);

    Page<ProductStatusEvent> findByStatusAndFirstStatusEvent(final String status, final Boolean firstStatusEvent, final Pageable pageable);

}
