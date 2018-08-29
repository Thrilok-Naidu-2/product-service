package com.marksandspencer.extractor.repository.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ColourRepository extends MongoRepository<ColourGroup, String> {
    ColourGroup findTopByOrderByLastUpdated();
}
