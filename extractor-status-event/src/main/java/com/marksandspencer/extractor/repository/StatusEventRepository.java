package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusEventRepository extends MongoRepository<StatusEventEntity, String> {

    StatusEventEntity findByProductIdAndStatusAndFirstStatusEvent(String productId, String status);

    void deleteByProductId(String productId);
}
