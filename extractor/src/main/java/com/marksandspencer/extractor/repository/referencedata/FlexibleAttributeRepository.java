package com.marksandspencer.extractor.repository.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FlexibleAttributeRepository extends MongoRepository<FlexibleAttribute, String> {
    FlexibleAttribute findTopByOrderByLastUpdated();
}
