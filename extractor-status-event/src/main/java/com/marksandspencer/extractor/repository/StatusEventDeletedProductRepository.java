package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntityDeletedProduct;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatusEventDeletedProductRepository extends MongoRepository<StatusEventEntityDeletedProduct, String> {

    StatusEventEntity findByProductIdAndStatusAndFirstStatusEvent(String productId, String status, Boolean firstStatusEvent);

    Optional<StatusEventEntityDeletedProduct> findByProductId(String productId);
}
