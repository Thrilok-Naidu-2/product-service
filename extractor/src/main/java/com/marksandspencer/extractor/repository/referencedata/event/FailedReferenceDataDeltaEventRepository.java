package com.marksandspencer.extractor.repository.referencedata.event;

import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FailedReferenceDataDeltaEventRepository extends MongoRepository<ReferenceDataDeltaEvent, String> {
}